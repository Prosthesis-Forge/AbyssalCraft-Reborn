# Takes pictures of what the mod adds and leaves them in run/gallery-<show>-<node>/screenshots.
param(
    [ValidateSet('creatures', 'effects', 'fights', 'items', 'landscapes', 'moves', 'screens', 'structures')]
    [string[]]$Show = @('creatures', 'effects', 'fights', 'items', 'landscapes', 'moves', 'screens', 'structures'),
    [string[]]$Node = @('1.20.1-forge'),
    # Parts of the names of the pictures to take, separated by commas; empty for all.
    [string]$Only = '',
    [string]$Language = 'en_us'
)

$ErrorActionPreference = 'Stop'
. (Join-Path $PSScriptRoot 'lib\game_runner.ps1')

if ($Only) { $env:JAVA_TOOL_OPTIONS = "$env:JAVA_TOOL_OPTIONS -Dabyssalcraft.gallery.only=$Only".Trim() }
foreach ($version in $Node) {
    foreach ($name in $Show) {
        $session = New-GameSession "gallery-$name-$version"
        $scale = if ($name -eq 'screens') { 3 } else { 1 }
        Set-Content (Join-Path $session.Directory 'options.txt') @('onboardAccessibility:false', "guiScale:$scale", "lang:$Language",
            'pauseOnLostFocus:false', 'tutorialStep:none') -Encoding ascii
        Invoke-Game $session ":${version}:runClient" "abyssalcraft.gallery.$name" 'client' | Out-Null
        Write-Output (Join-Path $session.Directory 'screenshots')
    }
}
