$ErrorActionPreference = 'Stop'
Push-Location $PSScriptRoot
try {
    javac -encoding UTF-8 --release 17 -d build src/*.java
    if ($LASTEXITCODE -ne 0) { throw 'Compilation failed' }
    foreach ($name in 'Warehouse', 'Resources', 'FirstAid') {
        Write-Output $name
        Get-Content ("tests/" + $name.ToLowerInvariant() + ".in") | java -cp build $name
        if ($LASTEXITCODE -ne 0) { throw 'Run failed' }
    }
} finally {
    Pop-Location
}
