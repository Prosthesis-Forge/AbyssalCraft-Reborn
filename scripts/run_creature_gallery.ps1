# Draws every entity of the mod from several sides and leaves the pictures in run/gallery-<node>/screenshots.
param(
    [string[]]$Node = @('1.20.1-forge')
)

$ErrorActionPreference = 'Stop'
. (Join-Path $PSScriptRoot 'lib\game_runner.ps1')

foreach ($version in $Node) {
    $session = New-GameSession "gallery-$version"
    Set-Content (Join-Path $session.Directory 'options.txt') @('onboardAccessibility:false', 'guiScale:1',
        'pauseOnLostFocus:false', 'tutorialStep:none') -Encoding ascii
    Invoke-Game $session ":${version}:runClient" 'abyssalcraft.gallery' 'client' | Out-Null
    Write-Output (Join-Path $session.Directory 'screenshots')
}
