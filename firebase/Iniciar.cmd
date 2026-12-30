@echo off
setlocal
cd /d "%~dp0.."
set "JAVA_HOME=%CD%\runtime"
set "PATH=%JAVA_HOME%\bin;%CD%\node;%PATH%"
set "FIREBASE_EMULATORS_PATH=%CD%\firebase-emulators"
set "ULS_ADB=%CD%\adb\adb.exe"
set "CI=true"
set "NO_UPDATE_NOTIFIER=1"
set "NODE_NO_WARNINGS=1"
set "ULS_DEMO_TEST="
echo ULS+ Demo - teste local
echo Ligue um unico dispositivo Android com depuracao USB ou inicie um emulador.
"%ULS_ADB%" devices
"%ULS_ADB%" get-state >nul 2>nul
if errorlevel 1 (
    echo Selecione um dispositivo e autorize a depuracao. Volte a abrir este ficheiro.
    pause
    exit /b 1
)
set "RESTORE="
if exist "dados-locais\firebase-export-metadata.json" set "RESTORE=--import dados-locais"
node firebase-cli\node_modules\firebase-tools\lib\bin\firebase.js emulators:exec --project demo-ulsplus --config firebase/demo.json --only auth,firestore %RESTORE% --export-on-exit dados-locais "node firebase/demo.cjs"
pause
