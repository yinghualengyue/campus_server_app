param(
    [string]$InterfaceAlias='WLAN',
    [int]$Port=8082,
    [ValidateRange(1024,65535)][int]$BackendPort=8080,
    [string]$Node='E:\Android\pet_app\nodejs\node-v20.11.0-win-x64\node.exe'
)
$ErrorActionPreference='Stop'
$automaticRoot=Split-Path $PSScriptRoot -Parent
if(Test-Path -LiteralPath (Join-Path $automaticRoot 'config/local-connection.json')){
    if($Port -ne 8082){throw 'Automatic connection uses port 8082.'}
    $automaticSettings=Join-Path $automaticRoot '.runtime/wifi-settings.json'
    [pscustomobject]@{enabled=$true;interfaceAlias=$InterfaceAlias;port=8082;lastAddress=''}|ConvertTo-Json|Set-Content -LiteralPath $automaticSettings -Encoding utf8
    & (Join-Path $PSScriptRoot 'start-phone-access.ps1') -BackendPort $BackendPort -EnableWifi
    Write-Host 'Wi-Fi address changes are now handled automatically; USB remains available.'
    return
}
$taskRoot=Split-Path $PSScriptRoot -Parent
$runtime=Join-Path $taskRoot '.runtime'
$manifest=Join-Path $runtime 'local-processes.json'
if(!(Test-Path -LiteralPath $manifest)){throw 'Start the local backend with start-free-demo.ps1 first.'}
if($Port -lt 1024 -or $Port -gt 65535 -or $Port -in @($BackendPort,8080,8081,3306,6379)){throw 'Choose a separate student Wi-Fi port such as 8082.'}
$adapter=Get-NetIPConfiguration -InterfaceAlias $InterfaceAlias
$addresses=@(Get-NetIPAddress -InterfaceAlias $InterfaceAlias -AddressFamily IPv4 | Where-Object {$_.AddressState -eq 'Preferred' -and $_.IPAddress -notlike '169.254.*'})
if(!$adapter.IPv4DefaultGateway -or $addresses.Count -ne 1){throw 'Select one connected Wi-Fi interface with a default gateway and one IPv4 address.'}
$address=$addresses[0].IPAddress;$prefix=[int]$addresses[0].PrefixLength
if($prefix -lt 8 -or $prefix -gt 30){throw 'Unsupported Wi-Fi subnet.'}
$octets=$address.Split('.');$networkNumber=[uint64]0
foreach($octet in $octets){$networkNumber=($networkNumber*256)+[int]$octet}
$block=[math]::Pow(2,32-$prefix);$networkNumber=[uint64]([math]::Floor($networkNumber/$block)*$block)
$network=(@(24,16,8,0)|ForEach-Object {([uint64]($networkNumber -shr $_) -band 255).ToString()}) -join '.'
$health=Invoke-RestMethod "http://127.0.0.1:$BackendPort/app/v1/status" -TimeoutSec 5
if($health.code -ne 0 -or $health.data.database -ne 'UP' -or $health.data.redis -ne 'UP'){throw 'Computer backend is not ready.'}
$entries=@(Get-Content -LiteralPath $manifest -Raw|ConvertFrom-Json)
$existing=@($entries|Where-Object name -eq 'app-wifi')
if($existing.Count -gt 1){throw 'Duplicate Wi-Fi gateway entries; inspect the process manifest.'}
$reuse=$false
if($existing.Count -eq 1){
    $entry=$existing[0];$process=Get-Process -Id $entry.pid -ErrorAction SilentlyContinue
    if($process){
        if($process.StartTime.ToUniversalTime().Ticks -ne [long]$entry.startTicks -or $process.Path -ne $entry.executable){throw 'Wi-Fi gateway process identity changed; it was left untouched.'}
        $existingBackendPort=if($entry.backendPort){[int]$entry.backendPort}else{8080}
        if($entry.address -eq $address -and $entry.port -eq $Port -and $entry.prefix -eq $prefix -and $existingBackendPort -eq $BackendPort){$reuse=$true}else{Stop-Process -Id $process.Id}
    }
}
if(!$reuse){
    if(Get-NetTCPConnection -State Listen -LocalPort $Port -ErrorAction SilentlyContinue){throw 'The selected Wi-Fi port is already in use; no existing process was stopped.'}
    $arguments='"'+(Join-Path $PSScriptRoot 'app-wifi-gateway.mjs')+'" '+$address+' '+$Port+' '+$network+' '+$prefix+' '+$BackendPort
    $started=Start-Process -FilePath $Node -ArgumentList $arguments -WindowStyle Hidden -PassThru -WorkingDirectory $taskRoot -RedirectStandardOutput (Join-Path $runtime 'app-wifi.out.log') -RedirectStandardError (Join-Path $runtime 'app-wifi.err.log')
    $record=[pscustomobject]@{name='app-wifi';pid=$started.Id;startTicks=$started.StartTime.ToUniversalTime().Ticks.ToString();executable=(Resolve-Path -LiteralPath $Node).Path;address=$address;port=$Port;prefix=$prefix;backendPort=$BackendPort}
    $entries=@($entries|Where-Object name -ne 'app-wifi')+@($record)
    ConvertTo-Json -InputObject $entries -Depth 4|Set-Content -LiteralPath $manifest -Encoding utf8
}
$ready=$false
for($attempt=0;$attempt -lt 15;$attempt++){
    try{$result=Invoke-RestMethod "http://${address}:$Port/app/v1/status" -TimeoutSec 2;if($result.code -eq 0){$ready=$true;break}}catch{}
    Start-Sleep -Milliseconds 300
}
if(!$ready){throw 'Wi-Fi gateway did not become ready; see .runtime/app-wifi.err.log.'}
[pscustomobject]@{enabled=$true;interfaceAlias=$InterfaceAlias;port=$Port;lastAddress=$address}|ConvertTo-Json|Set-Content -LiteralPath (Join-Path $runtime 'wifi-settings.json') -Encoding utf8
Write-Host "Wi-Fi student API ready: http://${address}:$Port"
Write-Host 'Phone and computer must stay on the same Wi-Fi. Management and database bindings were not changed.'
