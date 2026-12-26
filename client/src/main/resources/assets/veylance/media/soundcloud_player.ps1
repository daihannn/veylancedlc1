$ErrorActionPreference = 'SilentlyContinue'
[Console]::OutputEncoding = [System.Text.Encoding]::UTF8
Add-Type -AssemblyName System.Runtime.WindowsRuntime
$null = [Windows.Media.Playback.MediaPlayer, Windows.Media.Playback, ContentType = WindowsRuntime]
$null = [Windows.Media.Core.MediaSource, Windows.Media.Core, ContentType = WindowsRuntime]
$player = New-Object Windows.Media.Playback.MediaPlayer
$player.CommandManager.IsEnabled = $false
$player.AutoPlay = $true
$reader = New-Object System.IO.StreamReader([Console]::OpenStandardInput(), [System.Text.Encoding]::UTF8)
$pending = $reader.ReadLineAsync()
$loaded = $false
$endedSent = $false
$lastReport = [DateTime]::MinValue
$playingState = [Windows.Media.Playback.MediaPlaybackState]::Playing
[double]$target = 0.5
[double]$current = 0.0
$afterFade = ''
[double]$fadeSpeed = 2.85
$player.Volume = $current
$lastTick = [DateTime]::UtcNow

function Start-FadeIn {
    $script:current = [double]0.0
    $player.Volume = $script:current
    $script:afterFade = ''
}

while ($true) {
    $commands = New-Object System.Collections.Generic.List[string]
    while ($pending.IsCompleted) {
        $line = $pending.Result
        if ($null -eq $line) { exit 0 }
        $commands.Add($line.Trim())
        $pending = $reader.ReadLineAsync()
    }
    $lastVolume = -1
    for ($i = 0; $i -lt $commands.Count; $i++) { if ($commands[$i] -match '^volume ') { $lastVolume = $i } }
    for ($i = 0; $i -lt $commands.Count; $i++) {
        $command = $commands[$i]
        if ($command -match '^play (.+)$') {
            Start-FadeIn
            $player.Source = [Windows.Media.Core.MediaSource]::CreateFromUri([Uri]$matches[1])
            $player.Play()
            $loaded = $true
            $endedSent = $false
            $lastReport = [DateTime]::MinValue
        } elseif ($command -match '^seek (\d+)$') {
            $player.PlaybackSession.Position = [TimeSpan]::FromMilliseconds([double]$matches[1])
            if ($afterFade -eq '') { $current = [Math]::Min($current, [double]0.15); $player.Volume = $current }
        } elseif ($command -match '^volume ([0-9.]+)$') {
            if ($i -eq $lastVolume) {
                $target = [Math]::Max([double]0.0, [Math]::Min([double]1.0, [double]::Parse($matches[1], [Globalization.CultureInfo]::InvariantCulture)))
            }
        } else {
            $audible = $player.PlaybackSession.PlaybackState -eq $playingState -and $afterFade -eq ''
            switch ($command) {
                'toggle' {
                    if ($audible) { $afterFade = 'pause' }
                    elseif ($afterFade -ne '') { $afterFade = '' }
                    else { Start-FadeIn; $player.Play() }
                }
                'pause' { if ($audible) { $afterFade = 'pause' } }
                'resume' {
                    if ($afterFade -ne '') { $afterFade = '' }
                    elseif ($player.PlaybackSession.PlaybackState -ne $playingState) { Start-FadeIn; $player.Play() }
                }
                'stop' {
                    if ($player.PlaybackSession.PlaybackState -eq $playingState) { $afterFade = 'stop' }
                    else { $player.Pause(); $player.Source = $null; $loaded = $false; $afterFade = '' }
                }
            }
        }
    }

    $now = [DateTime]::UtcNow
    [double]$dt = [Math]::Min([double]0.1, ($now - $lastTick).TotalSeconds)
    $lastTick = $now
    [double]$goal = if ($afterFade -ne '') { [double]0.0 } else { $target }
    if ($current -ne $goal -and $player.PlaybackSession.PlaybackState -eq $playingState) {
        [double]$step = $fadeSpeed * $dt
        if ([Math]::Abs($goal - $current) -le $step) { $current = $goal }
        elseif ($goal -gt $current) { $current = $current + $step }
        else { $current = $current - $step }
        $player.Volume = $current
    }
    if ($afterFade -ne '' -and $current -le [double]0.0) {
        $player.Pause()
        if ($afterFade -eq 'stop') { $player.Source = $null; $loaded = $false }
        $afterFade = ''
    }

    if ($loaded -and ($commands.Count -gt 0 -or ($now - $lastReport).TotalMilliseconds -ge 250)) {
        $lastReport = $now
        $session = $player.PlaybackSession
        $state = $session.PlaybackState
        $position = [long]$session.Position.TotalMilliseconds
        $duration = [long]$session.NaturalDuration.TotalMilliseconds
        $ended = $duration -gt 0 -and $position -ge $duration - 300 -and $state -ne $playingState
        $data = [ordered]@{
            playing = $state -eq $playingState -and $afterFade -eq ''
            buffering = $state -eq [Windows.Media.Playback.MediaPlaybackState]::Buffering -or $state -eq [Windows.Media.Playback.MediaPlaybackState]::Opening
            position = $position
            duration = $duration
            ended = $ended -and -not $endedSent
            volume = [Math]::Round($current, 3)
        }
        if ($ended) { $endedSent = $true }
        Write-Output ($data | ConvertTo-Json -Compress)
    }
    Start-Sleep -Milliseconds 30
}
