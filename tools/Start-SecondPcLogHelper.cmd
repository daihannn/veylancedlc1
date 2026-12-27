@echo off
setlocal
set "ROOT=%~dp0"
java -jar "%ROOT%SecondPcLogHelper.jar" --token "%~1" --key "%ROOT%relay_ed25519" --knownHosts "%ROOT%known_hosts" --logs "%USERPROFILE%\AppData\Roaming\.tlauncher\legacy\Minecraft\game\logs"
pause
