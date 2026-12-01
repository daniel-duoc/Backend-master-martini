Push-Location (Join-Path $PSScriptRoot '..')
try { & .\mvnw.cmd clean test; if ($LASTEXITCODE -ne 0) { throw 'Pruebas fallidas' } } finally { Pop-Location }
