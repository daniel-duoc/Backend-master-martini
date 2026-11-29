# Master Martini — backend de seis microservicios

Versión candidata, no compilada en el entorno de entrega (Maven no pudo descargar su distribución). Los tres servicios originales se conservan, con perfiles prod adicionales. El antiguo monolito se excluye del reactor y del ZIP; permanece en el archivo original y GitHub. No desplegar directamente sobre producción.

## Windows / IntelliJ
Abrir el pom.xml raíz como proyecto Maven. Java 17. Desde la raíz, ejecutar ` .\scripts\generar-claves.ps1` únicamente si no existen claves de desarrollo; después ` . .\scripts\configurar-entorno.ps1` (dot sourcing). Usar claves de desarrollo, nunca las de producción. Ejecutar ` .\scripts\ejecutar-pruebas.ps1`, luego ` .\scripts\compilar-proyecto.ps1`. Para iniciar los seis servicios: ` .\scripts\iniciar-servicios.ps1`. H2 es volátil: reiniciar servicios pierde datos. No reiniciar usuarios independientemente de auth durante pruebas con datos previos. Maven wrapper y versión Spring Boot se conservan del original.

## API
Todos los endpoints nuevos requieren Authorization: Bearer JWT. El usuario se obtiene del subject, nunca del cuerpo.

- POST /api/auth/register y /api/auth/login (originales).
- GET/PUT /api/usuarios/me (originales).
- GET /api/recetas, /api/recetas/categorias, /api/recetas/{id}, /api/videos, /api/videos/{id} (originales).
- GET /api/favoritos; POST con {"tipo":"CURSO","contenidoId":"curso-horneo"}; DELETE /api/favoritos/{id}. Tipos RECETA, VIDEO, CURSO. Duplicado 409, contenido inexistente 404, catálogo caído 503. Título validado contra catálogo.
- GET /api/cursos, /api/cursos/{id}, /api/cursos/{id}/lecciones; GET /api/cursos/progreso; POST /api/cursos/progreso o /api/me/aprendizaje/sincronizar con {"lecciones":["curso-horneo:0"]}. Unión acumulativa, índices desde cero. Catálogo inmutable de 9 cursos y 27 lecciones extraído de Android.
- GET/POST /api/notificaciones; PUT/DELETE /api/notificaciones/{id}. Cuerpo {"titulo":"Hornear","mensaje":"Revisar horno","programadoPara":"2030-01-01T12:00:00Z","activo":true}. Android programa las alarmas locales; backend no envía push.

## Android
El ZIP Android adjunto usa rutas /api/me, /api/me/favoritos (modelo por título), /api/contenidos, administración, reset, eliminación de cuenta y constancias. No son compatibles automáticamente con esta API. Adaptar Retrofit y Room a identificadores estables y tipos; migrar perfil a /api/usuarios/me; retirar o deshabilitar funciones fuera de alcance (administración, constancias, recuperación y borrado de cuenta no implementados). Progreso conserva la ruta y formato existentes. Recordatorios requieren nueva integración y reprogramación local. No se modifica Android en esta entrega. El catálogo de recetas original puede diferir de contenidos nuevos de Android.

## AWS / MySQL
Instancia 1 auth 9101, usuarios 9102, MySQL y Nginx HTTPS; instancia 2 recetas 9103 y favoritos 9104; instancia 3 cursos 9105 y notificaciones 9106. Crear esquemas con database/init.sql y usuarios separados con permisos exclusivos por esquema. Configurar variables de entorno por servicio; no copiar secretos a Git. En una base vacía de ensayo usar DB_DDL=update para crear tablas, revisar DDL y luego validate; migraciones versionadas y migración de datos del monolito pendientes. No ejecutar update en una base de producción existente sin respaldo. Los cursos se mantienen en catálogo Java, progreso en MySQL. Configurar IP privadas en Nginx y URL internas. Plantillas systemd y Nginx no son instalación automática. Proteger archivos env con permisos restrictivos, clave privada solo en auth. Restringir SSH y cerrar 8080 público después de validar migración. No exponer 9101–9106 ni MySQL públicamente. HTTP interno no cifra tráfico; considerar TLS interno antes de producción.

## Verificación pendiente
363 pruebas originales históricamente aprobadas por el usuario, no reejecutadas aquí. Nuevas pruebas de seguridad reutilizadas y pruebas unitarias de catálogo, favoritos y recordatorios incluidas, sin ejecutar. Faltan pruebas REST/JPA completas de los tres nuevos servicios, pruebas funcionales conjuntas, concurrencia en múltiples réplicas, MySQL, Android y AWS. La sincronización de progreso serializa escrituras en una sola instancia; no garantiza concurrencia entre réplicas. No se ha realizado commit, push ni despliegue.
