@echo off
setlocal EnableExtensions EnableDelayedExpansion
cd /d "%~dp0"
title venice-spy
color 0b

set "PY="
for %%C in (py.exe python.exe python3.exe) do call :try "%%C"
if not defined PY for /d %%D in ("%LocalAppData%\Programs\Python\Python3*") do if exist "%%D\python.exe" set "PY=%%D\python.exe"
if not defined PY for /d %%D in ("C:\Python3*") do if exist "%%D\python.exe" set "PY=%%D\python.exe"
if not defined PY for /d %%D in ("%ProgramFiles%\Python3*") do if exist "%%D\python.exe" set "PY=%%D\python.exe"
if not defined PY goto :nopy

"%PY%" -c "import sys;sys.exit(0 if sys.version_info>=(3,9) else 1)" 2>nul || goto :oldpy
"%PY%" -c "import tkinter" 2>nul || goto :notk

"%PY%" -c "import cryptography,PIL" 2>nul
if errorlevel 1 (
  echo installing dependencies, one moment...
  "%PY%" -m pip install --disable-pip-version-check -q -r requirements.txt
  "%PY%" -c "import cryptography,PIL" 2>nul || goto :nodeps
)

if /i "%1"=="doctor" (
  "%PY%" doctor.py
  goto :end
)

"%PY%" VenicePanel.py
if errorlevel 1 goto :crashed
goto :end

:try
if defined PY exit /b 0
for /f "delims=" %%P in ('where %~1 2^>nul') do (
  if not defined PY (
    echo %%~P|find /i "\WindowsApps\" >nul
    if errorlevel 1 set "PY=%%~P"
  )
)
exit /b 0

:nopy
echo.
echo  Python 3.9+ is not installed.
echo  Get it from https://www.python.org/downloads/ and tick
echo  "Add python.exe to PATH" in the installer.
echo.
start "" https://www.python.org/downloads/
goto :end

:oldpy
echo.
echo  Python found but older than 3.9: "%PY%"
goto :end

:notk
echo.
echo  This Python has no tkinter. Reinstall it with the default options.
goto :end

:nodeps
echo.
echo  pip could not install cryptography / pillow. Run as admin:
echo    "%PY%" -m pip install -r requirements.txt
goto :end

:crashed
echo.
echo  The panel crashed. Full traceback:
echo    %LOCALAPPDATA%\venice-spy\crash.txt
goto :end

:end
echo.
pause