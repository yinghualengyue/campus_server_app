param([string]$BackendRoot='E:\TRAE项目\ruoyi\ruoyi',[switch]$EnableWifi,[ValidateRange(1024,65535)][int]$BackendPort=8080)
$ErrorActionPreference='Stop'
$taskRoot=Split-Path $PSScriptRoot -Parent
$manifest=Join-Path $taskRoot '.runtime\local-processes.json'
if(Test-Path -LiteralPath $manifest){throw 'Already started or pending cleanup. Run stop-free-demo.ps1 first.'}
try {
    & (Join-Path $PSScriptRoot 'start-local.ps1') -BackendRoot $BackendRoot -BackendPort $BackendPort -ExtraConfig (Join-Path $BackendRoot 'deploy\application-free-demo.yml') -LoopbackOnly
    $status=Invoke-RestMethod "http://127.0.0.1:$BackendPort/app/v1/status" -TimeoutSec 10
    if($status.code -ne 0 -or $status.data.service -ne 'campus-api' -or $status.data.database -ne 'UP' -or $status.data.redis -ne 'UP'){throw 'Campus backend dependencies are not ready.'}
    # Add the version-management menu idempotently, without changing any existing role grants.
    & python (Join-Path $PSScriptRoot 'install-app-update-menu.py') --backend-root $BackendRoot
    if($LASTEXITCODE -ne 0){throw 'App update menu preparation failed; see the collision/database error above.'}
    Write-Host 'Local demo ready. Admin: http://127.0.0.1:8081'
    try {& (Join-Path $PSScriptRoot 'start-phone-access.ps1') -BackendPort $BackendPort -EnableWifi:$EnableWifi}
    catch {Write-Warning "Automatic phone connection could not start: $_. Computer backend remains running."}
    Write-Host 'App 1.5.4+: automatic Wi-Fi discovery and authorized USB recovery, including alternate backend ports.'
    Write-Host 'This is NOT public hosting. Stop with scripts/stop-free-demo.ps1 after testing.'
} catch {
    if(Test-Path -LiteralPath $manifest){& (Join-Path $PSScriptRoot 'stop-local.ps1')}
    throw
}
