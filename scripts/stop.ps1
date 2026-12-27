param([switch]$Quiet)

$ErrorActionPreference = 'Stop'
$root = (Resolve-Path -LiteralPath (Join-Path $PSScriptRoot '..')).Path
$pidDir = Join-Path $root '.runtime\pids'

if (Test-Path -LiteralPath $pidDir) {
    Get-ChildItem -LiteralPath $pidDir -Filter '*.pid' -ErrorAction SilentlyContinue | ForEach-Object {
        $raw = Get-Content -LiteralPath $_.FullName -ErrorAction SilentlyContinue | Select-Object -First 1
        $servicePid = 0
        if ([int]::TryParse([string]$raw, [ref]$servicePid)) {
            $proc = Get-CimInstance Win32_Process -Filter "ProcessId=$servicePid" -ErrorAction SilentlyContinue
            if ($proc -and $proc.Name -in @('java.exe', 'node.exe')) {
                $cmd = [string]$proc.CommandLine
                $isOurs = $cmd -like '*yihu-homecare*' -or ($proc.Name -eq 'node.exe' -and $cmd -like '*vite*' -and ($cmd -like '*4178*' -or $cmd -like '*5178*'))
                if ($isOurs) {
                    Stop-Process -Id $servicePid -Force -ErrorAction SilentlyContinue
                    if (-not $Quiet) { Write-Host "  stopped  $($_.BaseName) (pid $servicePid)" -ForegroundColor DarkGray }
                }
            }
        }
        Remove-Item -LiteralPath $_.FullName -Force -ErrorAction SilentlyContinue
    }
}

if (-not $Quiet) {
    Write-Host '颐护到家本地服务已停止。' -ForegroundColor Green
}
