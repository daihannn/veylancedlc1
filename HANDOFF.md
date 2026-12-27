
Последняя сборка: gradlew.bat build --no-daemon --console=plain — BUILD SUCCESSFUL. JAR SHA-256: B976AB2A535EEECAD6B3BC631C6B7F53D718F533D5511D57106ED9CFA3885E23. Добавлены .vey-профили, непрозрачные стрелки и счётчики ServerHelper HUD. IRC автоподключение уже вызывается ClientOnlineServices.initialize через API; отдельный подтверждённый IRC endpoint на VDS не задан, поэтому не выдуман.


Ноутбучный crash-log: причина была NoClassDefFoundError: org/luaj/vm2/LuaValue; JAR объявлял nested jars в fabric.mod.json, но не вкладывал их. build.gradle теперь добавляет libs/*.jar в META-INF/jars. Проверено: luaj-jse, rhino, ViaFabricPlus и imageio jars присутствуют в итоговом JAR. Сборка успешна.

2026-12-27 continuation:
WatchCosmetics Canvas now includes V,E,Y,L glyphs as well as unknown-character bounds handling. Actual compiled Canvas width checked for all 65536 UTF-16 chars; all dial labels supported. java scratch check exit 0.
Build: .\gradlew.bat build --no-daemon --console=plain, exit 0, BUILD SUCCESSFUL in 35s.
VdsDynamicCheck compiled from current VdsTunnel.java and executed against existing private config. Exit 0; ports 33879,35587,39289; exact public echo and closure passed; unpinned host rejected.
Artifacts: D:/Codex/Projects/2026-12-27/new-chat/outputs/Veylance-26.3.jar and sources, VDS-SETUP.txt. SSH credentials not bundled. No restart or two-device in-game verification this turn. IRC/cloud remain separate unresolved tasks. Latest user asks to connect the distributed JAR to existing VDS.

Packaged runtime validation: launch-packaged.ps1 added. Uses run/mods/veylance-1.0-SNAPSHOT.jar, production Fabric discovery and cached runtime jars; excludes source outputs and project libs from classpath. Fabric API copied to run/mods. Existing VDS config/key/known_hosts confirmed present. VdsDynamicCheck against installed JAR exit 0: ports 34515,42553,37913 exact echo and endpoint cleanup; unknown host rejected. Packaged Minecraft PID 14924 window Minecraft* 26.3 responds after atlas creation. First packaged attempt ended during resource load without crash report; second uses existing JVM parameters and remains running. Full two-PC game control not verified. No SSH key copied into mod JAR. No log rewriting or cleanup executed.

TLauncher VDS failure diagnosed: user identified gameDir C:/Users/daiha/AppData/Roaming/.tlauncher/legacy/Minecraft/game. This gameDir had NO config/veylance/doublejoin-vds.properties, vds/relay_ed25519 or known_hosts, nor cached equivalents. Project run settings did not apply to that install. Installed those three missing files without overwriting existing files. User mods/Veylance-26.3.jar SHA equals current artifact 97F4394A3DBC2CC866E017BEFAAA0A6A97AB293DC9F15A5354EF8A9A73CF979A. Compiled/executed VdsDynamicCheck against actual TLauncher mod JAR and its new config; exit 0, ports 35823,34505,45335, exact echo, closed old endpoints, rejected unpinned host. No game restart needed: startVds reads config on every press. No in-game button/two-PC verification. No source changes this turn.

Complete VDS personal distribution:
- Fixed ClientPaths migration to leave folders containing doublejoin-vds.properties or vds/ in config. Existing .cache/data/veylance config also accepted by DoubleJoiner.
- startVds validates missing config/key/known_hosts/OpenSSH before bridge start; all status messages logged; diagnostics visible/copyable in Safe Mode.
- Reserved right column for Safe Mode status and registered its controls after module controls.
- Added tools/Install-Veylance.ps1: hash validation, running-game guard, backups, rollback, idempotent copies.
- Normal build jar task failed manifest update while previous runtime held old JAR. Added optional distributionName Gradle property and successfully built with: .\gradlew.bat build '-PdistributionName=Veylance-26.3-VDS.jar' --no-daemon --console=plain. Exit 0, BUILD SUCCESSFUL in 43s.
- New JAR SHA256 CD088C708FF9E7B3097CBC6CA3B99A4E71ED54357008A4EC6CA0D3F03901ADED.
- VdsBridgeCheck against new JAR and current runtime: exit 0, VDS 51.68.179.68:41347, protocol 777 status+ping/pong, wrong nickname rejected, invited nickname accepted, bridge stayed alive, cleanup passed. Not full two-PC play.
- Personal package outputs/Veylance-VDS-Personal.zip contains mod, existing Fabric API, VDS config, private relay key, known_hosts, installer and README. Treat as user's private distribution. Installer run against scratch gameDir created all files; repeat and checksum verification exit 0. One wrapper falsely checked inherited LASTEXITCODE after successful .ps1 invocation; corrected to $? and hash checks.
- Current TLauncher config installed in prior step; running game JAR was NOT replaced with new build. Close that game and run packaged Install-Veylance.ps1 to apply. Project test Minecraft may still be PID 14924. Other unrelated 1.21.4 processes untouched. No logs deleted or rewritten.

Friend01 independent package completed:
- User requested independent VDS key/config for friend's own two devices and installer usable by friend on main PC.
- Authenticated existing VDS root through pinned SSH host, created veylance-friend01 (nologin) and a fresh ed25519 key. Owner key not reused. Server key file restrict,port-forwarding,permitlisten="0.0.0.0:*"; mode 600; .ssh mode 700. New /etc/ssh/sshd_config.d/61-veylance-friend01.conf restricts user to remote TCP forwards, no TTY/password/agent/X11/tunnel, MaxSessions 0, GatewayPorts clientspecified, dynamic PermitListen. sshd -t exit success, systemctl reload ssh success, sshd -T confirmed settings.
- Separate config host 51.68.179.68 user veylance-friend01 remotePort=0, relative key/known_hosts paths. Package uses current JAR CD088C708FF9E7B3097CBC6CA3B99A4E71ED54357008A4EC6CA0D3F03901ADED (prior build exit 0). No new Java source changes this turn.
- VdsDynamicCheck against friend's key: exit 0, ports 42677,40173,38619, exact byte echo, old port closure, unpinned host rejected. Initial test failed because known_hosts copy used wrong cwd; corrected absolute source and reran successfully.
- VdsBridgeCheck using friend config: exit 0, public port 44957, Minecraft protocol 777 status+ping/pong, wrong nick rejected, invitation nick accepted, cleanup passed. Actual two-physical-PC play not performed.
- IndependentRelays scratch Java test: exit 0, simultaneous owner :40323 and friend :39057 usable; stopping friend preserved owner connectivity.
- Windows PowerShell powershell.exe installer called twice against scratch target exit 0 both times. Friend Install.cmd handles per-invocation execution policy; no admin required. Installer resolves friend's own APPDATA by default; custom GameDirectory supported.
- All payload manifest hashes checked, friend private key hash differs from owner's, owner key/root password absent from package. Bundle outputs/Veylance-Friend01 and archive outputs/Veylance-Friend01.zip. Contains friend's private relay key; only intended for friend main PC. README distinguishes main modded PC vs second clean Minecraft 26.3. Minecraft/Java/Fabric Loader not bundled; Fabric API bundled. Existing active games untouched.
