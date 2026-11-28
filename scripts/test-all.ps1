$ErrorActionPreference = "Continue"
$services = @(
    "api-gateway",
    "auth-service",
    "eureka-server",
    "student-service",
    "attendance-service",
    "result-service"
)
$failed = [System.Collections.Generic.List[string]]::new()

foreach ($service in $services) {
    Write-Host "`n=== Testing $service ==="
    Push-Location (Join-Path $PSScriptRoot "..\$service")
    try {
        & .\mvnw.cmd --batch-mode test
        if ($LASTEXITCODE -ne 0) {
            $failed.Add($service)
        }
    } finally {
        Pop-Location
    }
}

if ($failed.Count -gt 0) {
    Write-Error "Tests failed for: $($failed -join ', ')"
    exit 1
}

Write-Host "All six service test suites passed."
