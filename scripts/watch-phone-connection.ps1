param(
    [Parameter(Mandatory=$true)][string]$Serial,
    [string]$Adb='E:\Android\SDK\platform-tools\adb.exe'
)
$ErrorActionPreference='Stop'
$taskRoot=Split-Path $PSScriptRoot -Parent
$runtime=Join-Path $taskRoot '.runtime'
$phoneManifest=Join-Path $runtime 'phone-connections.json'
$processManifest=Join-Path $runtime 'local-processes.json'
$lastState=''
function Report-State([string]$State) {
    if($script:lastState -ne $State){Write-Output ((Get-Date -Format 'yyyy-MM-dd HH:mm:ss')+' '+$State);$script:lastState=$State}
}
if(!(Test-Path -LiteralPath $Adb)){throw 'ADB not found.'}
while((Test-Path -LiteralPath $processManifest) -and (Test-Path -LiteralPath $phoneManifest)) {
    try {
        $entry=@(Get-Content -LiteralPath $phoneManifest -Raw | ConvertFrom-Json | Where-Object {$_.serial -eq $Serial -and $_.owned -eq $true})
        if($entry.Count -ne 1 -or $entry[0].phonePort -ne 'tcp:8080' -or $entry[0].targetPort -ne 'tcp:8080'){break}
        $deviceState=(& $Adb -s $Serial get-state 2>$null) -join ''
        if($LASTEXITCODE -ne 0 -or $deviceState.Trim() -ne 'device') {
            Report-State 'Waiting for the selected authorized USB device.'
        } else {
            $mapping=@(& $Adb -s $Serial reverse --list 2>$null | ForEach-Object {
                if($_ -match '^\S+\s+tcp:8080\s+(\S+)$'){$Matches[1]}
            })
            if($LASTEXITCODE -ne 0){Report-State 'Cannot read USB mappings; retrying.'}
            elseif($mapping.Count -gt 0) {
                if($mapping.Count -eq 1 -and $mapping[0] -eq 'tcp:8080'){Report-State 'USB mapping ready.'}
                else {Report-State 'Phone port 8080 has a different mapping; leaving it untouched.'}
            } else {
                $status=Invoke-RestMethod 'http://127.0.0.1:8080/app/v1/status' -TimeoutSec 3
                if($status.code -eq 0 -and $status.data.service -eq 'campus-api' -and $status.data.database -eq 'UP' -and $status.data.redis -eq 'UP') {
                    # Re-read ownership immediately before creating a missing mapping.
                    $stillOwned=@(Get-Content -LiteralPath $phoneManifest -Raw | ConvertFrom-Json | Where-Object {$_.serial -eq $Serial -and $_.owned -eq $true -and $_.phonePort -eq 'tcp:8080' -and $_.targetPort -eq 'tcp:8080'})
                    if(!(Test-Path -LiteralPath $processManifest) -or $stillOwned.Count -ne 1){break}
                    $null=& $Adb -s $Serial reverse --no-rebind tcp:8080 tcp:8080 2>$null
                    if($LASTEXITCODE -eq 0){Report-State 'Restored missing USB mapping.'}
                    else {Report-State 'USB mapping changed or device disconnected; retrying without overwrite.'}
                } else {Report-State 'Waiting for the local campus backend.'}
            }
        }
    } catch {
        # Reconnects and short manifest writes are transient; never log private data.
        Report-State 'Connection unavailable; waiting to retry.'
    }
    Start-Sleep -Seconds 2
}
Report-State 'USB recovery watcher stopped.'
