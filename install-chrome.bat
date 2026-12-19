@echo off
echo Installing Google Chrome...
set CHROME_INSTALLER=%TEMP%\chrome_installer.exe
set CHROME_URL=https://dl.google.com/chrome/install/latest/chrome_installer.exe

powershell -Command "Invoke-WebRequest -Uri '%CHROME_URL%' -OutFile '%CHROME_INSTALLER%'"

echo Running Chrome installer (requires admin privileges)...
start /wait "" "%CHROME_INSTALLER%" /silent /install

del %CHROME_INSTALLER%

echo Chrome installation complete.
echo Verify: dir "C:\Program Files\Google\Chrome\Application\chrome.exe"

REM Set CHROME_PATH environment variable for current session
set CHROME_PATH=C:\Program Files\Google\Chrome\Application\chrome.exe
echo CHROME_PATH=%CHROME_PATH%

pause
