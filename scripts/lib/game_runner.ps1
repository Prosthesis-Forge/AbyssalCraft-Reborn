# Runs a game node in its own directory under run/, so tests never touch a developer's worlds or settings. The game
# hides its window at its first tick; what it shows before that must not take the keyboard or the mouse either.
$gameRoot = Split-Path -Parent (Split-Path -Parent $PSScriptRoot)

# An empty run directory for one test; what an earlier failed test left there is deleted.
function New-GameSession([string]$name) {
    $relative = "run/$name"
    $directory = Join-Path $gameRoot $relative
    Remove-Item $directory -Recurse -Force -ErrorAction SilentlyContinue
    New-Item -ItemType Directory -Force -Path (Join-Path $directory 'config') | Out-Null
    # Without the window that the loader shows while it starts.
    Set-Content (Join-Path $directory 'config\fml.toml') 'earlyWindowControl = false' -Encoding ascii
    return [pscustomobject]@{ Relative = $relative; Directory = $directory }
}

# Runs a Gradle game task with a JVM switch turned on and returns the path of its log.
function Invoke-Game($session, [string]$task, [string]$switch, [string]$name) {
    $log = Join-Path $session.Directory "$name.log"
    $previousOptions = $env:JAVA_TOOL_OPTIONS
    $previousPreference = $ErrorActionPreference
    try {
        $env:JAVA_TOOL_OPTIONS = (($previousOptions, "-D$switch=true") |
            Where-Object { -not [string]::IsNullOrWhiteSpace($_) }) -join ' '
        $env:SDL_WINDOW_ACTIVATE_WHEN_SHOWN = '0'
        $ErrorActionPreference = 'Continue'
        & (Join-Path $gameRoot 'gradlew.bat') $task '--console=plain' "-Pabyssalcraft.runDir=$($session.Relative)" 2>&1 |
            Out-File -FilePath $log -Encoding utf8
        $exitCode = $LASTEXITCODE
    } finally {
        $ErrorActionPreference = $previousPreference
        $env:JAVA_TOOL_OPTIONS = $previousOptions
    }
    if ($exitCode -ne 0) {
        throw "Gradle task failed: $task ($log)"
    }
    return $log
}

function Remove-GameSession($session) {
    Remove-Item $session.Directory -Recurse -Force
}
