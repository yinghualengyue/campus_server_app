param([int]$BackendPort=8083)
$ErrorActionPreference='Stop'
$taskRoot=Split-Path $PSScriptRoot -Parent
$manifest=Join-Path $taskRoot '.runtime/local-processes.json'
if(Test-Path -LiteralPath $manifest){
    $entries=Get-Content -LiteralPath $manifest -Raw|ConvertFrom-Json
    $entries=@($entries)
    $backend=@($entries|Where-Object name -eq 'backend')
    if($backend.Count -eq 1){
        $process=Get-Process -Id $backend[0].pid -ErrorAction SilentlyContinue
        if(!$process -or $process.StartTime.ToUniversalTime().Ticks.ToString() -ne $backend[0].startTicks -or $process.Path -ne $backend[0].executable){throw 'Existing backend identity differs. It was left untouched.'}
        $ports=@(Get-NetTCPConnection -State Listen -OwningProcess $process.Id|Where-Object LocalPort -in @(8080,8083)|Select-Object -ExpandProperty LocalPort -Unique)
        if($ports.Count -ne 1){throw 'Cannot identify the running backend port.'};$BackendPort=$ports[0]
    }
    & (Join-Path $PSScriptRoot 'start-phone-access.ps1') -BackendPort $BackendPort -EnableWifi
}else{& (Join-Path $PSScriptRoot 'start-free-demo.ps1') -BackendPort $BackendPort -EnableWifi}
Write-Host 'Ready. Open http://127.0.0.1:8081 for management.'
Write-Host 'Phone App 1.5.4+: open the app on the same Wi-Fi or plug in an authorized USB cable. No IP changes needed.'
