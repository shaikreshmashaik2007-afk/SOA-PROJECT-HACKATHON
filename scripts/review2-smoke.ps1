param(
    [string]$ApiBaseUrl = "http://localhost:8080",
    [string]$Username = "admin",
    [string]$Password = "admin123",
    [string]$ReaderUsername = "user",
    [string]$ReaderPassword = "user123"
)

$ErrorActionPreference = "Stop"

function Assert-StatusCode([scriptblock]$Request, [int]$ExpectedStatus, [string]$Description) {
    $actualStatus = 0
    try {
        & $Request | Out-Null
        $actualStatus = 200
    } catch {
        if ($_.Exception.Response -and $_.Exception.Response.StatusCode) {
            $actualStatus = [int]$_.Exception.Response.StatusCode
        }
    }
    if ($actualStatus -ne $ExpectedStatus) {
        throw "$Description expected HTTP $ExpectedStatus but received HTTP $actualStatus"
    }
    Write-Host "PASS $Description (HTTP $actualStatus)"
}

Assert-StatusCode { Invoke-RestMethod -Method Get -Uri "$ApiBaseUrl/students" } 401 "Gateway blocks requests without a token"
Assert-StatusCode { Invoke-RestMethod -Method Get -Uri "$ApiBaseUrl/actuator/health" } 200 "Gateway health check is public"

$loginBody = @{ username = $Username; password = $Password } | ConvertTo-Json
$login = Invoke-RestMethod -Method Post -Uri "$ApiBaseUrl/auth/login" -ContentType "application/json" -Body $loginBody
if (-not $login.token) { throw "Login response did not include a token" }
Write-Host "PASS Login issues a JWT"

$headers = @{ Authorization = "Bearer $($login.token)" }
Assert-StatusCode { Invoke-RestMethod -Method Get -Uri "$ApiBaseUrl/students" -Headers @{ Authorization = "Bearer invalid-token" } } 401 "Gateway rejects an invalid token"

$uniqueTag = Get-Date -Format "yyyyMMddHHmmss"
$studentBody = @{
    name = "Review Demo $uniqueTag"
    className = "10th"
    section = "A"
} | ConvertTo-Json
$student = Invoke-RestMethod -Method Post -Uri "$ApiBaseUrl/students" -Headers $headers -ContentType "application/json" -Body $studentBody
if (-not $student.studentId) { throw "Student service did not return a student ID" }
Write-Host "PASS Gateway creates student $($student.studentId)"

$readerLoginBody = @{ username = $ReaderUsername; password = $ReaderPassword } | ConvertTo-Json
$readerLogin = Invoke-RestMethod -Method Post -Uri "$ApiBaseUrl/auth/login" -ContentType "application/json" -Body $readerLoginBody
if (-not $readerLogin.token) { throw "Reader login response did not include a token" }
$readerHeaders = @{ Authorization = "Bearer $($readerLogin.token)" }
Assert-StatusCode {
    Invoke-RestMethod -Method Post -Uri "$ApiBaseUrl/students" -Headers $readerHeaders -ContentType "application/json" -Body $studentBody
} 403 "Gateway blocks writes from a read-only user"

$details = Invoke-RestMethod -Method Get -Uri "$ApiBaseUrl/attendance/student-details/$($student.studentId)" -Headers $headers
if ($details -is [string]) { $details = $details | ConvertFrom-Json }
if ($details.studentId -ne $student.studentId) { throw "Attendance could not resolve the student through Eureka" }
Write-Host "PASS Attendance resolves student service through Eureka"

$attendanceBody = @{
    studentId = $student.studentId
    date = (Get-Date -Format "yyyy-MM-dd")
    status = "PRESENT"
} | ConvertTo-Json
$attendance = Invoke-RestMethod -Method Post -Uri "$ApiBaseUrl/attendance" -Headers $headers -ContentType "application/json" -Body $attendanceBody
if (-not $attendance.attendanceId) { throw "Attendance service did not return an attendance ID" }
Write-Host "PASS Gateway records attendance $($attendance.attendanceId)"

$resultBody = @{
    studentId = $student.studentId
    subject = "Review Demo"
    marks = 95
} | ConvertTo-Json
$result = Invoke-RestMethod -Method Post -Uri "$ApiBaseUrl/results" -Headers $headers -ContentType "application/json" -Body $resultBody
if (-not $result.resultId) { throw "Result service did not return a result ID" }
Write-Host "PASS Gateway creates result $($result.resultId)"
Write-Host "Review 2 smoke demo completed successfully."
