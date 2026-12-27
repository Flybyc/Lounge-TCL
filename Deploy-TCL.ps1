param([string]$Tv=$env:LOUNGE_TV,[switch]$Install,[switch]$Debug)
$ErrorActionPreference='Stop'
if (!$Tv) { throw 'Indiquez -Tv IP:5555 ou définissez LOUNGE_TV.' }
$adb="$HOME\AppData\Local\Android\Sdk\platform-tools\adb.exe"
if ($env:ANDROID_HOME) { $adb="$env:ANDROID_HOME\platform-tools\adb.exe" }
if (!(Test-Path $adb)) { $adb=(Get-Command adb.exe -ErrorAction Stop).Source }
function Invoke-Tv([string[]]$Command) {
    $out=& $adb -s $Tv @Command
    if ($LASTEXITCODE -ne 0) { throw "ADB failed. $out" }
    return ($out -join [Environment]::NewLine).Trim()
}
& $adb connect $Tv
if ((Invoke-Tv @('get-state')) -ne 'device') { throw 'TV not authorized or unavailable' }
if ((Invoke-Tv @('shell','getprop','ro.product.model')) -ne 'AFTDEC012E') { throw 'Unexpected TV model' }
$pkg='tv.lounge.launcher.tcl'
$variant='release'
if ($Debug) { $pkg+='.debug'; $variant='debug' }
function Show-TvState {
    Invoke-Tv @('shell','dumpsys','package',$pkg) | Select-String -Pattern 'versionName=\S+|versionCode=\d+' -AllMatches | ForEach-Object { $_.Matches.Value }
    Invoke-Tv @('shell','cmd','appops','get',$pkg,'GET_USAGE_STATS')
    Invoke-Tv @('shell','settings','get','secure','enabled_accessibility_services')
    Invoke-Tv @('shell','cmd','package','resolve-activity','--brief','-a','android.intent.action.MAIN','-c','android.intent.category.HOME')
    (Invoke-Tv @('shell','dumpsys','window','windows')) -split '\r?\n' | Select-String 'mCurrentFocus'
}
if (!$Install) { Show-TvState; return }
$apk=Join-Path $PSScriptRoot "android\app\build\outputs\apk\$variant\app-$variant.apk"
if (!(Test-Path -LiteralPath $apk)) { throw "Build first. Missing $apk" }
if (!$Debug -and !(Invoke-Tv @('shell','pm','path',$pkg)).StartsWith('package:')) { throw 'No existing TCL installation. Check package before upgrade.' }
$result=Invoke-Tv @('install','-r',$apk)
if ($result -notmatch '(?m)^Success\s*$') { throw $result }
Invoke-Tv @('shell','am','start','-W','-n',"$pkg/tv.lounge.launcher.MainActivity")
Show-TvState
