# Takes pictures of what the mod adds and leaves them in run/gallery-<show>-<node>/screenshots.
param(
    [ValidateSet('creatures', 'items', 'screens', 'structures')]
    [string[]]$Show = @('creatures', 'items', 'screens', 'structures'),
    [string[]]$Node = @('1.20.1-forge')
)

$ErrorActionPreference = 'Stop'
. (Join-Path $PSScriptRoot 'lib\game_runner.ps1')

foreach ($version in $Node) {
    foreach ($name in $Show) {
        $session = New-GameSession "gallery-$name-$version"
        $scale = if ($name -eq 'screens') { 3 } else { 1 }
        Set-Content (Join-Path $session.Directory 'options.txt') @('onboardAccessibility:false', "guiScale:$scale",
            'pauseOnLostFocus:false', 'tutorialStep:none') -Encoding ascii
        Invoke-Game $session ":${version}:runClient" "abyssalcraft.gallery.$name" 'client' | Out-Null
        Write-Output (Join-Path $session.Directory 'screenshots')
    }
}
