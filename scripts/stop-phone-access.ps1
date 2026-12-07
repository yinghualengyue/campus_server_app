param([string]$Adb='E:\Android\SDK\platform-tools\adb.exe')
$ErrorActionPreference='Stop'
$runtime=Join-Path (Split-Path $PSScriptRoot -Parent) '.runtime'
$manifest=Join-Path $runtime 'local-processes.json'
if(Test-Path -LiteralPath $manifest){
    $managed=Get-Content -LiteralPath $manifest -Raw|ConvertFrom-Json
    foreach($entry in @($managed|Where-Object name -eq 'phone-access')){
        $process=Get-Process -Id $entry.pid -ErrorAction SilentlyContinue
        if($process){
            if($process.StartTime.ToUniversalTime().Ticks.ToString() -ne $entry.startTicks -or $process.Path -ne $entry.executable){throw 'Connection monitor identity changed; left untouched.'}
            Stop-Process -Id $process.Id
            $null=$process.WaitForExit(4000)
        }
    }
}
# The monitor is stopped before removing mappings, so it cannot recreate them.
$mappingFile=Join-Path $runtime 'auto-phone-mappings.json'
if(!(Test-Path -LiteralPath $mappingFile)){return}
$owned=Get-Content -LiteralPath $mappingFile -Raw|ConvertFrom-Json
$pending=@{}
$devices=if(Test-Path -LiteralPath $Adb){@(& $Adb devices|ForEach-Object{if($_ -match '^([^\s]+)\s+device$'){$Matches[1]}})}else{@()}
foreach($property in $owned.PSObject.Properties){
    $serial=$property.Name;$entry=$property.Value
    if(!$entry.owned -or $entry.phonePort -ne 'tcp:8082' -or $entry.targetPort -ne 'tcp:8082'){continue}
    if($serial -notin $devices){$pending[$serial]=$entry;continue}
    $targets=@(& $Adb -s $serial reverse --list|ForEach-Object{if($_ -match '^\S+\s+tcp:8082\s+(\S+)$'){$Matches[1]}})
    if($LASTEXITCODE -ne 0){$pending[$serial]=$entry;continue}
    if($targets.Count -eq 1 -and $targets[0] -eq 'tcp:8082'){
        & $Adb -s $serial reverse --remove tcp:8082
        if($LASTEXITCODE -ne 0){$pending[$serial]=$entry}
    }
}
$pending|ConvertTo-Json -Depth 4|Set-Content -LiteralPath $mappingFile -Encoding utf8
Write-Host 'Automatic connection monitor stopped; unrelated mappings were preserved.'
