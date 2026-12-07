$ErrorActionPreference='Stop'
$taskRoot=Split-Path $PSScriptRoot -Parent
$runtime=Join-Path $taskRoot '.runtime'
$manifest=Join-Path $runtime 'local-processes.json'
if(!(Test-Path -LiteralPath $manifest)){Write-Host 'No script-owned processes recorded.';return}
& (Join-Path $PSScriptRoot 'stop-phone-access.ps1')
$entries=Get-Content -LiteralPath $manifest -Raw | ConvertFrom-Json
$entries=@($entries)
[array]::Reverse($entries)
$pending=[System.Collections.Generic.List[object]]::new()
foreach($entry in $entries) {
    $process=Get-Process -Id $entry.pid -ErrorAction SilentlyContinue
    if($null -eq $process){continue}
    # PID reuse must never stop an unrelated process.
    $expectedTicks=if($entry.startTicks){[long]$entry.startTicks}else{([datetime]$entry.started).ToUniversalTime().Ticks}
    if($process.StartTime.ToUniversalTime().Ticks -ne $expectedTicks -or $process.Path -ne $entry.executable){Write-Warning "Skipped changed process ID $($entry.pid)";$pending.Add($entry);continue}
    Stop-Process -Id $entry.pid
    Write-Host "Stopped script-owned $($entry.name) ($($entry.pid))"
}
if($pending.Count -gt 0){ConvertTo-Json -InputObject @($pending.ToArray()) -Depth 4 | Set-Content -LiteralPath $manifest -Encoding utf8;throw 'Some process identities changed; manifest retained for manual inspection. No unrelated processes were stopped.'}
Remove-Item -LiteralPath $manifest
Write-Host 'MySQL and pre-existing services were left untouched. Logs remain in .runtime.'
