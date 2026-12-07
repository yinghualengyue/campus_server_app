$ErrorActionPreference='Stop'
$taskRoot=Split-Path $PSScriptRoot -Parent
$manifest=Join-Path $taskRoot '.runtime\local-processes.json'
if(Test-Path -LiteralPath $manifest){
    $entries=@(Get-Content -LiteralPath $manifest -Raw|ConvertFrom-Json)
    foreach($entry in @($entries|Where-Object name -eq 'app-wifi')){
        $process=Get-Process -Id $entry.pid -ErrorAction SilentlyContinue
        if(!$process){continue}
        if($process.StartTime.ToUniversalTime().Ticks -ne [long]$entry.startTicks -or $process.Path -ne $entry.executable){throw 'Wi-Fi process identity changed; no unrelated process was stopped.'}
        Stop-Process -Id $process.Id
    }
    ConvertTo-Json -InputObject @($entries|Where-Object name -ne 'app-wifi') -Depth 4|Set-Content -LiteralPath $manifest -Encoding utf8
}
$settings=Join-Path $taskRoot '.runtime\wifi-settings.json'
if(Test-Path -LiteralPath $settings){$saved=Get-Content -LiteralPath $settings -Raw|ConvertFrom-Json;$saved.enabled=$false;$saved|ConvertTo-Json|Set-Content -LiteralPath $settings -Encoding utf8}
Write-Host 'Wi-Fi access disabled; computer backend, management and USB remain available.'
