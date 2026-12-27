param(
    [switch]$Rebuild,
    [switch]$ResetData,
    [switch]$Dev,
    [switch]$NoRedis
)

$ErrorActionPreference = 'Stop'
$root = (Resolve-Path -LiteralPath (Join-Path $PSScriptRoot '..')).Path
$runtime = Join-Path $root '.runtime'
$logs = Join-Path $runtime 'logs'
$pidDir = Join-Path $runtime 'pids'
$dataDir = Join-Path $root 'data'
$frontend = Join-Path $root 'frontend'
$frontPort = if ($Dev) { 5178 } else { 4178 }
$frontUrl = "http://127.0.0.1:$frontPort"

function Write-Step([string]$text) {
    Write-Host "`n== $text ==" -ForegroundColor Cyan
}

function Fail([string]$message) {
    Write-Host "`n[启动失败] $message" -ForegroundColor Red
    throw $message
}

function Test-PortBusy([int]$port) {
    $connection = Get-NetTCPConnection -State Listen -LocalPort $port -ErrorAction SilentlyContinue | Select-Object -First 1
    return $null -ne $connection
}

function Wait-Http([string]$url, [int]$seconds, [System.Diagnostics.Process]$process) {
    $deadline = (Get-Date).AddSeconds($seconds)
    do {
        if ($process -and $process.HasExited) { return $false }
        try {
            $response = Invoke-WebRequest -UseBasicParsing -Uri $url -TimeoutSec 2 -ErrorAction Stop
            if ($response.StatusCode -eq 200) { return $true }
        } catch { }
        Start-Sleep -Milliseconds 900
    } while ((Get-Date) -lt $deadline)
    return $false
}

Write-Step '清理上一次运行的颐护到家服务'
& (Join-Path $PSScriptRoot 'stop.ps1') -Quiet
Start-Sleep -Milliseconds 800

foreach ($tool in @('java', 'node')) {
    if (-not (Get-Command $tool -ErrorAction SilentlyContinue)) { Fail "未找到 $tool，请先安装并配置 PATH。" }
}

New-Item -ItemType Directory -Force -Path $runtime, $logs, $pidDir, $dataDir | Out-Null

$redisModeText = '降级模式（已禁用 Redis 增强）'
$redisProbeScript = Join-Path $PSScriptRoot 'redis-helper.mjs'
$redisDisabledByEnv = $env:HAI_REDIS_ENABLED -eq 'false' -or $env:HAI_REDIS_ENABLED -eq '0'
if ($NoRedis -or $redisDisabledByEnv) {
    Write-Step 'Redis 配置'
    $env:HAI_REDIS_ENABLED = 'false'
    Write-Host '  已禁用 Redis，使用无 Redis 降级模式（数据库与原有 JWT 流程继续工作）' -ForegroundColor Yellow
} else {
    Write-Step '探测 Redis'
    $probe = $null
    try {
        $probeJson = (& node $redisProbeScript probe | Out-String).Trim()
        if ($probeJson) { $probe = $probeJson | ConvertFrom-Json }
    } catch {
        $probe = $null
    }
    if ($probe -and $probe.available) {
        $env:HAI_REDIS_ENABLED = 'true'
        $env:HAI_REDIS_HOST = [string]$probe.host
        $env:HAI_REDIS_PORT = [string]$probe.port
        $env:HAI_REDIS_PASSWORD = [string]$probe.password
        $redisModeText = "已启用 Redis $($probe.version)（$($probe.host):$($probe.port)）"
        Write-Host "  Redis 已连接：$($probe.host):$($probe.port)（版本 $($probe.version)）" -ForegroundColor Green
        Write-Host '  启用：登录限流 / 令牌撤销 / 登录失败锁定 / 下单幂等 / 超时未支付取消加速 / 目录缓存' -ForegroundColor DarkGray
    } else {
        $env:HAI_REDIS_ENABLED = 'false'
        $redisModeText = '降级模式（未检测到可用 Redis）'
        Write-Host '  未检测到可用 Redis，自动切换为无 Redis 降级模式（原有功能仍可正常使用）' -ForegroundColor Yellow
    }
}

if ($ResetData) {
    Write-Step '重置演示数据库'
    $resolvedData = (Resolve-Path -LiteralPath $dataDir).Path
    if (-not $resolvedData.StartsWith($root, [System.StringComparison]::OrdinalIgnoreCase)) { Fail '数据目录不在项目内，已取消重置。' }
    $dbFiles = Get-ChildItem -LiteralPath $resolvedData -File -ErrorAction SilentlyContinue | Where-Object {
        $_.Name -like 'hai-*.mv.db' -or $_.Name -like 'hai-*.trace.db' -or $_.Name -like 'hai-*.lock.db'
    }
    foreach ($file in $dbFiles) {
        Write-Host "  移除 $($file.Name)" -ForegroundColor DarkGray
        Remove-Item -LiteralPath $file.FullName -Force
    }
    if ($env:HAI_REDIS_ENABLED -eq 'true') {
        try {
            $flushJson = (& node $redisProbeScript flush-namespace 'yihu:' | Out-String).Trim()
            $flushResult = if ($flushJson) { $flushJson | ConvertFrom-Json } else { $null }
            if ($flushResult -and $flushResult.available) {
                Write-Host "  已清理 Redis 中颐护项目键 $($flushResult.deleted) 个" -ForegroundColor DarkGray
            } else {
                Write-Host '  Redis 项目键清理未完成（不影响启动，旧缓存会按 TTL 自然过期）' -ForegroundColor Yellow
            }
        } catch {
            Write-Host '  Redis 项目键清理未完成（不影响启动）' -ForegroundColor Yellow
        }
    }
}

$serviceDefs = @(
    @{ Name = 'hai-auth';    Port = 9001; Jar = 'backend\hai-auth\target\hai-auth-1.0.0.jar' },
    @{ Name = 'hai-catalog'; Port = 9002; Jar = 'backend\hai-catalog\target\hai-catalog-1.0.0.jar' },
    @{ Name = 'hai-care';    Port = 9004; Jar = 'backend\hai-care\target\hai-care-1.0.0.jar' },
    @{ Name = 'hai-trade';   Port = 9003; Jar = 'backend\hai-trade\target\hai-trade-1.0.0.jar' },
    @{ Name = 'hai-gateway'; Port = 9000; Jar = 'backend\hai-gateway\target\hai-gateway-1.0.0.jar' }
)

$needBackendBuild = $Rebuild -or (@($serviceDefs | Where-Object { -not (Test-Path -LiteralPath (Join-Path $root $_.Jar)) }).Count -gt 0)
if ($needBackendBuild) {
    Write-Step '构建后端微服务（Maven）'
    Push-Location $root
    try {
        & mvn.cmd -q -DskipTests package
        if ($LASTEXITCODE -ne 0) { Fail '后端 Maven 构建失败，请查看上方输出。' }
    } finally { Pop-Location }
}

$needFrontendBuild = $Rebuild -or -not (Test-Path -LiteralPath (Join-Path $frontend 'dist\index.html'))
if ($needFrontendBuild -or -not (Test-Path -LiteralPath (Join-Path $frontend 'node_modules'))) {
    Write-Step '安装并构建前端（Vue 3 + Vite）'
    Push-Location $frontend
    try {
        if (-not (Test-Path -LiteralPath 'node_modules')) {
            & npm.cmd install --no-audit --no-fund
            if ($LASTEXITCODE -ne 0) { Fail '前端依赖安装失败，请检查网络或 npm 配置。' }
        }
        if ($needFrontendBuild) {
            & npm.cmd run build
            if ($LASTEXITCODE -ne 0) { Fail '前端构建失败，请查看上方类型检查输出。' }
        }
    } finally { Pop-Location }
}

$ports = @(9000, 9001, 9002, 9003, 9004, $frontPort)
foreach ($port in $ports) {
    if (Test-PortBusy $port) { Fail "端口 $port 正被其他进程占用，请先关闭占用该端口的程序。" }
}

Write-Step '启动五个后端服务'
$env:HAI_DATA_DIR = $dataDir
$started = @()
foreach ($service in $serviceDefs) {
    $out = Join-Path $logs "$($service.Name).out.log"
    $err = Join-Path $logs "$($service.Name).err.log"
    $jarPath = Join-Path $root $service.Jar
    $process = Start-Process -FilePath 'java' -ArgumentList @('-Dfile.encoding=UTF-8', '-jar', $jarPath) -WorkingDirectory $root `
        -RedirectStandardOutput $out -RedirectStandardError $err -WindowStyle Hidden -PassThru
    Set-Content -LiteralPath (Join-Path $pidDir "$($service.Name).pid") -Value $process.Id -Encoding ascii
    $started += $service
    Write-Host "  启动 $($service.Name) (pid $($process.Id), port $($service.Port))" -ForegroundColor DarkGray
    Start-Sleep -Milliseconds 700
}

foreach ($service in $serviceDefs) {
    $healthUrl = "http://127.0.0.1:$($service.Port)/actuator/health"
    $healthPid = [int](Get-Content -LiteralPath (Join-Path $pidDir "$($service.Name).pid") -ErrorAction SilentlyContinue | Select-Object -First 1)
    $process = Get-Process -Id $healthPid -ErrorAction SilentlyContinue
    if (-not (Wait-Http $healthUrl 70 $process)) {
        Write-Host "  $($service.Name) 启动日志：" -ForegroundColor Yellow
        Get-Content -LiteralPath (Join-Path $logs "$($service.Name).out.log") -Tail 25 -ErrorAction SilentlyContinue
        Get-Content -LiteralPath (Join-Path $logs "$($service.Name).err.log") -Tail 12 -ErrorAction SilentlyContinue
        & (Join-Path $PSScriptRoot 'stop.ps1') -Quiet
        Fail "$($service.Name) 未能在规定时间内通过健康检查。"
    }
    Write-Host "  $($service.Name) 健康检查通过" -ForegroundColor Green
}

Write-Step '启动前端'
$viteBin = Join-Path $frontend 'node_modules\vite\bin\vite.js'
$viteArgs = if ($Dev) { @($viteBin, '--host', '127.0.0.1', '--port', "$frontPort") } else { @($viteBin, 'preview', '--host', '127.0.0.1', '--port', "$frontPort") }
$frontOut = Join-Path $logs 'frontend.out.log'
$frontErr = Join-Path $logs 'frontend.err.log'
$frontProcess = Start-Process -FilePath 'node' -ArgumentList $viteArgs -WorkingDirectory $frontend `
    -RedirectStandardOutput $frontOut -RedirectStandardError $frontErr -WindowStyle Hidden -PassThru
Set-Content -LiteralPath (Join-Path $pidDir 'frontend.pid') -Value $frontProcess.Id -Encoding ascii
if (-not (Wait-Http $frontUrl 30 $frontProcess)) {
    Get-Content -LiteralPath $frontOut -Tail 20 -ErrorAction SilentlyContinue
    Get-Content -LiteralPath $frontErr -Tail 20 -ErrorAction SilentlyContinue
    & (Join-Path $PSScriptRoot 'stop.ps1') -Quiet
    Fail '前端服务未能启动。'
}
Set-Content -LiteralPath (Join-Path $runtime 'url.txt') -Value $frontUrl -Encoding ascii

Write-Host @"

============================================================
  颐护到家 · 医疗家政一体化服务平台 已启动
============================================================
  用户端 / 管理端 / 服务者工作台入口：
    $frontUrl

  网关 API： http://127.0.0.1:9000
  Redis： $redisModeText
  健康检查： 9000 / 9001 / 9002 / 9003 / 9004 + /actuator/health
  日志目录： $logs
  停止服务： powershell -NoProfile -ExecutionPolicy Bypass -File scripts\stop.ps1

  演示账号（密码均为 123456）：
    客户：   customer    林晓雨（含购物车、地址、健康档案、演示订单）
    管理员： admin       平台管理员
    服务者： elder01     王建国（养老护理员 · 陪诊师）
            其他服务者：nurse01 / rehab01 / maternity01 / house01 / nurse02
            （均可使用密码 123456 登录，体验接单、开始服务与填写服务记录）

  说明：支付为演示用模拟支付，不产生真实扣款。
============================================================
"@ -ForegroundColor Green
