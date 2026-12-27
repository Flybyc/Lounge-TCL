param([switch]$Release)
$ErrorActionPreference = 'Stop'
Set-Location $PSScriptRoot
function Invoke-Checked([string]$Tool, [string[]]$Arguments) {
    & $Tool @Arguments
    if ($LASTEXITCODE -ne 0) { throw "Failure in $Tool ($LASTEXITCODE)" }
}
if (!$env:ANDROID_HOME) { $env:ANDROID_HOME="$HOME\AppData\Local\Android\Sdk" }
if (!$env:ANDROID_NDK_HOME) { $env:ANDROID_NDK_HOME="$env:ANDROID_HOME\ndk\27.2.12479018" }
if (!(Test-Path "$env:ANDROID_NDK_HOME\build\cmake\android.toolchain.cmake")) { throw "Android NDK missing at $env:ANDROID_NDK_HOME" }
if (!$env:JAVA_HOME -and (Test-Path "C:\Program Files\Java\jdk-17")) { $env:JAVA_HOME="C:\Program Files\Java\jdk-17" }
foreach ($tool in 'cargo','cargo-ndk','pnpm.cmd','python','cmake','bash') { Get-Command $tool -ErrorAction Stop | Out-Null }
$publisher=$env:LOUNGE_PUBLISHER_KEY
if (!$publisher) { $publisher="$HOME\.config\lounge\publisher.key" }
if ($Release -and !(Test-Path -LiteralPath $publisher)) { throw 'Use the original plugin publisher key for the upgrade. Set LOUNGE_PUBLISHER_KEY locally.' }
if ($Release -and !(Select-String -Path "$HOME\.gradle\gradle.properties" -Pattern '^\s*lounge\.storeFile\s*=\s*\S' -Quiet)) { throw 'Configure the original Android signing key in user Gradle properties.' }
Push-Location companion
try {
    Invoke-Checked pnpm.cmd @('install','--frozen-lockfile')
    Invoke-Checked pnpm.cmd @('build')
} finally { Pop-Location }
Push-Location plugins
try { Invoke-Checked cargo @('test','--locked','-p','lounge-plugin-jellyfin') } finally { Pop-Location }
$bash = "C:\Program Files\Git\bin\bash.exe"
if (!(Test-Path $bash)) { $bash='bash' }
if ($env:LOUNGE_PUBLISHER_KEY) { $env:LOUNGE_PUBLISHER_KEY=$publisher.Replace('\','/') }
Invoke-Checked $bash @('tools/plugins/build.sh')
if (!(Test-Path android/app/src/main/assets/plugins/jellyfin.lgp)) { throw 'Missing TCL Jellyfin plugin' }
Push-Location android
try {
    $task=if($Release){':app:assembleRelease'}else{':app:assembleDebug'}
    Invoke-Checked .\gradlew.bat @($task)
} finally { Pop-Location }
