@echo off
cd /d "%~dp0"
where gradle >nul 2>nul
if errorlevel 1 (
 echo Gradle 9.6.0 and JDK 17 are required. Open this folder in Android Studio or use GitHub Actions.
 pause
 exit /b 1
)
call gradle :app:assembleDebug --no-daemon
if errorlevel 1 (echo Build failed. See errors above.& pause & exit /b 1)
echo APKs: app\build\outputs\apk\debug\
pause
