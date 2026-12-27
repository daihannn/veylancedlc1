@echo off
set "JAVA_HOME=C:\Program Files\Eclipse Adoptium\jdk-25.0.5.10002-hotspot"
set "PATH=%JAVA_HOME%\bin;%PATH%"
cd /d "D:\Codex\Repositories\veylancedlc1"
call gradlew.bat runClient --no-daemon --console=plain > "D:\Codex\Repositories\veylancedlc1\client-launch.log" 2>&1
