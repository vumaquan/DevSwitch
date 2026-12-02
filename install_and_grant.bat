@echo off
chcp 65001 >nul
setlocal
set "PKG=com.maquan.devswitch"
set "APK_PATH="
set "ADB_BIN="

if exist "%~dp0DevSwitch-v1.1.0-release.apk" (
    set "APK_PATH=%~dp0DevSwitch-v1.1.0-release.apk"
) else if exist "%~dp0dist\DevSwitch-v1.1.0-release.apk" (
    set "APK_PATH=%~dp0dist\DevSwitch-v1.1.0-release.apk"
)

if "%APK_PATH%"=="" (
    echo [LOI] Khong tim thay file DevSwitch-v1.1.0-release.apk.
    echo Hay tai file APK tu GitHub Releases dat cung thu muc voi file script nay.
    pause
    exit /b 1
)

if exist "%~dp0adb.exe" (
    set "ADB_BIN=%~dp0adb.exe"
) else if exist "%~dp0platform-tools\adb.exe" (
    set "ADB_BIN=%~dp0platform-tools\adb.exe"
) else (
    where adb >nul 2>nul
    if not errorlevel 1 (
        set "ADB_BIN=adb"
    )
)

if "%ADB_BIN%"=="" (
    echo [LOI] Khong tim thay adb.exe tren may.
    echo Cach nhanh nhat:
    echo   1. Mo Terminal/PowerShell va chay: winget install Google.PlatformTools
    echo   2. Hoac tai Android Platform Tools ZIP, giai nen va dat file .apk + .bat vao chung thu muc platform-tools.
    pause
    exit /b 1
)

echo Dang kiem tra thiet bi Android ket noi qua ADB...
"%ADB_BIN%" devices
echo.

echo Dang cai dat %APK_PATH%...
"%ADB_BIN%" install -r "%APK_PATH%"
if errorlevel 1 (
    echo [LOI] Cai dat that bai. Kiem tra ket noi USB, bam Cho phep tren dien thoai va tam tat Auto Blocker tren Samsung.
    pause
    exit /b 1
)

echo Dang cap quyen WRITE_SECURE_SETTINGS (1 lan duy nhat)...
"%ADB_BIN%" shell pm grant %PKG% android.permission.WRITE_SECURE_SETTINGS
if errorlevel 1 (
    echo [LOI] Cap quyen that bai.
    pause
    exit /b 1
)

echo.
echo [THANH CONG] DevSwitch da san sang! Quyen duoc luu vinh vien ke ca khi tat Dev Mode va khoi dong lai may.
pause
