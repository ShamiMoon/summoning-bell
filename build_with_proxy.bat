@echo off
chcp 65001 >nul
echo ========================================================
echo   Summoning Bell (1.20.1 Forge) 本地构建脚本
echo ========================================================
set /p PROXY_PORT=请输入本地代理HTTP端口(如 7890，直接回车则不走代理): 

if "%PROXY_PORT%"=="" (
    echo [INFO] 使用直连模式开始构建...
    call gradlew.bat clean build --no-daemon -Dorg.gradle.jvmargs="-Xmx3G -Djavax.net.ssl.trustStoreType=WINDOWS-ROOT" -Dnet.minecraftforge.gradle.check.certs=false
) else (
    echo [INFO] 使用代理 127.0.0.1:%PROXY_PORT% 开始构建...
    call gradlew.bat clean build --no-daemon -Dorg.gradle.jvmargs="-Xmx3G -Djavax.net.ssl.trustStoreType=WINDOWS-ROOT" -Dnet.minecraftforge.gradle.check.certs=false -Dhttp.proxyHost=127.0.0.1 -Dhttp.proxyPort=%PROXY_PORT% -Dhttps.proxyHost=127.0.0.1 -Dhttps.proxyPort=%PROXY_PORT%
)

if %ERRORLEVEL% equ 0 (
    echo.
    echo [SUCCESS] 构建成功！请前往 build\libs 目录获取 mod jar 文件。
) else (
    echo.
    echo [FAILED] 构建失败，请检查上方错误信息。
)
pause
