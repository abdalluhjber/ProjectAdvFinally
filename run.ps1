param(
    [switch]$Acceptance,
    [switch]$BuildOnly,
    [string]$Date
)

$ErrorActionPreference = 'Stop'
$hotelHubRoot = $PSScriptRoot
$hotelHubSource = Join-Path $hotelHubRoot 'src/main/java'
$hotelHubClasses = Join-Path $hotelHubRoot '.build/classes'
$hotelHubSources = @(Get-ChildItem -LiteralPath $hotelHubSource -Recurse -File -Filter '*.java' |
    Sort-Object FullName | ForEach-Object FullName)

New-Item -ItemType Directory -Path $hotelHubClasses -Force | Out-Null
& javac --release 17 -encoding UTF-8 -d $hotelHubClasses @hotelHubSources
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
if ($BuildOnly) { return }

$hotelHubJavaArgs = @()
if ($Date) { $hotelHubJavaArgs += "-Dhotelhub.date=$Date" }
$hotelHubJavaArgs += @('-cp', $hotelHubClasses, 'hotelhub.ui.Main')
if ($Acceptance) { $hotelHubJavaArgs += '--acceptance' }

Push-Location -LiteralPath $hotelHubRoot
try {
    & java @hotelHubJavaArgs
    $hotelHubExit = $LASTEXITCODE
} finally {
    Pop-Location
}
exit $hotelHubExit
