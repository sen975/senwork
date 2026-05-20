$ErrorActionPreference = 'Stop'

param(
    [ValidateSet('start', 'stop', 'restart', 'status', 'logs')]
    [string]$Action = 'start',
    [string[]]$Services = @('mysql', 'redis', 'elasticsearch', 'minio'),
    [int]$Tail = 120
)

function Write-Info($message) {
    Write-Host "[INFO] $message" -ForegroundColor Cyan
}

function Write-Ok($message) {
    Write-Host "[OK]   $message" -ForegroundColor Green
}

function Write-WarnMsg($message) {
    Write-Host "[WARN] $message" -ForegroundColor Yellow
}

function Assert-ProjectRoot() {
    $composeFile = Join-Path $PSScriptRoot '..\docker-compose.yml'
    $composePath = [System.IO.Path]::GetFullPath($composeFile)
    if (-not (Test-Path $composePath)) {
        throw "未找到 docker-compose.yml：$composePath"
    }
    return $composePath
}

function Assert-DockerAvailable() {
    try {
        docker version | Out-Null
    } catch {
        throw "Docker Desktop 未启动或当前终端无权访问 Docker。请先启动 Docker Desktop。"
    }
}

function Invoke-Compose([string[]]$Args) {
    $argText = $Args -join ' '
    Write-Info "docker compose $argText"
    & docker compose @Args
    if ($LASTEXITCODE -ne 0) {
        throw "docker compose $argText 执行失败"
    }
}

function Show-Status() {
    Write-Info '当前依赖服务状态：'
    & docker compose ps
}

function Start-Services([string[]]$Names) {
    Invoke-Compose @('up', '-d') + $Names
    Write-Ok ('已启动：' + ($Names -join ', '))
    Show-Status
}

function Stop-Services([string[]]$Names) {
    Invoke-Compose @('stop') + $Names
    Write-Ok ('已停止：' + ($Names -join ', '))
    Show-Status
}

function Restart-Services([string[]]$Names) {
    Invoke-Compose @('restart') + $Names
    Write-Ok ('已重启：' + ($Names -join ', '))
    Show-Status
}

function Show-Logs([string[]]$Names, [int]$TailCount) {
    $servicesText = $Names -join ', '
    Write-Info "查看日志：$servicesText（tail=$TailCount）"
    & docker compose logs --tail $TailCount @Names
}

$null = Assert-ProjectRoot
Assert-DockerAvailable

switch ($Action) {
    'start' {
        Start-Services $Services
    }
    'stop' {
        Stop-Services $Services
    }
    'restart' {
        Restart-Services $Services
    }
    'status' {
        Show-Status
    }
    'logs' {
        Show-Logs $Services $Tail
    }
    default {
        throw "不支持的动作：$Action"
    }
}
