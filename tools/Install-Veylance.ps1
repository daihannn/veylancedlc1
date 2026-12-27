param(
    [string]$GameDirectory = (Join-Path $env:APPDATA '.tlauncher\legacy\Minecraft\game')
)
$ErrorActionPreference = 'Stop'
$game = [IO.Path]::GetFullPath($GameDirectory)
if (-not (Test-Path -LiteralPath $game -PathType Container)) { throw "Game directory does not exist: $game" }
$payload = Join-Path $PSScriptRoot 'payload'
$manifest = Get-Content -LiteralPath (Join-Path $payload 'manifest.json') -Raw | ConvertFrom-Json
$entries = @($manifest.files)
foreach ($entry in $entries) {
    $source = Join-Path $payload $entry.path
    if ((Get-FileHash -LiteralPath $source -Algorithm SHA256).Hash -ne $entry.sha256) { throw "Package checksum mismatch: $($entry.path)" }
}
$running = Get-CimInstance Win32_Process | Where-Object {
    $_.Name -in @('java.exe', 'javaw.exe') -and $_.CommandLine -and
    $_.CommandLine.IndexOf($game, [StringComparison]::OrdinalIgnoreCase) -ge 0
}
if ($running) { throw 'Close Minecraft using this game directory before installation. No files changed.' }
$backup = Join-Path $game ('veylance-install-backups\' + [Guid]::NewGuid().ToString('N'))
$changes = [Collections.Generic.List[object]]::new()
try {
    foreach ($entry in $entries) {
        $destination = [IO.Path]::GetFullPath((Join-Path $game $entry.path))
        if (-not $destination.StartsWith($game.TrimEnd('\') + '\', [StringComparison]::OrdinalIgnoreCase)) { throw 'Invalid package path' }
        if ((Test-Path -LiteralPath $destination) -and
            (Get-FileHash -LiteralPath $destination -Algorithm SHA256).Hash -eq $entry.sha256) { continue }
        $saved = $null
        if (Test-Path -LiteralPath $destination) {
            $saved = Join-Path $backup $entry.path
            New-Item -ItemType Directory -Force ([IO.Path]::GetDirectoryName($saved)) | Out-Null
            Copy-Item -LiteralPath $destination -Destination $saved
        }
        $changes.Add([pscustomobject]@{ Destination = $destination; Backup = $saved })
        New-Item -ItemType Directory -Force ([IO.Path]::GetDirectoryName($destination)) | Out-Null
        Copy-Item -LiteralPath (Join-Path $payload $entry.path) -Destination $destination -Force
        if ((Get-FileHash -LiteralPath $destination -Algorithm SHA256).Hash -ne $entry.sha256) { throw "Installed file checksum mismatch: $destination" }
    }
} catch {
    for ($i = $changes.Count - 1; $i -ge 0; $i--) {
        $change = $changes[$i]
        if ($change.Backup) { Copy-Item -LiteralPath $change.Backup -Destination $change.Destination -Force }
        elseif (Test-Path -LiteralPath $change.Destination) { Remove-Item -LiteralPath $change.Destination }
    }
    throw
}
Write-Output "Installed Veylance and VDS settings into: $game"
Write-Output 'Start Fabric 26.3, enter your world, open Safe Mode and press Open via VDS.'
