param(
    [int]$Squares = 15000,
    [int]$Warmup = 5,
    [int]$Measure = 20,
    [switch]$Vsync,
    [ValidateSet("instanced", "multi_draw", "both")]
    [string]$Scenario = "both"
)

$ErrorActionPreference = "Stop"

function Invoke-Maven {
    param(
        [string[]]$Arguments,
        [string]$Stage
    )

    & mvn @Arguments
    if ($LASTEXITCODE -ne 0) {
        throw "Maven selhal ve fazi: $Stage (exit code $LASTEXITCODE)"
    }
}

$scenarios = if ($Scenario -eq "both") { @("instanced", "multi_draw") } else { @($Scenario) }

foreach ($s in $scenarios) {
    Write-Host "Spoustim OpenGL benchmark (scenario=$s)..." -ForegroundColor Green
    Push-Location "OpenGL"
    $mvnArgs = @("-q", "clean", "compile", "exec:java", "-Dexec.args=--squares=$Squares --warmup=$Warmup --measure=$Measure --scenario=$s")
    if ($Vsync) {
        $mvnArgs[4] += " --vsync"
    }
    Invoke-Maven -Arguments $mvnArgs -Stage "OpenGL/$s"
    Pop-Location

    Write-Host "Spoustim Vulkan benchmark (scenario=$s)..." -ForegroundColor Cyan
    Push-Location "Vulkan"
    $vulkanArgs = @("-q", "clean", "compile", "exec:java", "-Dexec.args=--squares=$Squares --warmup=$Warmup --measure=$Measure --scenario=$s")
    if ($Vsync) {
        $vulkanArgs[4] += " --vsync"
    }
    Invoke-Maven -Arguments $vulkanArgs -Stage "Vulkan/$s"
    Pop-Location
}

Write-Host "Hotovo. CSV vysledky jsou ve slozkach OpenGL/results a Vulkan/results" -ForegroundColor Yellow
