# Measures world generation, block entities and creatures on a dedicated server, and prints a line for each. Compare
# only runs on the same computer, and only while nothing else keeps it busy.
param(
    [string[]]$Node = @('1.20.1-forge', '1.21.1-neoforge', '26.1.2-neoforge', '26.4.1-neoforge'),
    [string]$Only = 'perf_overworld,perf_abyssal_wasteland,perf_dreadlands,perf_omothol,perf_dark_realm,perf_blocks,perf_creatures',
    # Where to keep the results, one file for each version.
    [string]$Results = '',
    # Also records where the time goes, for "jfr print" or JDK Mission Control. This makes everything a little slower.
    [switch]$Record
)

$ErrorActionPreference = 'Stop'
. (Join-Path $PSScriptRoot 'lib\game_runner.ps1')

if ($Record -and -not $Results) { throw 'A profile needs a folder for the results' }
if ($Results) { $Results = (New-Item -ItemType Directory -Force -Path $Results).FullName }

foreach ($version in $Node) {
    $session = New-GameSession "benchmark-$version"
    Set-Content -Path (Join-Path $session.Directory 'eula.txt') -Value 'eula=true' -Encoding ascii
    'level-seed=1251393890', 'server-port=0', 'online-mode=false', 'max-tick-time=-1' |
        Set-Content -Path (Join-Path $session.Directory 'server.properties') -Encoding ascii
    $previousOptions = $env:JAVA_TOOL_OPTIONS
    try {
        $env:JAVA_TOOL_OPTIONS = "-Dabyssalcraft.rrServerMatrix.only=$Only"
        if ($Record) { $env:JAVA_TOOL_OPTIONS += " -XX:StartFlightRecording=settings=profile,filename=$Results/$version-%p.jfr" }
        $log = Invoke-Game $session ":${version}:runServer" 'abyssalcraft.rrServerMatrix' 'benchmark'
    } finally {
        $env:JAVA_TOOL_OPTIONS = $previousOptions
    }
    if (-not (Select-String -Quiet -Path $log -SimpleMatch 'RR_FIXTURES_OK')) { throw "A benchmark failed: $version ($log)" }
    $lines = Select-String -Path $log -Pattern 'RR_PERF_\w+ .*' | ForEach-Object { $_.Matches[0].Value }
    if ($Results) { $lines | Set-Content -Path (Join-Path $Results "$version.txt") -Encoding ascii }
    Write-Output "== $version"
    $lines
    Remove-GameSession $session
}
