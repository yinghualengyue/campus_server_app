param([string]$Serial='',[string]$Adb='E:\Android\SDK\platform-tools\adb.exe')
$ErrorActionPreference='Stop'
$taskRoot=Split-Path $PSScriptRoot -Parent
$runtime=Join-Path $taskRoot '.runtime'
$manifest=Join-Path $runtime 'phone-connections.json'
if(!(Test-Path -LiteralPath $Adb)){throw 'ADB not found.'}
$devices=@(& $Adb devices | ForEach-Object {if($_ -match '^([^\s]+)\s+device$'){$Matches[1]}})
if(!$Serial){if($devices.Count -ne 1){throw 'Connect and authorize exactly one device, or specify -Serial.'};$Serial=$devices[0]}
if($Serial -notin $devices){throw "Device $Serial is not connected and authorized."}
$status=Invoke-RestMethod 'http://127.0.0.1:8080/app/v1/status' -TimeoutSec 10
if($status.code -ne 0 -or $status.data.service -ne 'campus-api' -or $status.data.database -ne 'UP' -or $status.data.redis -ne 'UP'){throw 'Start start-free-demo.ps1 first.'}
$entries=@()
if(Test-Path -LiteralPath $manifest){$entries=@(Get-Content -LiteralPath $manifest -Raw | ConvertFrom-Json)}
$mapping=@(& $Adb -s $Serial reverse --list | ForEach-Object {
    if($_ -match '^\S+\s+tcp:8080\s+(\S+)$'){$Matches[1]}
})
if($LASTEXITCODE -ne 0){throw 'Cannot read ADB reverse mappings.'}
if($mapping.Count -gt 0 -and ($mapping.Count -ne 1 -or $mapping[0] -ne 'tcp:8080')){throw 'Phone port 8080 has a different mapping; nothing was overwritten.'}
$existing=@($entries | Where-Object {$_.serial -eq $Serial})
$owned=$existing.Count -gt 0 -and $existing[0].owned -eq $true
if($mapping.Count -eq 0){
    & $Adb -s $Serial reverse --no-rebind tcp:8080 tcp:8080
    if($LASTEXITCODE -ne 0){throw 'USB reverse failed.'}
    $owned=$true
}
New-Item -ItemType Directory -Path $runtime -Force | Out-Null
$entries=@($entries | Where-Object {$_.serial -ne $Serial}) + @([pscustomobject]@{serial=$Serial;phonePort='tcp:8080';targetPort='tcp:8080';owned=$owned})
ConvertTo-Json -InputObject $entries -Depth 4 | Set-Content -LiteralPath $manifest -Encoding utf8
$processManifest=Join-Path $runtime 'local-processes.json'
if($owned -and (Test-Path -LiteralPath $processManifest)) {
    $processEntries=@(Get-Content -LiteralPath $processManifest -Raw | ConvertFrom-Json)
    $watchers=@($processEntries | Where-Object {$_.name -eq 'phone-usb-watch' -and $_.serial -eq $Serial})
    $watcherRunning=$false
    foreach($watcher in $watchers) {
        $watcherProcess=Get-Process -Id $watcher.pid -ErrorAction SilentlyContinue
        if($watcherProcess -and $watcherProcess.StartTime.ToUniversalTime().Ticks -eq [long]$watcher.startTicks -and $watcherProcess.Path -eq $watcher.executable){$watcherRunning=$true}
    }
    if(!$watcherRunning) {
        if($Serial -notmatch '^[a-zA-Z0-9._:-]+$'){throw 'Unsupported device serial for the recovery watcher.'}
        $watcherHost=(Get-Process -Id $PID).Path
        $watcherScript=Join-Path $PSScriptRoot 'watch-phone-connection.ps1'
        $arguments='-NoLogo -NoProfile -NonInteractive -File "'+$watcherScript+'" -Serial "'+$Serial+'" -Adb "'+$Adb+'"'
        $watcherProcess=Start-Process -FilePath $watcherHost -ArgumentList $arguments -WindowStyle Hidden -PassThru -WorkingDirectory $taskRoot -RedirectStandardOutput (Join-Path $runtime ('usb-watch-'+$Serial+'.out.log')) -RedirectStandardError (Join-Path $runtime ('usb-watch-'+$Serial+'.err.log'))
        $processEntries=@($processEntries | Where-Object {!($_.name -eq 'phone-usb-watch' -and $_.serial -eq $Serial)}) + @([pscustomobject]@{
            name='phone-usb-watch';serial=$Serial;pid=$watcherProcess.Id;startTicks=$watcherProcess.StartTime.ToUniversalTime().Ticks.ToString();executable=$watcherHost
        })
        ConvertTo-Json -InputObject $processEntries -Depth 4 | Set-Content -LiteralPath $processManifest -Encoding utf8
    }
    Write-Host 'USB auto-recovery is active for this device while the local demo is running.'
} elseif($owned) {Write-Warning 'USB mapping ready. Auto-recovery requires the script-owned local demo; no background watcher was started.'}
& $Adb -s $Serial shell am start -n com.xiaoban.campus/.MainActivity
if($LASTEXITCODE -ne 0){Write-Warning 'USB connection ready, but app launch failed. Install with install-phone.ps1.'}
Write-Host "USB connected: $Serial. Choose USB直连, then 检测连接 in the app. Keep the cable connected."
