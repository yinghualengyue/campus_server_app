param([string]$Adb='E:\Android\SDK\platform-tools\adb.exe')
$ErrorActionPreference='Stop'
$taskRoot=Split-Path $PSScriptRoot -Parent
$manifest=Join-Path $taskRoot '.runtime\phone-connections.json'
# Stop recovery before removing mappings, so it cannot recreate them during cleanup.
$processManifest=Join-Path $taskRoot '.runtime\local-processes.json'
if(Test-Path -LiteralPath $processManifest) {
    $processEntries=Get-Content -LiteralPath $processManifest -Raw | ConvertFrom-Json
    $watchers=@($processEntries | Where-Object {$_.name -eq 'phone-usb-watch'})
    foreach($watcher in $watchers) {
        $watcherProcess=Get-Process -Id $watcher.pid -ErrorAction SilentlyContinue
        if(!$watcherProcess){continue}
        if($watcherProcess.StartTime.ToUniversalTime().Ticks -eq [long]$watcher.startTicks -and $watcherProcess.Path -eq $watcher.executable) {
            Stop-Process -Id $watcher.pid
        } else {Write-Warning 'USB watcher process identity changed; unrelated process left untouched.'}
    }
}
$pending=[System.Collections.Generic.List[object]]::new()
if(Test-Path -LiteralPath $manifest){
    $entries=Get-Content -LiteralPath $manifest -Raw | ConvertFrom-Json
    $entries=@($entries)
    foreach($entry in $entries){
        if(!$entry.owned){continue}
        if(!(Test-Path -LiteralPath $Adb)){$pending.Add($entry);continue}
        $devices=@(& $Adb devices | ForEach-Object {if($_ -match '^([^\s]+)\s+device$'){$Matches[1]}})
        # Retain disconnected devices for cleanup on reconnection; do not guess their state.
        if($entry.serial -notin $devices){$pending.Add($entry);continue}
        $mapping=@(& $Adb -s $entry.serial reverse --list | ForEach-Object {
            if($_ -match '^\S+\s+tcp:8080\s+(\S+)$'){$Matches[1]}
        })
        if($LASTEXITCODE -ne 0){$pending.Add($entry);continue}
        if($mapping.Count -eq 0){continue}
        if($mapping.Count -ne 1 -or $mapping[0] -ne $entry.targetPort){Write-Warning 'Mapping changed; leaving it untouched.';continue}
        & $Adb -s $entry.serial reverse --remove $entry.phonePort
        if($LASTEXITCODE -ne 0){$pending.Add($entry)}
    }
    if($pending.Count -gt 0){
        ConvertTo-Json -InputObject @($pending.ToArray()) -Depth 4 | Set-Content -LiteralPath $manifest -Encoding utf8
        Write-Warning 'Some USB mappings could not be checked. Reconnect those devices and run this script again.'
    } else {Remove-Item -LiteralPath $manifest}
}
& (Join-Path $PSScriptRoot 'stop-local.ps1')
