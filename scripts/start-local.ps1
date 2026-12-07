param(
    [string]$BackendRoot = 'E:\TRAE项目\ruoyi\ruoyi',
    [string]$Java = 'E:\Android\Android Studio\jbr\bin\java.exe',
    [string]$Redis = 'E:\redis\redis-server.exe',
    [string]$Node = 'E:\Android\pet_app\nodejs\node-v20.11.0-win-x64\node.exe',
    [int]$AdminPort = 8081,
    [ValidateRange(1024,65535)][int]$BackendPort = 8080,
    [string]$ExtraConfig = '',
    [switch]$LoopbackOnly
)
$ErrorActionPreference='Stop'
if($BackendPort -in @($AdminPort,3306,6379)){throw 'Backend port must be separate from admin and database ports.'}
$taskRoot=Split-Path $PSScriptRoot -Parent
$runtime=Join-Path $taskRoot '.runtime'
$manifest=Join-Path $runtime 'local-processes.json'
if(Test-Path -LiteralPath $manifest){throw 'Found a previous process manifest. Run stop-local.ps1 before starting again.'}
$BackendRoot=(Resolve-Path -LiteralPath $BackendRoot).Path
$jar=Join-Path $BackendRoot 'ruoyi-admin\target\ruoyi-admin.jar'
$dist=Join-Path $BackendRoot 'ruoyi-ui\dist'
foreach($required in @($Java,$Redis,$Node,$jar,(Join-Path $dist 'index.html'))){if(!(Test-Path -LiteralPath $required)){throw "Missing required file: $required"}}
$javaArguments='-jar "'+$jar+'"'
$javaArguments+=' --server.port='+$BackendPort
if($ExtraConfig){$taskConfig=(Resolve-Path -LiteralPath $ExtraConfig).Path;$taskConfigUri=([uri]$taskConfig).AbsoluteUri;$javaArguments+=' "--spring.config.additional-location='+$taskConfigUri+'"'}
if($LoopbackOnly){$javaArguments+=' --server.address=127.0.0.1'}
New-Item -ItemType Directory -Path $runtime -Force | Out-Null
$owned=[System.Collections.Generic.List[object]]::new()
function Port-Open([int]$Port){[bool](Get-NetTCPConnection -State Listen -LocalPort $Port -ErrorAction SilentlyContinue)}
function Save-Manifest {ConvertTo-Json -InputObject @($owned.ToArray()) -Depth 4 | Set-Content -LiteralPath $manifest -Encoding utf8}
function Start-Owned([string]$Name,[string]$Exe,[string]$Arguments,[string]$Directory){
    $process=Start-Process -FilePath $Exe -ArgumentList $Arguments -WorkingDirectory $Directory -WindowStyle Hidden -PassThru -RedirectStandardOutput (Join-Path $runtime "$Name.out.log") -RedirectStandardError (Join-Path $runtime "$Name.err.log")
    $owned.Add([pscustomobject]@{name=$Name;pid=$process.Id;startTicks=$process.StartTime.ToUniversalTime().Ticks.ToString();executable=(Resolve-Path -LiteralPath $Exe).Path})
    Save-Manifest
}
try {
    if(!(Port-Open 3306)){throw 'Start and configure MySQL first; this script never creates, migrates, or stops your database.'}
    if(!(Port-Open 6379)) {
        # Local development only: persistence is disabled, tokens need not survive restarts.
        $redisConfig=Join-Path $runtime 'redis-local.conf'
        @('bind 127.0.0.1','port 6379','appendonly no','save ""','protected-mode yes',('dir "'+$runtime.Replace('\','/')+'"')) | Set-Content -LiteralPath $redisConfig -Encoding ascii
        Start-Owned 'redis' $Redis ('"'+$redisConfig+'"') $runtime
    } else {Write-Host 'Redis already running; it is not owned by this script and will not be stopped.'}
    if(!(Port-Open $BackendPort)){Start-Owned 'backend' $Java $javaArguments $BackendRoot}
    else {
        if($LoopbackOnly){throw 'Free demo refuses to reuse an existing backend. Stop it explicitly before applying loopback-only settings.'}
        Write-Host "Port $BackendPort already running; this script will not stop that process."
    }
    $ready=$false
    for($attempt=0;$attempt -lt 60;$attempt++) {
        try {$response=Invoke-RestMethod "http://127.0.0.1:$BackendPort/captchaImage" -TimeoutSec 2; if($response.code -eq 200){$ready=$true;break}}catch{}
        Start-Sleep -Milliseconds 1000
    }
    if(!$ready){throw 'Backend did not become ready. See .runtime/backend.err.log and backend.out.log.'}
    if(Port-Open $AdminPort){throw "Admin preview port $AdminPort is already used."}
    Start-Owned 'admin' $Node ('"'+(Join-Path $PSScriptRoot 'admin-preview.mjs')+'" "'+$dist+'" '+$AdminPort+' http://127.0.0.1:'+$BackendPort) $taskRoot
    Write-Host "Admin: http://127.0.0.1:$AdminPort ; App emulator: http://10.0.2.2:$BackendPort"
    Write-Host 'Stop with scripts/stop-local.ps1. Only processes created by this script are stopped.'
} catch {if(Test-Path -LiteralPath $manifest){& (Join-Path $PSScriptRoot 'stop-local.ps1')};throw}
