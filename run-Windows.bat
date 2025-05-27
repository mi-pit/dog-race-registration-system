@echo off
REM --------------------------------------------------------
REM Resolve the directory this script lives in (even via link)
REM --------------------------------------------------------
SETLOCAL ENABLEDELAYEDEXPANSION

REM %~dp0 is the directory of this batch file, with trailing backslash
SET "SCRIPT_DIR=%~dp0"

REM CD into the script directory
PUSHD "%SCRIPT_DIR%" || (
  ECHO Failed to change directory to %SCRIPT_DIR%
  EXIT /B 1
)

REM --------------------------------------------------------
REM Launch the JavaFX application
REM --------------------------------------------------------
REM Adjust the module‐path to point to your Windows SDK lib folder:
SET "JAVAFX_LIB=javafx-sdk-windows\lib"

REM Run the main class
java ^
  --module-path "%JAVAFX_LIB%" ^
  --add-modules javafx.controls,javafx.fxml ^
  -cp "regsys.jar" ^
  cz.muni.fi.pb175.regsys.Main

REM Return to original directory
POPd
ENDLOCAL

