$ErrorActionPreference = 'Stop'
Push-Location $PSScriptRoot
try {
    New-Item -ItemType Directory -Force build | Out-Null
    javac -encoding UTF-8 --release 17 -d build src/*.java
    if ($LASTEXITCODE -ne 0) { throw 'Compilation failed' }
    java -cp build Tests
    if ($LASTEXITCODE -ne 0) { throw 'Tests failed' }
    $runs = @(
        @('CityCrossroads', 'crossroads.in', ''),
        @('Delivery', 'delivery.in', ''),
        @('SecondNetwork', 'network.in', ''),
        @('SecondNetwork', 'network.in', '--different'),
        @('ExamSchedule', 'exams.in', '--counts')
    )
    $output = @()
    foreach ($run in $runs) {
        $output += ($run[0] + ' ' + $run[2]).TrimEnd()
        $javaArgs = @('-cp', 'build', $run[0])
        if ($run[2]) { $javaArgs += $run[2] }
        $output += Get-Content (Join-Path 'tests' $run[1]) | java @javaArgs
        if ($LASTEXITCODE -ne 0) { throw 'Run failed' }
    }
    $output | Set-Content -Encoding UTF8 results.txt
    Get-Content results.txt
} finally {
    Pop-Location
}
