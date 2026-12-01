$dir="$env:USERPROFILE\martini-keys"
New-Item -ItemType Directory -Force $dir | Out-Null
if (Test-Path "$dir\martini-jwt.p12") { throw 'Keystore existente; no se sobrescribe' }
keytool -genkeypair -alias martini-jwt -keyalg RSA -keysize 2048 -validity 3650 -storetype PKCS12 -keystore "$dir\martini-jwt.p12" -dname "CN=Master Martini"
if ($LASTEXITCODE -ne 0) { throw 'Error keytool' }
keytool -exportcert -rfc -alias martini-jwt -keystore "$dir\martini-jwt.p12" -file "$dir\martini-public.pem"
if ($LASTEXITCODE -ne 0) { throw 'Error exportando certificado' }
