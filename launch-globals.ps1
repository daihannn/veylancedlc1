$ErrorActionPreference = 'Stop'
$game = Join-Path $PSScriptRoot 'run'
$jar = Join-Path $PSScriptRoot 'build\libs\Veylance-Globals-HUD-26.3.jar'
$java = 'C:\Program Files\Eclipse Adoptium\jdk-25.0.5.10002-hotspot\bin\java.exe'
$runtime = Join-Path $PSScriptRoot ('build\globals-run\' + [Guid]::NewGuid().ToString('N'))
$mods = Join-Path $runtime 'mods'
$classpath = (Get-Content (Join-Path $PSScriptRoot 'build\loom-cache\argFiles\runClient'))[1].Split(';') | Where-Object {
    $_ -notlike "$PSScriptRoot\build\classes\*" -and $_ -notlike "$PSScriptRoot\build\resources\*" -and $_ -notlike "$PSScriptRoot\libs\*"
}
foreach ($file in @($jar,$java) + $classpath) {
    if (!(Test-Path -LiteralPath $file)) { throw "Missing $file" }
}
New-Item -ItemType Directory -Path $mods | Out-Null
Copy-Item -LiteralPath $jar -Destination $mods
Copy-Item -LiteralPath (Join-Path $game 'mods\fabric-api-0.170.0+26.3.jar') -Destination $mods
$options = @(
    '-Xmx1024m', '-XX:HeapBaseMinAddress=40g', '-XX:ActiveProcessorCount=2', '-XX:ReservedCodeCacheSize=128m', '-XX:StackShadowPages=32',
    '--enable-native-access=ALL-UNNAMED', '--sun-misc-unsafe-memory-access=allow',
    "-Dfabric.modsFolder=$mods", '-Dveylance.ircNick=daihanec', '-Dfabric.development=false', '-Dfabric.defaultModDistributionNamespace=official',
    '-Dfabric.defaultMixinRemapType=static', '-Dveylance.disableParticles=true',
    '-classpath', ($classpath -join ';'), 'net.fabricmc.loader.impl.launch.knot.KnotClient',
    '--gameDir', $game, '--assetsDir', "$env:USERPROFILE\.gradle\caches\fabric-loom\assets",
    '--assetIndex', '26.3-34', '--graphicsBackend', 'opengl'
)
$argFile = Join-Path $runtime 'client.args'
$encoded = $options | ForEach-Object { '"' + $_.Replace('\', '/') + '"' }
[IO.File]::WriteAllLines($argFile, $encoded, [Text.UTF8Encoding]::new($false))
$process = Start-Process -FilePath $java -ArgumentList ('@"' + $argFile + '"') -WorkingDirectory $game -WindowStyle Hidden -RedirectStandardOutput "$runtime\client.log" -RedirectStandardError "$runtime\client.err" -PassThru
$process.Id
$runtime
