# Starts the client of each version in an isolated run directory and closes it at the title screen.
param(
    [string[]]$Node = @('1.20.1-forge', '1.21.1-neoforge', '26.1.2-neoforge', '26.4.1-neoforge')
)

$ErrorActionPreference = 'Stop'
. (Join-Path $PSScriptRoot 'lib\game_runner.ps1')
$failurePatterns = @(
    'Crash report'
    'Encountered an unexpected exception'
    'BUILD FAILED'
    'Failed to complete lifecycle event'
    'ModLoadingException'
    'Missing textures in model abyssalcraft:'
    'Missing (sprite|block model|item model).*abyssalcraft:'
    'Unable to (load|bake|find).*abyssalcraft:'
    'Failed to (load|open|parse).*abyssalcraft:'
    'Rejecting block model.*abyssalcraft:'
    '\[[^]]+/ERROR\] \[co\.sh\.ab\.'
)

foreach ($version in $Node) {
    $session = New-GameSession "client-smoke-$version"
    # Without this a first start asks about accessibility and never shows the title screen.
    Set-Content (Join-Path $session.Directory 'options.txt') 'onboardAccessibility:false' -Encoding ascii
    $log = Invoke-Game $session ":${version}:runClient" 'abyssalcraft.rrClientSmoke' 'client'
    if ((Select-String -Path $log -SimpleMatch 'RR_CLIENT_TITLE_SMOKE_OK screen=title ticks=2').Count -ne 1) {
        throw "The client did not reach the title screen exactly once: $version ($log)"
    }
    $failure = Select-String -Path $log -Pattern $failurePatterns | Select-Object -First 1
    if ($failure) {
        throw "The client log contains a failure: $version ($log): $($failure.Line)"
    }
    Remove-GameSession $session
}

Write-Output "RR_CLIENT_SMOKE_RUNNER_OK nodes=$($Node.Count)"
