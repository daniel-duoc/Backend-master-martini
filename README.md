# Master Martini - Backend

Backend de Master Martini desarrollado con Java 17,
Spring Boot, Maven, Spring Security, JPA y MySQL.

La arquitectura distribuye seis microservicios en tres
instancias AWS EC2. La aplicación Android consume la API
mediante HTTPS y conserva su interfaz original.

## Arquitectura

```mermaid
flowchart TD
    APP[Android - Kotlin y Jetpack Compose]
    APP -->|HTTPS 443| NG[Nginx]

    subgraph EC2A[EC2 martini-backend]
        NG
        AU[Auth 9101]
        US[Usuarios 9102]
        DB[(MySQL)]
        NG --> AU
        NG --> US
        AU --> US
    end

    subgraph EC2B[EC2 martini-contenidos]
        RE[Recetas 9103]
        FA[Favoritos 9104]
        FA --> RE
    end

    subgraph EC2C[EC2 martini-servicios]
        CU[Cursos 9105]
        NO[Notificaciones 9106]
    end

    NG --> RE
    NG --> FA
    NG --> CU
    NG --> NO
    FA --> CU

    AU --> DB
    US --> DB
    RE -->|TLS| DB
    FA -->|TLS| DB
    CU -->|TLS| DB
    NO -->|TLS| DB
```

## Microservicios

| Servicio | Puerto | Base de datos |
|---|---:|---|
| Auth | 9101 | martini_auth |
| Usuarios | 9102 | martini_usuarios |
| Recetas | 9103 | martini_recetas |
| Favoritos | 9104 | martini_favoritos |
| Cursos | 9105 | martini_cursos |
| Notificaciones | 9106 | martini_notificaciones |

Cada microservicio utiliza credenciales independientes
y permisos exclusivos sobre su propio esquema.

## Infraestructura AWS

| Instancia | Servicios |
|---|---|
| martini-backend | Nginx, MySQL, Auth y Usuarios |
| martini-contenidos | Recetas y Favoritos |
| martini-servicios | Cursos y Notificaciones |

Las instancias se comunican mediante direcciones privadas
dentro de la VPC.

Gateway HTTPS del despliegue evaluado:

https://54.196.190.80/

El endpoint /api/health comprueba la disponibilidad
del gateway, no la salud individual de todos los servicios.

## Seguridad

- HTTPS mediante Nginx y Let's Encrypt.
- Renovación automática del certificado HTTPS.
- Autenticación JWT con firmas RSA RS256.
- Contraseñas protegidas mediante BCrypt.
- Clave privada JWT reservada al servicio Auth.
- Verificación de JWT mediante certificado público.
- Identidad del usuario obtenida del subject del JWT.
- Endpoint interno de usuarios bloqueado en Nginx.
- SSH restringido mediante EC2 Instance Connect.
- Puerto 8080 del backend anterior cerrado.
- Puertos 9101 a 9106 y MySQL sin acceso público.
- Conexiones MySQL remotas mediante TLS VERIFY_IDENTITY.
- Credenciales independientes por esquema.
- Hibernate configurado con DB_DDL=validate en producción.

El tráfico HTTP entre microservicios dentro de la VPC
no está cifrado. TLS interno es una mejora futura.

## API REST

Los endpoints protegidos requieren:

Authorization: Bearer JWT

### Auth

- POST /api/auth/register
- POST /api/auth/login

### Usuarios

- GET /api/usuarios/me
- PUT /api/usuarios/me

El endpoint POST /api/usuarios/interno está reservado
para comunicación interna y no se expone públicamente.

### Recetas y videos

- GET /api/recetas
- GET /api/recetas/categorias
- GET /api/recetas/{id}
- GET /api/videos
- GET /api/videos/{id}

Catálogo de 8 categorías, 24 recetas y 16 videos.

### Favoritos

- GET /api/favoritos
- POST /api/favoritos
- DELETE /api/favoritos/{id}

Tipos admitidos: RECETA, VIDEO y CURSO.

Ejemplo:

```json
{
  "tipo": "RECETA",
  "contenidoId": "bollos-leche"
}
```

### Cursos

- GET /api/cursos
- GET /api/cursos/{id}
- GET /api/cursos/{id}/lecciones
- GET /api/cursos/progreso
- POST /api/cursos/progreso
- POST /api/me/aprendizaje/sincronizar

Catálogo de 9 cursos y 27 lecciones.
El progreso se almacena de forma acumulativa por usuario.

Ejemplo:

```json
{
  "lecciones": ["curso-pasteleria:0"]
}
```

### Notificaciones

- GET /api/notificaciones
- POST /api/notificaciones
- PUT /api/notificaciones/{id}
- DELETE /api/notificaciones/{id}

Ejemplo:

```json
{
  "titulo": "Practicar pastelería",
  "mensaje": "Preparar una receta nueva",
  "programadoPara": "2030-01-01T12:00:00Z",
  "activo": true
}
```

El backend almacena recordatorios. Android programa
las alarmas locales. No se utiliza un servicio push.

## Estructura

```text
Master-Martini-Backend/
├── auth-service/
├── usuarios-service/
├── recetas-service/
├── favoritos-service/
├── cursos-service/
├── notificaciones-service/
├── database/
├── deployment/
├── scripts/
├── .env.example
├── pom.xml
└── README.md
```

## Desarrollo local

Requisitos:

- Java 17.
- Maven Wrapper incluido.
- PowerShell para los scripts de Windows.
- Claves RSA de desarrollo.
- H2 o MySQL según el perfil utilizado.

Desde la raíz del proyecto:

```powershell
. .\scripts\configurar-entorno.ps1
.\scripts\ejecutar-pruebas.ps1
.\scripts\compilar-proyecto.ps1
.\scripts\iniciar-servicios.ps1
```

Configurar previamente las claves y variables requeridas.
No utilizar secretos de producción para desarrollo local.

## Despliegue

1. Compilar los seis microservicios.
2. Crear los seis esquemas mediante database/init.sql.
3. Crear usuarios MySQL independientes por esquema.
4. Configurar las variables de entorno por servicio.
5. Instalar las claves y certificados correspondientes.
6. Instalar los JAR en /opt/martini/.
7. Configurar systemd mediante deployment/systemd/.
8. Configurar Nginx mediante deployment/nginx/.
9. Validar HTTPS, autenticación y conectividad privada.

Las plantillas requieren adaptación al entorno.
No constituyen un instalador automático.

Para una base nueva, preparar y revisar el esquema antes
de utilizar DB_DDL=validate. No ejecutar DB_DDL=update
sobre producción sin respaldo y revisión previa.

## Pruebas

Resultados de las pruebas locales consolidadas:

| Grupo | Aprobadas |
|---|---:|
| Automatizadas Java | 464 |
| Funcionales y resiliencia H2 | 175 |
| Funcionales MySQL | 135 |
| Recuperación MySQL | 7 |
| Persistencia tras reinicio | 15 |
| Aislamiento SQL | 36 |
| Total local | 832 |

Distribución de pruebas automatizadas:

| Microservicio | Aprobadas |
|---|---:|
| Auth | 86 |
| Usuarios | 87 |
| Recetas | 190 |
| Favoritos | 33 |
| Cursos | 35 |
| Notificaciones | 33 |
| Total | 464 |

También se realizaron comprobaciones posteriores en AWS,
integración Android, seguridad de red, persistencia,
migración de usuarios y recuperación de infraestructura.

Entre los resultados finales destacan:

- 6 microservicios operativos.
- 3 instancias EC2 recuperadas tras reinicio.
- 5 usuarios originales migrados.
- 374 registros conservados en 11 tablas durante la prueba.
- 20 de 20 comprobaciones HTTPS y autenticación aprobadas.
- 33 de 33 comprobaciones de puertos públicos aprobadas.
- 12 reglas de entrada de AWS revisadas correctamente.
- 10 pruebas manuales finales de alarmas Android aprobadas.

Los resultados corresponden a las ejecuciones registradas
durante el desarrollo y despliegue del proyecto.

## Integración Android

La aplicación conserva la interfaz original y utiliza
los microservicios mediante Retrofit y HTTPS.

Funcionalidades integradas:

- Registro e inicio de sesión.
- Perfil de usuario.
- Recetas y videos.
- Favoritos.
- Cursos y progreso.
- Recordatorios y alarmas locales.

Repositorio Android:

https://github.com/lucas-parra29/proyeto_master_martini

## Limitaciones y mejoras futuras

- Incorporar migraciones de esquema versionadas.
- Evaluar concurrencia con múltiples réplicas.
- Incorporar TLS entre microservicios.
- Automatizar la renovación del certificado TLS de MySQL.
- Evaluar alta disponibilidad de MySQL.
- La prueba directa con un JWT firmado por la antigua
  clave RSA no fue ejecutada; sí se verificó la separación
  criptográfica de las claves.
- Administración, recuperación de contraseña, constancias
  y eliminación de cuenta no forman parte de esta API.

## Control de versiones

La arquitectura de microservicios se mantiene en la rama
microservicios. La rama main conserva el backend original.

No publicar contraseñas, tokens, claves privadas,
archivos de entorno reales ni respaldos de producción.
