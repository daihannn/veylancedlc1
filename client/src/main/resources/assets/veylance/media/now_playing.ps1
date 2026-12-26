$ErrorActionPreference = 'SilentlyContinue'
[Console]::OutputEncoding = [System.Text.Encoding]::UTF8
Add-Type -AssemblyName System.Runtime.WindowsRuntime
$asTaskGeneric = ([System.WindowsRuntimeSystemExtensions].GetMethods() | Where-Object {
    $_.Name -eq 'AsTask' -and $_.GetParameters().Count -eq 1 -and $_.GetParameters()[0].ParameterType.Name -eq 'IAsyncOperation`1' })[0]
function Await($operation, [Type]$type) {
    $task = $asTaskGeneric.MakeGenericMethod($type).Invoke($null, @($operation))
    if (-not $task.Wait(3000)) { return $null }
    return $task.Result
}
$null = [Windows.Media.Control.GlobalSystemMediaTransportControlsSessionManager, Windows.Media.Control, ContentType = WindowsRuntime]
$null = [Windows.Storage.Streams.IRandomAccessStreamWithContentType, Windows.Storage.Streams, ContentType = WindowsRuntime]
$null = [Windows.Storage.Streams.IInputStream, Windows.Storage.Streams, ContentType = WindowsRuntime]
$null = [Windows.Media.MediaPlaybackAutoRepeatMode, Windows.Media, ContentType = WindowsRuntime]
$asStream = [System.IO.WindowsRuntimeStreamExtensions].GetMethod('AsStreamForRead', [Type[]]@([Windows.Storage.Streams.IInputStream]))
$manager = Await ([Windows.Media.Control.GlobalSystemMediaTransportControlsSessionManager]::RequestAsync()) ([Windows.Media.Control.GlobalSystemMediaTransportControlsSessionManager])
if ($null -eq $manager) { Write-Output '{"error":"no manager"}'; exit 1 }
$lastKey = ''
$coverTries = 0
$reader = New-Object System.IO.StreamReader([Console]::OpenStandardInput(), [System.Text.Encoding]::UTF8)
$pending = $reader.ReadLineAsync()
while ($true) {
    $session = $manager.GetCurrentSession()
    if ($pending.IsCompleted) {
        $command = $pending.Result
        if ($null -eq $command) { exit 0 }
        if ($null -ne $session) {
            if ($command.Trim() -match '^seek (\d+)$') {
                $null = Await ($session.TryChangePlaybackPositionAsync([long]$matches[1] * 10000)) ([bool])
            }
            switch ($command.Trim()) {
                'toggle' { $null = Await ($session.TryTogglePlayPauseAsync()) ([bool]) }
                'next' { $null = Await ($session.TrySkipNextAsync()) ([bool]) }
                'previous' { $null = Await ($session.TrySkipPreviousAsync()) ([bool]) }
                'shuffle' {
                    $info = $session.GetPlaybackInfo()
                    $null = Await ($session.TryChangeShuffleActiveAsync(-not [bool]$info.IsShuffleActive)) ([bool])
                }
                'repeat' {
                    $info = $session.GetPlaybackInfo()
                    $mode = [int]$info.AutoRepeatMode
                    $next = [Windows.Media.MediaPlaybackAutoRepeatMode](($mode + 1) % 3)
                    $null = Await ($session.TryChangeAutoRepeatModeAsync($next)) ([bool])
                }
            }
        }
        $pending = $reader.ReadLineAsync()
    }
    if ($null -eq $session) {
        if ($lastKey -ne 'none') { Write-Output '{"active":false}'; $lastKey = 'none' }
        Start-Sleep -Milliseconds 400
        continue
    }
    $props = Await ($session.TryGetMediaPropertiesAsync()) ([Windows.Media.Control.GlobalSystemMediaTransportControlsSessionMediaProperties])
    $timeline = $session.GetTimelineProperties()
    $playback = $session.GetPlaybackInfo()
    $playing = $playback.PlaybackStatus -eq [Windows.Media.Control.GlobalSystemMediaTransportControlsSessionPlaybackStatus]::Playing
    $position = $timeline.Position.TotalMilliseconds
    if ($playing -and $timeline.LastUpdatedTime.Year -gt 2000) {
        $position += ([DateTimeOffset]::Now - $timeline.LastUpdatedTime).TotalMilliseconds
    }
    $key = "$($props.Title)|$($props.Artist)|$($session.SourceAppUserModelId)"
    $data = [ordered]@{
        active = $true
        title = [string]$props.Title
        artist = [string]$props.Artist
        album = [string]$props.AlbumTitle
        app = [string]$session.SourceAppUserModelId
        playing = $playing
        position = [long]$position
        duration = [long]$timeline.EndTime.TotalMilliseconds
        shuffle = [bool]$playback.IsShuffleActive
        repeat = [int]$playback.AutoRepeatMode
    }
    if ($key -ne $lastKey) {
        $lastKey = $key
        $cover = ''
        $coverTries++
        if ($null -ne $props.Thumbnail) {
            $stream = Await ($props.Thumbnail.OpenReadAsync()) ([Windows.Storage.Streams.IRandomAccessStreamWithContentType])
            if ($null -ne $stream) {
                $net = $asStream.Invoke($null, @($stream))
                $memory = New-Object System.IO.MemoryStream
                $net.CopyTo($memory)
                $cover = [Convert]::ToBase64String($memory.ToArray())
                $net.Dispose()
            }
        }
        $data.cover = $cover
        if ($cover -eq '' -and $coverTries -lt 8) { $lastKey = '' } else { $coverTries = 0 }
    }
    Write-Output ($data | ConvertTo-Json -Compress)
    Start-Sleep -Milliseconds 400
}
