/**
 * 零依赖的 Redis RESP 辅助脚本（仅用 Node.js 内置 net 模块）。
 *
 * CLI：
 *   node scripts/redis-helper.mjs probe
 *       探测 Redis；输出 JSON（available / password / version），供 start.ps1 设置环境变量。
 *   node scripts/redis-helper.mjs flush-namespace [prefix]
 *       按前缀 SCAN + DEL 清理本项目键（默认 yihu:），供 -ResetData 重置演示数据使用。
 *
 * 模块：也可被测试脚本导入，用 openRedisClient / flushNamespace 操作 Redis。
 */
import net from 'node:net'
import path from 'node:path'
import { fileURLToPath } from 'node:url'

function encodeCommand(args) {
  const parts = args.map((arg) => Buffer.from(String(arg), 'utf8'))
  const chunks = [Buffer.from(`*${parts.length}\r\n`, 'utf8')]
  for (const part of parts) {
    chunks.push(Buffer.from(`$${part.length}\r\n`, 'utf8'), part, Buffer.from('\r\n', 'utf8'))
  }
  return Buffer.concat(chunks)
}

class RedisClient {
  constructor(socket) {
    this.socket = socket
    this.buffer = Buffer.alloc(0)
  }

  async readMore() {
    return new Promise((resolve, reject) => {
      const cleanup = () => {
        this.socket.off('data', onData)
        this.socket.off('error', onError)
        this.socket.off('close', onClose)
      }
      const onData = (chunk) => {
        cleanup()
        this.buffer = Buffer.concat([this.buffer, chunk])
        resolve()
      }
      const onError = (error) => {
        cleanup()
        reject(error)
      }
      const onClose = () => {
        cleanup()
        reject(new Error('Redis 连接已关闭'))
      }
      this.socket.once('data', onData)
      this.socket.once('error', onError)
      this.socket.once('close', onClose)
    })
  }

  async readLine() {
    for (;;) {
      const index = this.buffer.indexOf('\r\n')
      if (index >= 0) {
        const line = this.buffer.subarray(0, index).toString('utf8')
        this.buffer = this.buffer.subarray(index + 2)
        return line
      }
      await this.readMore()
    }
  }

  async readBytes(length) {
    while (this.buffer.length < length) {
      await this.readMore()
    }
    const result = this.buffer.subarray(0, length)
    this.buffer = this.buffer.subarray(length)
    return result
  }

  async readReply() {
    const line = await this.readLine()
    const prefix = line[0]
    const rest = line.slice(1)
    if (prefix === '+') return rest
    if (prefix === '-') throw new Error(`Redis 错误：${rest}`)
    if (prefix === ':') return Number(rest)
    if (prefix === '$') {
      const length = Number(rest)
      if (length === -1) return null
      const data = await this.readBytes(length)
      await this.readBytes(2)
      return data.toString('utf8')
    }
    if (prefix === '*') {
      const count = Number(rest)
      if (count === -1) return null
      const result = []
      for (let i = 0; i < count; i += 1) {
        result.push(await this.readReply())
      }
      return result
    }
    throw new Error(`无法识别的 Redis 响应：${line.slice(0, 80)}`)
  }

  async command(...args) {
    this.socket.write(encodeCommand(args))
    return this.readReply()
  }

  close() {
    try {
      this.socket.end()
      this.socket.destroy()
    } catch {
      // 忽略关闭异常
    }
  }
}

function connectSocket(host, port, timeoutMs) {
  return new Promise((resolve, reject) => {
    const socket = net.createConnection({ host, port })
    const timer = setTimeout(() => {
      socket.destroy()
      reject(new Error(`连接 Redis ${host}:${port} 超时`))
    }, timeoutMs)
    socket.once('connect', () => {
      clearTimeout(timer)
      socket.on('error', () => {})
      resolve(new RedisClient(socket))
    })
    socket.once('error', (error) => {
      clearTimeout(timer)
      reject(error)
    })
  })
}

export async function openRedisClient(options = {}) {
  const host = options.host || process.env.HAI_REDIS_HOST || '127.0.0.1'
  const port = Number(options.port || process.env.HAI_REDIS_PORT || 6379)
  const envPassword = options.password !== undefined
    ? options.password
    : process.env.HAI_REDIS_PASSWORD
  const password = envPassword === undefined ? '' : String(envPassword)
  const client = await connectSocket(host, port, options.timeoutMs || 1200)
  try {
    if (password) {
      const authResult = await client.command('AUTH', password)
      if (authResult !== 'OK') throw new Error('Redis AUTH 失败')
    }
    const database = Number(options.database || process.env.HAI_REDIS_DATABASE || 0)
    if (database > 0) {
      const selectResult = await client.command('SELECT', database)
      if (selectResult !== 'OK') throw new Error('Redis SELECT 失败')
    }
    return client
  } catch (error) {
    client.close()
    throw error
  }
}

async function openForCli() {
  return openRedisClient({ password: process.env.HAI_REDIS_PASSWORD === undefined ? '' : process.env.HAI_REDIS_PASSWORD })
}

export async function probeRedis(options = {}) {
  const host = options.host || process.env.HAI_REDIS_HOST || '127.0.0.1'
  const port = Number(options.port || process.env.HAI_REDIS_PORT || 6379)
  const hasExplicitPassword = Object.prototype.hasOwnProperty.call(process.env, 'HAI_REDIS_PASSWORD')
  const candidates = hasExplicitPassword ? [process.env.HAI_REDIS_PASSWORD || ''] : ['', '123456']
  let lastError = ''
  for (const password of candidates) {
    let client
    try {
      client = await openRedisClient({ host, port, password, timeoutMs: 900 })
      const pong = await client.command('PING')
      if (pong !== 'PONG') throw new Error(`PING 返回 ${pong}`)
      let version = ''
      try {
        const info = await client.command('INFO', 'server')
        const match = String(info).match(/redis_version:([^\r\n]+)/)
        if (match) version = match[1]
      } catch {
        // INFO 不可用不影响探测结果
      }
      client.close()
      return { available: true, host, port, password, version }
    } catch (error) {
      lastError = error.message
      if (client) client.close()
    }
  }
  return { available: false, host, port, error: lastError || '无法连接 Redis' }
}

export async function flushNamespace(prefix = 'yihu:', client = null) {
  const ownsClient = !client
  let redis = client
  try {
    if (!redis) redis = await openForCli()
    const keys = []
    let cursor = '0'
    do {
      const [nextCursor, batch] = await redis.command('SCAN', cursor, 'MATCH', `${prefix}*`, 'COUNT', 200)
      cursor = String(nextCursor)
      if (Array.isArray(batch)) keys.push(...batch)
    } while (cursor !== '0')
    let deleted = 0
    for (let i = 0; i < keys.length; i += 100) {
      const chunk = keys.slice(i, i + 100)
      deleted += Number(await redis.command('DEL', ...chunk)) || 0
    }
    return { available: true, matched: keys.length, deleted }
  } catch (error) {
    return { available: false, matched: 0, deleted: 0, error: error.message }
  } finally {
    if (ownsClient && redis) redis.close()
  }
}

export async function deleteByPattern(redis, pattern) {
  if (!redis) return 0;
  const keys = []
  let cursor = '0'
  do {
    const [nextCursor, batch] = await redis.command('SCAN', cursor, 'MATCH', pattern, 'COUNT', 200)
    cursor = String(nextCursor)
    if (Array.isArray(batch)) keys.push(...batch)
  } while (cursor !== '0')
  let deleted = 0
  for (let i = 0; i < keys.length; i += 100) {
    deleted += Number(await redis.command('DEL', ...keys.slice(i, i + 100))) || 0
  }
  return deleted
}

async function main() {
  const command = process.argv[2]
  if (command === 'probe') {
    console.log(JSON.stringify(await probeRedis()))
    return
  }
  if (command === 'flush-namespace') {
    console.log(JSON.stringify(await flushNamespace(process.argv[3] || 'yihu:')))
    return
  }
  console.error('用法：node scripts/redis-helper.mjs <probe|flush-namespace> [prefix]')
  process.exitCode = 2
}

if (process.argv[1] && path.resolve(process.argv[1]) === fileURLToPath(import.meta.url)) {
  main().catch((error) => {
    console.error(error.message)
    process.exitCode = 1
  })
}
