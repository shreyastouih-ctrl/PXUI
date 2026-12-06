$ErrorActionPreference = "Stop"

$env:JAVA_HOME = if ($env:JAVA_HOME) { $env:JAVA_HOME } else { "$env:LOCALAPPDATA\Programs\jdk-17\jdk-17.0.21.1+2" }
$env:ANDROID_HOME = if ($env:ANDROID_HOME) { $env:ANDROID_HOME } else { "$env:LOCALAPPDATA\Android\Sdk" }
$env:PATH = "$env:JAVA_HOME\bin;$env:USERPROFILE\AppData\AndroidCLI;$env:ANDROID_HOME\platform-tools;$env:PATH"

$evidenceDir = Join-Path $PSScriptRoot "..\.harness\evidence"
New-Item -ItemType Directory -Force -Path $evidenceDir | Out-Null

Write-Host "Running unit tests and assembling debug APK..."
& "$PSScriptRoot\..\gradlew.bat" testDebugUnitTest assembleDebug --no-daemon
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }

$apk = Join-Path $PSScriptRoot "..\app\build\outputs\apk\debug\app-debug.apk"
if (-not (Test-Path $apk)) { throw "Missing debug APK at $apk" }

$devices = (adb devices) -split "`n" | Where-Object { $_ -match "\tdevice$" }
if (-not $devices) {
    Write-Host "Starting headless emulator pxui_pixel..."
    android emulator start --headless pxui_pixel
    if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
    $startedEmulator = $true
} else {
    $startedEmulator = $false
}

try {
    Write-Host "Installing and launching PXUI Launcher..."
    android install --apks="$apk"
    if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }

    adb shell am start -n "com.pxui.launcher/.MainActivity" | Out-Null
    Start-Sleep -Seconds 3

    $homePng = Join-Path $evidenceDir "home-screen.png"
    android screen capture -o $homePng
    Write-Host "Captured $homePng"
}
finally {
    if ($startedEmulator) {
        Write-Host "Stopping emulator launched by harness..."
        adb emu kill | Out-Null
    }
}
