param([ValidateRange(1024,65535)][int]$BackendPort=8083,[switch]$EnableWifi,[string]$Node='E:\Android\pet_app\nodejs\node-v20.11.0-win-x64\node.exe',[string]$Adb='E:\Android\SDK\platform-tools\adb.exe')
$ErrorActionPreference='Stop'
$taskRoot=Split-Path $PSScriptRoot -Parent
$runtime=Join-Path $taskRoot '.runtime'
$manifest=Join-Path $runtime 'local-processes.json'
if(!(Test-Path -LiteralPath $manifest)){throw 'Start the computer backend first.'}
$health=Invoke-RestMethod "http://127.0.0.1:$BackendPort/app/v1/status" -TimeoutSec 5
if($health.code -ne 0 -or $health.data.database -ne 'UP' -or $health.data.redis -ne 'UP'){throw 'Computer backend is not ready.'}
& $Node (Join-Path $PSScriptRoot 'phone-access.mjs') $taskRoot --init
if($LASTEXITCODE -ne 0){throw 'Local connection identity could not be loaded.'}
$entries=Get-Content -LiteralPath $manifest -Raw|ConvertFrom-Json
$entries=@($entries)
$existing=@($entries|Where-Object name -eq 'phone-access')
if($existing.Count -gt 1){throw 'Duplicate connection monitor registration.'}
if($existing.Count -eq 1){
    $process=Get-Process -Id $existing[0].pid -ErrorAction SilentlyContinue
    if($process){
        if($process.StartTime.ToUniversalTime().Ticks.ToString() -ne $existing[0].startTicks -or $process.Path -ne $existing[0].executable){throw 'Connection monitor identity changed; left untouched.'}
        if([int]$existing[0].backendPort -ne $BackendPort){throw 'Connection monitor targets a different backend. Stop it explicitly first.'}
        if($EnableWifi){$settings=Get-Content (Join-Path $runtime 'wifi-settings.json') -Raw|ConvertFrom-Json;$settings.enabled=$true;$settings|ConvertTo-Json|Set-Content (Join-Path $runtime 'wifi-settings.json') -Encoding utf8}
        Write-Host 'Automatic phone connection is already running.';return
    }
}
# Migrate only the legacy gateway owned by these scripts. The backend stays running.
foreach($entry in @($entries|Where-Object name -eq 'app-wifi')){
    $process=Get-Process -Id $entry.pid -ErrorAction SilentlyContinue
    if($process){if($process.StartTime.ToUniversalTime().Ticks.ToString() -ne $entry.startTicks -or $process.Path -ne $entry.executable){throw 'Legacy gateway identity changed; left untouched.'};Stop-Process -Id $process.Id}
}
if(Get-NetTCPConnection -State Listen -LocalPort 8082 -ErrorAction SilentlyContinue){throw 'Port 8082 is in use by another process; it was left untouched.'}
$settingsPath=Join-Path $runtime 'wifi-settings.json'
$settings=if(Test-Path -LiteralPath $settingsPath){Get-Content -LiteralPath $settingsPath -Raw|ConvertFrom-Json}else{[pscustomobject]@{enabled=$true;interfaceAlias='WLAN';port=8082;lastAddress=''}}
if($EnableWifi){$settings.enabled=$true}
$settings|ConvertTo-Json|Set-Content -LiteralPath $settingsPath -Encoding utf8
$stateFile=Join-Path $runtime 'phone-access-state.json'
if(Test-Path -LiteralPath $stateFile){Remove-Item -LiteralPath $stateFile}
$arguments='"'+(Join-Path $PSScriptRoot 'phone-access.mjs')+'" "'+$taskRoot+'" '+$BackendPort+' "'+$Adb+'"'
$started=Start-Process -FilePath $Node -ArgumentList $arguments -WindowStyle Hidden -PassThru -WorkingDirectory $taskRoot -RedirectStandardOutput (Join-Path $runtime 'phone-access.out.log') -RedirectStandardError (Join-Path $runtime 'phone-access.err.log')
$record=[pscustomobject]@{name='phone-access';pid=$started.Id;startTicks=$started.StartTime.ToUniversalTime().Ticks.ToString();executable=(Resolve-Path -LiteralPath $Node).Path;backendPort=$BackendPort}
ConvertTo-Json -InputObject (@($entries|Where-Object {$_.name -notin @('app-wifi','phone-access')})+@($record)) -Depth 4|Set-Content -LiteralPath $manifest -Encoding utf8
for($attempt=0;$attempt -lt 24;$attempt++){
    if(Test-Path -LiteralPath $stateFile){try{$state=Get-Content -LiteralPath $stateFile -Raw|ConvertFrom-Json;if($state.localReady){Write-Host 'Automatic phone connection ready: same Wi-Fi or authorized USB; no IP entry required in App 1.5.4+.';return}}catch{}}
    if($started.HasExited){throw 'Connection monitor exited; check phone-access.err.log.'}
    Start-Sleep -Milliseconds 300
}
throw 'Connection monitor did not become ready; backend was left running.'
