# Starts a dedicated server twice per version, in an isolated run directory: the first run creates a world with a
# fixed seed and runs the fixtures, the second reloads that world and checks what was saved.
param(
    [string[]]$Node = @('1.20.1-forge', '1.21.1-neoforge', '26.1.2-neoforge', '26.4.1-neoforge'),
    # Names of single checks, separated by commas; the server is then not restarted.
    [string]$Only = ''
)

$ErrorActionPreference = 'Stop'
. (Join-Path $PSScriptRoot 'lib\game_runner.ps1')
$matrixSeed = 1251393890

foreach ($version in $Node) {
    $session = New-GameSession "server-matrix-$version"
    Set-Content -Path (Join-Path $session.Directory 'eula.txt') -Value 'eula=true' -Encoding ascii
    @(
        "level-seed=$matrixSeed"
        'server-port=0'
        'online-mode=false'
        'enable-query=false'
        'enable-rcon=false'
        # All checks run in one tick, which the watchdog would take for a hang.
        'max-tick-time=-1'
    ) | Set-Content -Path (Join-Path $session.Directory 'server.properties') -Encoding ascii

    if ($Only) {
        $env:JAVA_TOOL_OPTIONS = "-Dabyssalcraft.rrServerMatrix.only=$Only"
        $log = Invoke-Game $session ":${version}:runServer" 'abyssalcraft.rrServerMatrix' 'only'
        $env:JAVA_TOOL_OPTIONS = ''
        if (-not (Select-String -Quiet -Path $log -SimpleMatch 'RR_FIXTURES_OK')) { throw "A check failed: $version ($log)" }
        Remove-GameSession $session
        continue
    }

    $created = Invoke-Game $session ":${version}:runServer" 'abyssalcraft.rrServerMatrix' 'phase1'
    if ((Select-String -Path $created -SimpleMatch "seed=$matrixSeed").Count -ne 2) {
        throw "The server matrix did not use the fixed world seed: $version ($created)"
    }
    if (-not (Select-String -Quiet -Path $created -SimpleMatch 'RR_SERVER_MATRIX_PENDING phase=new_world restart=automatic')) {
        throw "The first server run did not request a restart: $version ($created)"
    }
    if (Select-String -Quiet -Path $created -SimpleMatch 'RR_SERVER_MATRIX_OK') {
        throw "The server matrix completed without reloading the saved world: $version ($created)"
    }

    $reloaded = Invoke-Game $session ":${version}:runServer" 'abyssalcraft.rrServerMatrix' 'phase2'
    if (-not (Select-String -Quiet -Path $reloaded -SimpleMatch 'RR_SERVER_MATRIX_OK')) {
        throw "The second server run did not complete the matrix: $version ($reloaded)"
    }
    $slow = @($created, $reloaded | ForEach-Object { Select-String -Path $_ -Pattern 'RR_WORLD_PERF_\w+_SLOW p50=\w+ p95=\w+' } |
        ForEach-Object { $_.Matches[0].Value })
    if ($slow) {
        throw "Everything else passed, but world generation is slower than its limit: $version ($($slow -join '; '))"
    }
    Remove-GameSession $session
}

if ($Only) { Write-Output "RR_FIXTURES_RUNNER_OK $Only"; return }
Write-Output "RR_SERVER_MATRIX_RUNNER_OK nodes=$($Node.Count) phases=$($Node.Count * 2)"
