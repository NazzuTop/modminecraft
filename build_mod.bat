@echo off
chcp 65001 >nul
setlocal EnableDelayedExpansion

echo ==========================================
echo   Сборка мода QuickNotes (Minecraft 26.3)
echo ==========================================
echo.

set "WORK_ROOT=%LOCALAPPDATA%\QuickNotesBuild"
set "JDK_DIR=%WORK_ROOT%\jdk25"
set "GRADLE_DIR=%WORK_ROOT%\gradle"
set "PROJ_DIR=%WORK_ROOT%\project"
set "GRADLE_USER_HOME=%WORK_ROOT%\gradle-home"

if not exist "%WORK_ROOT%" mkdir "%WORK_ROOT%"
if not exist "%GRADLE_USER_HOME%" mkdir "%GRADLE_USER_HOME%"

if not exist "%JDK_DIR%\bin\javac.exe" (
    echo [1/4] Скачивание JDK 25...
    if exist "%JDK_DIR%" rmdir /s /q "%JDK_DIR%"
    mkdir "%JDK_DIR%"
    powershell -NoProfile -ExecutionPolicy Bypass -Command "$ProgressPreference='SilentlyContinue'; Invoke-WebRequest -Uri 'https://api.adoptium.net/v3/binary/latest/25/ga/windows/x64/jdk/hotspot/normal/eclipse' -OutFile '%WORK_ROOT%\jdk25.zip'; Expand-Archive -Path '%WORK_ROOT%\jdk25.zip' -DestinationPath '%WORK_ROOT%\jdk25_tmp' -Force; $sub = Get-ChildItem '%WORK_ROOT%\jdk25_tmp' | Select-Object -First 1; Move-Item ($sub.FullName + '\*') '%JDK_DIR%'; Remove-Item '%WORK_ROOT%\jdk25_tmp' -Recurse -Force; Remove-Item '%WORK_ROOT%\jdk25.zip' -Force"
    if not exist "%JDK_DIR%\bin\javac.exe" (
        echo [ОШИБКА] Не удалось скачать или распаковать JDK 25.
        pause
        exit /b 1
    )
) else (
    echo [1/4] JDK 25 уже установлена.
)

set "JAVA_HOME=%JDK_DIR%"
set "PATH=%JDK_DIR%\bin;%PATH%"

set "GRADLE_BIN=%GRADLE_DIR%\gradle-9.6.0\bin\gradle.bat"
if not exist "%GRADLE_BIN%" (
    echo [2/4] Скачивание Gradle 9.6.0...
    if not exist "%GRADLE_DIR%" mkdir "%GRADLE_DIR%"
    powershell -NoProfile -ExecutionPolicy Bypass -Command "$ProgressPreference='SilentlyContinue'; Invoke-WebRequest -Uri 'https://services.gradle.org/distributions/gradle-9.6.0-bin.zip' -OutFile '%WORK_ROOT%\gradle.zip'; Expand-Archive -Path '%WORK_ROOT%\gradle.zip' -DestinationPath '%GRADLE_DIR%' -Force; Remove-Item '%WORK_ROOT%\gradle.zip' -Force"
    if not exist "%GRADLE_BIN%" (
        echo [ОШИБКА] Не удалось скачать или распаковать Gradle.
        pause
        exit /b 1
    )
) else (
    echo [2/4] Gradle 9.6.0 уже скачан.
)

echo [3/4] Сборка мода...
if exist "%PROJ_DIR%\src" rmdir /s /q "%PROJ_DIR%\src"
if not exist "%PROJ_DIR%" mkdir "%PROJ_DIR%"
xcopy /E /I /Y "%~dp0src" "%PROJ_DIR%\src" >nul
xcopy /E /I /Y "%~dp0gradle" "%PROJ_DIR%\gradle" >nul
copy /Y "%~dp0build.gradle" "%PROJ_DIR%\build.gradle" >nul
copy /Y "%~dp0gradle.properties" "%PROJ_DIR%\gradle.properties" >nul
copy /Y "%~dp0settings.gradle" "%PROJ_DIR%\settings.gradle" >nul

for /f "usebackq delims=" %%D in (`powershell -NoProfile -Command "[Environment]::GetFolderPath('Desktop')"`) do set "DESKTOP_DIR=%%D"

cd /d "%PROJ_DIR%"
call "%GRADLE_BIN%" build --no-daemon > "%WORK_ROOT%\build.log" 2>&1
if errorlevel 1 (
    echo.
    echo [ОШИБКА] Сборка завершилась с ошибкой. Причина:
    echo ------------------------------------------
    powershell -NoProfile -Command "Get-Content '%WORK_ROOT%\build.log' | Select-Object -Last 25"
    echo ------------------------------------------
    if defined DESKTOP_DIR (
        copy /Y "%WORK_ROOT%\build.log" "%DESKTOP_DIR%\quicknotes_error.log" >nul
        echo Полный лог сохранён на Рабочий стол: quicknotes_error.log
    )
    pause
    exit /b 1
)

echo [4/4] Сохранение готового .jar на Рабочий стол...
set "MOD_JAR=%PROJ_DIR%\build\libs\quicknotes-1.0.0+26.3.jar"
if not exist "%MOD_JAR%" (
    echo [ОШИБКА] Файл мода не найден в build\libs\
    pause
    exit /b 1
)

if defined DESKTOP_DIR (
    copy /Y "%MOD_JAR%" "%DESKTOP_DIR%\quicknotes-1.0.0+26.3.jar" >nul
    echo.
    echo ГОТОВО! Файл мода сохранён на Рабочем столе:
    echo   %DESKTOP_DIR%\quicknotes-1.0.0+26.3.jar
) else (
    copy /Y "%MOD_JAR%" "%~dp0quicknotes-1.0.0+26.3.jar" >nul
    echo.
    echo ГОТОВО! Файл мода сохранён рядом со скриптом:
    echo   %~dp0quicknotes-1.0.0+26.3.jar
)

echo.
echo Теперь перенесите quicknotes-1.0.0+26.3.jar в папку mods (вместе с Fabric API для 26.3).
pause
