param([string]$Serial='', [string]$Adb='E:\Android\SDK\platform-tools\adb.exe')
$ErrorActionPreference='Stop'
$taskRoot=Split-Path $PSScriptRoot -Parent
$apk=Join-Path $taskRoot 'app\build\outputs\apk\debug\app-debug.apk'
if(!(Test-Path -LiteralPath $apk)){throw 'Build the APK first: .\gradlew.bat :app:assembleDebug'}
$devices=@(& $Adb devices | ForEach-Object {if($_ -match '^([^\s]+)\s+device$'){$Matches[1]}})
if(!$Serial){if($devices.Count -ne 1){throw 'Connect and authorize exactly one device, or pass -Serial from adb devices.'};$Serial=$devices[0]}
if($Serial -notin $devices){throw "Device $Serial is not connected and authorized."}
& $Adb -s $Serial install -r $apk
if($LASTEXITCODE -ne 0){throw 'Install failed. Existing app data was not cleared.'}
& $Adb -s $Serial shell am start -n com.xiaoban.campus/.MainActivity
Write-Host 'Installed and launched 校伴. App data is preserved. App 1.5.4+ automatically finds the running computer backend over Wi-Fi or authorized USB; use the one-click backend launcher.'
