$ErrorActionPreference = 'Stop'
Push-Location $PSScriptRoot
try {
    New-Item -ItemType Directory -Force 'build' | Out-Null
    javac -encoding UTF-8 --release 17 -d build src/*.java
    if ($LASTEXITCODE -ne 0) { throw 'Compilation failed' }
    java -cp build Tests
    if ($LASTEXITCODE -ne 0) { throw 'Tests failed' }
    java -cp build Main | Set-Content -Encoding UTF8 results.txt
    if ($LASTEXITCODE -ne 0) { throw 'Run failed' }
    Get-Content results.txt
} finally {
    Pop-Location
}
