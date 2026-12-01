Push-Location (Join-Path $PSScriptRoot '..')
try { & .\mvnw.cmd clean package; if ($LASTEXITCODE -ne 0) { throw 'Compilacion fallida' } } finally { Pop-Location }
