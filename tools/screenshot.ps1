param(
    [string]$Name = 'chat',
    [switch]$SkipBuild,
    [switch]$KeepViewport
)

$ErrorActionPreference = 'Continue'
$root = Split-Path -Parent $PSScriptRoot
$workspace = Split-Path -Parent $root
$adb = Join-Path $env:ANDROID_HOME 'platform-tools\adb.exe'
if (-not (Test-Path $adb)) { throw "adb not found at $adb (set ANDROID_HOME)" }

Push-Location $root
try {
    if (-not $SkipBuild) {
        & .\gradlew.bat :app:assembleDebug --console=plain | Select-Object -Last 4
        if ($LASTEXITCODE -ne 0) { throw "gradle build failed ($LASTEXITCODE)" }
    }
    & $adb install -r 'app\build\outputs\apk\debug\app-debug.apk' 2>&1 | Select-Object -Last 1
    if ($LASTEXITCODE -ne 0) { throw "adb install failed ($LASTEXITCODE)" }
    if (-not $KeepViewport) {
        # Match the web reference viewport exactly: 390x844 CSS px at DPR 3.
        & $adb shell wm size 1170x2532 | Out-Null
        & $adb shell wm density 480 | Out-Null
    }
    & $adb shell am force-stop dev.dsh.webnative.debug | Out-Null
    & $adb shell am start -W -n dev.dsh.webnative.debug/dev.dsh.webnative.MainActivity 2>&1 | Select-Object -Last 1
    Start-Sleep -Seconds 3
    $devicePath = "/sdcard/dsh-$Name.png"
    & $adb shell screencap -p $devicePath
    $outDir = Join-Path $root 'docs\reference\android-screens'
    New-Item -ItemType Directory -Force -Path $outDir | Out-Null
    $local = Join-Path $outDir "$Name.png"
    & $adb pull $devicePath $local | Out-Null
    if (-not (Test-Path $local)) { throw "screenshot was not pulled: $local" }
    Write-Output "screenshot: $local ($((Get-Item $local).Length) bytes)"
}
finally {
    Pop-Location
}
