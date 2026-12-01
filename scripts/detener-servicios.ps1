Write-Host 'Cierra cada ventana de servicio con Ctrl+C. No se terminan procesos ajenos automaticamente.'
9101..9106 | ForEach-Object { [PSCustomObject]@{Puerto=$_;Activo=(Test-NetConnection localhost -Port $_ -InformationLevel Quiet -WarningAction SilentlyContinue)} } | Format-Table
