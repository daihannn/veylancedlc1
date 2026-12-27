$ErrorActionPreference = 'Stop'
$projectRoot = $PSScriptRoot
$javaExe = 'C:\Program Files\Eclipse Adoptium\jdk-25.0.5.10002-hotspot\bin\java.exe'
$modJar = Join-Path $projectRoot 'build\libs\veylance-1.0-SNAPSHOT.jar'
$launchLines = Get-Content (Join-Path $projectRoot 'build\loom-cache\argFiles\runClient')
$classpath = @($modJar) + @($launchLines[1].Split(';') | Where-Object {
    $_ -notlike "$projectRoot\build\classes\*" -and
    $_ -notlike "$projectRoot\build\resources\*" -and
    $_ -notlike "$projectRoot\libs\*"
})
foreach ($file in $classpath) { if (-not (Test-Path -LiteralPath $file)) { throw "Missing runtime file: $file" } }
$gameDir = Join-Path $projectRoot 'run'
$argFile = Join-Path $projectRoot 'build\packaged-client.args'
$arguments = @(
    '-Xmx1024m', '-XX:HeapBaseMinAddress=40g', '-XX:ActiveProcessorCount=2', '-XX:ReservedCodeCacheSize=128m', '-XX:StackShadowPages=32', '--enable-native-access=ALL-UNNAMED', '--sun-misc-unsafe-memory-access=allow',
    '-Dfabric.development=false', '-Dfabric.defaultModDistributionNamespace=official',
    '-Dfabric.defaultMixinRemapType=static', '-Dveylance.disableParticles=true',
    '-classpath', ($classpath -join ';'), 'net.fabricmc.loader.impl.launch.knot.KnotClient',
    '--gameDir', $gameDir, '--assetsDir', 'C:\Users\daiha\.gradle\caches\fabric-loom\assets',
    '--assetIndex', '26.3-34', '--graphicsBackend', 'opengl'
)
$encoded = $arguments | ForEach-Object { '"' + $_.Replace('\', '/').Replace('"', '\"') + '"' }
[IO.File]::WriteAllLines($argFile, $encoded, [Text.UTF8Encoding]::new($false))
$process = Start-Process -FilePath $javaExe -ArgumentList ('@"' + $argFile + '"') -WorkingDirectory $gameDir -WindowStyle Hidden -RedirectStandardOutput (Join-Path $projectRoot 'packaged-client.log') -RedirectStandardError (Join-Path $projectRoot 'packaged-client-error.log') -PassThru
Write-Output "Minecraft packaged JAR PID=$($process.Id)"
