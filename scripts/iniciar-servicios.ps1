$root=(Resolve-Path (Join-Path $PSScriptRoot '..')).Path
foreach ($s in @('usuarios','auth','recetas','cursos','favoritos','notificaciones')) {
 Start-Process powershell.exe -WorkingDirectory $root -ArgumentList '-NoExit','-Command',".\mvnw.cmd -f $s-service/pom.xml spring-boot:run"
}
