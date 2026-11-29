$ErrorActionPreference = 'Stop'
$env:JWT_KEYSTORE_PATH = "$env:USERPROFILE\martini-keys\martini-jwt.p12"
$env:JWT_PUBLIC_KEY_PATH = "$env:USERPROFILE\martini-keys\martini-public.pem"
if (!(Test-Path $env:JWT_KEYSTORE_PATH) -or !(Test-Path $env:JWT_PUBLIC_KEY_PATH)) { throw 'Primero genera las claves' }
$env:JWT_KEYSTORE_PASSWORD = [System.Net.NetworkCredential]::new('',(Read-Host 'Password keystore' -AsSecureString)).Password
$b=New-Object byte[] 32; $rng=[System.Security.Cryptography.RandomNumberGenerator]::Create(); $rng.GetBytes($b); $rng.Dispose(); $env:INTERNAL_SERVICE_KEY=[Convert]::ToBase64String($b)
$env:USUARIOS_SERVICE_URL='http://localhost:9102'
$env:RECETAS_SERVICE_URL='http://localhost:9103'
$env:CURSOS_SERVICE_URL='http://localhost:9105'
