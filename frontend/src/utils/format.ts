import type { OrderStatus } from '@/types'

type Tone = 'amber' | 'blue' | 'violet' | 'green' | 'slate' | 'gray' | 'coral'

export function numberText(value: number | string | null | undefined): string {
  const n = Number(value ?? 0)
  if (Number.isNaN(n)) return '0'
  return Number.isInteger(n) ? n.toLocaleString('zh-CN') : n.toFixed(2)
}

export function money(value: number | string | null | undefined): string {
  return `¥${numberText(value)}`
}

export function pad(n: number): string {
  return n < 10 ? `0${n}` : String(n)
}

export function formatDateTime(value?: string | null): string {
  if (!value) return '—'
  const d = new Date(value)
  if (Number.isNaN(d.getTime())) return value.replace('T', ' ').slice(0, 16)
  return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())} ${pad(d.getHours())}:${pad(d.getMinutes())}`
}

export function formatDateShort(value?: string | null): string {
  if (!value) return '待定'
  const parts = value.slice(0, 10).split('-')
  if (parts.length !== 3) return value
  return `${Number(parts[1])}月${Number(parts[2])}日`
}

export function formatDateFull(value?: string | null): string {
  if (!value) return '待定'
  const parts = value.slice(0, 10).split('-')
  if (parts.length !== 3) return value
  return `${parts[0]}年${Number(parts[1])}月${Number(parts[2])}日`
}

export function weekdayCN(dateStr?: string | null): string {
  if (!dateStr) return ''
  const d = new Date(`${dateStr.slice(0, 10)}T00:00:00`)
  if (Number.isNaN(d.getTime())) return ''
  return `周${'日一二三四五六'[d.getDay()]}`
}

export function todayInShanghai(): string {
  return new Intl.DateTimeFormat('en-CA', { timeZone: 'Asia/Shanghai' }).format(new Date())
}

export function addDays(dateStr: string, days: number): string {
  const d = new Date(`${dateStr}T00:00:00Z`)
  d.setUTCDate(d.getUTCDate() + days)
  return d.toISOString().slice(0, 10)
}

export function durationText(minutes?: number | null): string {
  if (!minutes) return ''
  if (minutes >= 1440) return `${Math.round(minutes / 1440)} 天`
  if (minutes >= 60) {
    const hours = minutes / 60
    return `${Number.isInteger(hours) ? hours : hours.toFixed(1)} 小时`
  }
  return `${minutes} 分钟`
}

export function splitText(value?: string | null, separator = ','): string[] {
  if (!value) return []
  return value
    .split(separator)
    .map((s) => s.trim())
    .filter(Boolean)
}

export function relativeTime(value?: string | null): string {
  if (!value) return ''
  const time = new Date(value).getTime()
  if (Number.isNaN(time)) return formatDateTime(value)
  const diff = Date.now() - time
  const minute = 60 * 1000
  const hour = 60 * minute
  const day = 24 * hour
  if (diff < minute) return '刚刚'
  if (diff < hour) return `${Math.floor(diff / minute)} 分钟前`
  if (diff < day) return `${Math.floor(diff / hour)} 小时前`
  if (diff < 7 * day) return `${Math.floor(diff / day)} 天前`
  return value.slice(0, 10)
}

export interface StatusMeta {
  label: string
  tone: Tone
}

const statusBase: Record<OrderStatus, StatusMeta> = {
  PENDING_PAYMENT: { label: '待支付', tone: 'amber' },
  PAID: { label: '待派单', tone: 'blue' },
  ASSIGNED: { label: '待服务', tone: 'violet' },
  IN_SERVICE: { label: '服务中', tone: 'green' },
  COMPLETED: { label: '已完成', tone: 'slate' },
  CANCELLED: { label: '已取消', tone: 'gray' },
  REFUNDING: { label: '退款审核中', tone: 'coral' },
  REFUNDED: { label: '已退款', tone: 'gray' },
}

export function orderStatusMeta(status: OrderStatus | string, orderType = 'SERVICE'): StatusMeta {
  const base = statusBase[status as OrderStatus] || { label: status, tone: 'gray' as Tone }
  if (orderType === 'PRODUCT') {
    if (status === 'PAID') return { label: '待发货', tone: 'blue' }
    if (status === 'ASSIGNED') return { label: '待配送', tone: 'violet' }
    if (status === 'IN_SERVICE') return { label: '配送中', tone: 'green' }
  }
  return base
}

const assignmentStatuses: Record<string, StatusMeta> = {
  ASSIGNED: { label: '待接单', tone: 'amber' },
  ACCEPTED: { label: '已接单', tone: 'blue' },
  STARTED: { label: '服务中', tone: 'green' },
  COMPLETED: { label: '已完成', tone: 'slate' },
  CANCELLED: { label: '已取消', tone: 'gray' },
}

export function assignmentStatusMeta(status: string): StatusMeta {
  return assignmentStatuses[status] || { label: status, tone: 'gray' }
}

export function itemTypeLabel(type: string): string {
  return type === 'SERVICE' ? '康护服务' : type === 'PRODUCT' ? '健康好物' : '康护套餐'
}

export function payMethodLabel(method?: string | null): string {
  if (method === 'WECHAT') return '微信支付'
  if (method === 'ALIPAY') return '支付宝'
  return '—'
}
