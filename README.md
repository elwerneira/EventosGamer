# GREEGAME

## Examen final transversal (semana 9)

- Usuarios empresa: se marcan al registrarse y administran sus marcas en `/empresa/marcas`, eligiendo secciones (inicio, explorar y detalle) y eventos donde estarán presentes.
- La publicación de eventos pide estacionamiento, locomoción colectiva, comidas, alojamiento y expositores (opcionales).
- API: el login entrega además `refreshToken` (7 días, de un solo uso). `POST /api/auth/refresh` lo rota, `POST /api/auth/logout` lo revoca y reutilizar uno ya usado cierra todas las sesiones de la cuenta. Ambos requieren CSRF. El token de acceso sigue siendo válido hasta 15 minutos después del cierre.
- La contraseña de las cuentas de demostración ya no está en el código.

## Estado semana 8

`.\mvnw.cmd clean verify` (JDK 27, compilación para Java 17, H2): 144 pruebas sin fallos. Cobertura JaCoCo del código Java:

| Capa | Ramas | Líneas |
| --- | ---: | ---: |
| Frontend Java (controladores MVC) | 92,50 % (37/40) | 100 % (127/127) |
| Backend Java (API, servicios, seguridad, repositorios y entidades) | 94,30 % (215/228) | 99,19 % (490/494) |
| **Total** | **94,03 % (252/268)** | **99,36 % (617/621)** |

JaCoCo mide código Java, no HTML ni CSS. `verify` falla si alguna clase baja del 90 % de líneas o el proyecto completo baja del 90 % de ramas.

Cambios de la semana: `WebSecurityCongig` pasa a llamarse `WebSecurityConfig`, se elimina un import sin uso en `ApiController`, se unifica la búsqueda de cuentas en `AccountService` y se agregan siete pruebas.

### Límites conocidos

- Quedan 16 ramas y 4 líneas sin cubrir; `ApiController` y `SecurityAudit` tienen 1 de 2 ramas cada una.
- El workflow de GitHub ejecuta `test`, no `verify`: el mínimo del 90 % se comprueba en el equipo local. Conserva el nombre «Sumativa semana 5».
- El paquete `Informacion.Eventos` usa mayúsculas, contra la convención de Java.
- Sin `EVENTOS_DEMO_PASSWORD`, las cuentas de demostración nuevas reciben una contraseña aleatoria; las existentes conservan la suya.

## Sumativa semana 5

Las publicaciones guardan su autor. Los eventos anteriores sin autor se asocian una sola vez al administrador player1; no se reemplazan cuentas, contraseñas, perfiles ni eventos. Al reiniciar se conservan las propiedades existentes.

- `/mis-eventos` y `/api/mis-eventos`: publicaciones del usuario autenticado.
- `/eventos/{id}/comunidad` y `/api/eventos/{id}/comunidad`: multimedia, comentarios y valoraciones; acceso privado.
- `POST /eventos/{id}/media` y `POST /api/eventos/{id}/media`: el autor agrega JPEG/PNG (5 MB, hasta 10 megapíxeles) o MP4 (7 MB). Los bytes y metadatos se guardan en MySQL, sin usar nombres de archivo del cliente. El MP4 se valida por tipo y firma de contenedor; no se realiza un análisis antivirus ni una transcodificación.
- `POST /eventos/{id}/compartir` y `POST /api/eventos/{id}/compartir`: solo el autor comparte en la comunidad; se ofrecen enlaces de WhatsApp, Facebook y X. El destinatario inicia sesión para acceder al detalle. No se publican tokens en los enlaces.
- `POST /eventos/{id}/comentarios` y `POST /api/eventos/{id}/comentarios`: usuarios autenticados; máximo 500 caracteres, texto escapado al mostrarlo. Se muestran los 50 comentarios más recientes.
- `POST /eventos/{id}/valoracion` y `PUT /api/eventos/{id}/valoracion`: puntuación 1 a 5; cada cuenta tiene un solo voto por evento y puede actualizarlo.
- `/comunidad` y `/api/comunidad`: lista privada de publicaciones compartidas.

Todas las escrituras conservan CSRF. La API privada requiere además JWT Bearer; una cookie CSRF o una sesión web no sustituyen el JWT. Para publicar enlaces externos configura `eventos.public-base-url` con el origen público del sitio; el valor predeterminado es `http://localhost:8080` y no se confía en el encabezado Host de la solicitud.

### Cobertura y análisis

`./mvnw.cmd -Dspring.profiles.active=test test` genera `target/site/jacoco/index.html`, `jacoco.xml` y los resultados Surefire. Las fechas de los eventos de prueba se ajustan solo en las bases de prueba para que el calendario no invalide la verificación de próximos eventos.

`./scripts/analyze-security.ps1` ejecuta pruebas y OWASP Dependency-Check mediante el perfil `security-analysis`. Requiere `NVD_API_KEY` en el entorno de la terminal o como variable de usuario de Windows. Se generan reportes HTML y JSON; el análisis falla si detecta un CVSS de 9 o superior. Un error de actualización NVD no equivale a un reporte sin vulnerabilidades.

`./scripts/analyze-sonar.ps1` genera cobertura y la envía con el código Java y HTML a SonarCloud. Requiere `SONAR_TOKEN` y cambiar el proyecto de Automatic Analysis a análisis CI: el modo automático no importa cobertura. Las claves se configuran fuera de Git; no se colocan en el pom ni en el README.

El workflow `.github/workflows/sumativa-semana5.yml` ejecuta pruebas y conserva cobertura. Los pasos de Sonar y Dependency-Check se ejecutan cuando existen los respectivos secretos `SONAR_TOKEN` y `NVD_API_KEY` en el repositorio. Si falta un secreto, el workflow informa la omisión; no constituye una ejecución de ese análisis.

La solicitud, activación y clave NVD no forman parte de los archivos públicos ni del ZIP. La API NVD se usa para evaluar dependencias y no está integrada en las pantallas del sitio gamer.

Los apartados de semanas anteriores que siguen conservan sus resultados históricos.

## Semana 4

La publicación de eventos está disponible para usuarios autenticados en `/eventos/publicar` y `POST /api/eventos`. El formulario web requiere sesión y CSRF. La API requiere JWT para publicar y CSRF para todas las escrituras, incluido el login. La búsqueda y el login conservan acceso público; el login público no significa que se omita CSRF.

1. Ejecutar `GET /api/csrf` y conservar la cookie `XSRF-TOKEN`.
2. Enviar el valor `token` de la respuesta en el encabezado indicado por `headerName` (`X-XSRF-TOKEN`) al hacer `POST /api/auth/login`.
3. Enviar `Authorization: Bearer TOKEN` para las rutas privadas, y además cookie y encabezado CSRF para publicar.

Importar `postman/GREEGAME_S4.postman_collection.json` y ejecutar las solicitudes en orden, con las cookies habilitadas. Incluye casos 200, 201, 400, 401 y 403. La solicitud 09 crea un evento de demostración; utilizar una base de prueba para la evidencia. Las variables de JWT y CSRF se entregan vacías.

La colección renueva automáticamente CSRF antes de cada escritura, porque Spring Security puede rotarlo al autenticar una solicitud. Para peticiones manuales, vuelve a obtener `/api/csrf` antes de publicar y conserva las cookies. La publicación admite fechas futuras hasta 2037, dentro del rango de la columna TIMESTAMP de MySQL.

La asignación del ID utiliza una secuencia JPA en `event_id_sequence`. Los scripts `schema.sql` y `data.sql` crean e inicializan esta tabla sin cambiar los IDs, cuentas o eventos existentes. No se reinician los volúmenes de Docker.

Validación automatizada: `./mvnw.cmd -Dspring.profiles.active=test test`. El perfil test usa H2. La verificación MySQL debe utilizar una base separada para conservar los datos locales.

Los resultados ZAP de la semana 3 que siguen son históricos. El análisis estático de la semana 4 corresponde a SonarQube Cloud y se documenta en el informe de resultados de esa semana.


GREEGAME reúne las funcionalidades del caso gamer y la revisión de seguridad de la sumativa: frontend Thymeleaf, API REST, Spring Security, persistencia JPA/MySQL y análisis OWASP Top 10 2021. El inicio incluye eventos recientes, populares y tres banners comerciales de demostración: VECTOR, RESPAWN+ y PIXEL LAB.

### Controles de seguridad incorporados

- Dos cadenas de Spring Security: sesión y CSRF para la web; JWT sin sesión para `/api/**`. El detalle y las fotografías son privados; `/api/admin/**` requiere ADMIN.
- Cabeceras CSP, Permissions Policy, Referrer Policy, CORP, COOP y COEP. La sesión web expira tras 15 minutos de inactividad y utiliza cookies HttpOnly y SameSite=Lax.
- Búsquedas con textos de hasta 254 caracteres y fechas entre 1900 y 2100; consultas JPA parametrizadas y salida escapada en Thymeleaf.
- Límite compartido entre logins web y API de 30 solicitudes por IP en 60 segundos, con respuesta 429 al superarlo. El control reside en memoria por instancia. Se registran autenticaciones sin contraseñas ni JWT.

### Resultados verificados

Revisión ampliada del **5 de noviembre de 2026** con ZAP 2.17.0 en modo pasivo, sobre copias aisladas anterior y corregida:

| Alcance | Altas | Medias | Bajas | Informativas |
| --- | ---: | ---: | ---: | ---: |
| Frontend antes | 0 | 1 | 4 | 4 |
| Frontend después | 0 | 0 | 0 | 4 |
| API antes | 0 | 0 | 1 | 3 |
| API después | 0 | 0 | 0 | 3 |

Se verificaron 29 solicitudes web y 23 API por versión: **104 solicitudes explícitas**, adicionales al rastreo. Incluyen inicio, registro por GET, siete filtros, detalles, fotografías y permisos sin token, USER y ADMIN. No se crearon cuentas ni se editaron perfiles o eventos durante estos análisis. Cada alcance conserva `report.html`, `report.json`, `coverage.json` y `configuration.json`.

Los avisos informativos se conservaron, incluido el potencial XSS de baja confianza. No se ejecutaron ataques activos. Estos resultados no certifican ausencia absoluta de vulnerabilidades; el informe relaciona los hallazgos y las pruebas con las diez categorías OWASP de la edición 2021.

### HTTPS local

Para iniciar MySQL y la aplicación con el perfil HTTPS, en una terminal dentro de `Eventos`:

```powershell
.\scripts\start-https.ps1
```

En otra terminal, comprobar la respuesta con el certificado esperado:

```powershell
curl.exe --cacert .\data\tls\greegame-local.pem https://localhost:8443/
```

El script conserva o genera el certificado de laboratorio bajo `data/tls`, configura TLS 1.2/1.3 y activa la cookie Secure. El certificado es autofirmado y no acredita confianza pública. Las claves privadas y contraseñas locales no se incluyen en Git ni en los paquetes de entrega.


## Cuentas de demostración

| Correo | Contraseña inicial |
| --- | --- |
| player1@eventos.test | `EVENTOS_DEMO_PASSWORD` |
| player2@eventos.test | `EVENTOS_DEMO_PASSWORD` |
| player3@eventos.test | `EVENTOS_DEMO_PASSWORD` |

Se crean únicamente cuando no existen. El registro permite crear cuentas adicionales con nombre, correo y contraseña. Las cuentas y sus perfiles persisten al reiniciar. Los usuarios de ejemplo se guardan también con BCrypt, no con contraseñas en texto plano en la base.

El registro exige entre 10 y 64 caracteres y un máximo de 72 bytes por el límite de BCrypt. El correo se normaliza a minúsculas y debe ser único.

## Rutas y controles

| Ruta | Acceso | Función |
| --- | --- | --- |
| `/`, `/home` | Público | Próximos eventos, destacados y publicidad ficticia |
| `/registro` | Público | Registro real de cuentas |
| `/login` | Público | Autenticación por correo y contraseña |
| `/login.css` | Público | Estilo adaptable de todas las vistas |
| `/perfil` | Privado | Nombre de usuario, juegos, avatar y preferencia de notificaciones |
| `/eventos` (GET) | Público | Resúmenes y siete filtros combinables: nombre, videojuego, categoría, país, ciudad, fecha y modalidad |
| `/eventos/{id}` | Privado | Descripción, videojuego, ubicación o enlace, fecha, hora, organizadores, requisitos, inscripción, servicios y fotografías |
| `/eventos/fotos/{filename}` | Privado | Fotografías con sesión web; no se publican como recursos estáticos |
| `/logout` (POST) | Sesión | Cierre de sesión con token CSRF |

Las demás rutas requieren autenticación. CSRF permanece activo para todos los formularios POST. Los perfiles se seleccionan a partir de la sesión, nunca a partir de un correo enviado desde el formulario. Las consultas usan parámetros y las vistas escapan el contenido de los usuarios. Las contraseñas no se devuelven en los formularios con errores.

## Persistencia y conservación de datos

El perfil predeterminado es `mysql`. Las credenciales se leen desde variables de entorno; no se guardan contraseñas de MySQL en el código. `schema.sql` crea las tablas si faltan y `data.sql` inserta los eventos de ejemplo únicamente cuando no existen. Hibernate valida el esquema con `ddl-auto=validate`, sin borrar ni recrear tablas.

`Account` almacena la cuenta y su perfil en la tabla `accounts`; `StoredEvent` mapea la tabla `events`. `AccountRepository` y `EventJpaRepository` son repositorios Spring Data JPA. El registro fuerza una inserción y rechaza correos repetidos sin sobrescribir contraseñas. El perfil H2 se conserva como alternativa local y para compatibilidad con los datos anteriores:

```powershell
.\mvnw.cmd spring-boot:run '-Dspring-boot.run.profiles=h2'
```

Los datos originales están en `data/eventos.mv.db`. No borrar ese archivo. En esta instalación se copiaron 3 cuentas con perfil y 3 eventos a MySQL, comparando todos sus campos y conservando los hashes BCrypt. La ampliación gamer agrega `event_details` y `event_photos`, sin modificar las columnas ni los valores de los eventos existentes. Se incorpora un cuarto evento online de demostración. La inicialización inserta solamente filas que faltan y conserva los datos editados. Las pruebas usan una base independiente; no deben ejecutarse contra `greegame`.

El inicio muestra los eventos próximos ordenados por fecha de publicación descendente y una selección de populares guardada en la base.

## Pruebas

```powershell
.\mvnw.cmd verify
```

Las pruebas habituales usan H2 en memoria con JPA. Para comprobar el motor MySQL, crear una base de verificación nueva, configurar `MYSQL_URL` con su nombre y ejecutar:

```powershell
.\mvnw.cmd '-Dspring.profiles.active=mysql' verify
```

El conjunto registra cuentas y edita perfiles de demostración. No reutilizar una base con datos de usuarios para esta comprobación.

## API JWT (Semana 2)

El arranque `scripts/start-local.ps1` prepara MySQL y carga `JWT_SECRET` desde `.env`. Si falta, genera una clave aleatoria de 32 bytes sin cambiar las contraseñas existentes. Mantener `.env` privado y conservarlo entre reinicios. Para ejecutar Maven directamente, cargar primero `scripts/start-mysql.ps1` en esa terminal; para H2 también se necesita `JWT_SECRET` en el entorno. La clave fija de `src/test/resources` es exclusivamente de pruebas.

| Ruta | Acceso |
| --- | --- |
| `POST /api/auth/login` | Público; JSON con `email` y `password` |
| `GET /api/eventos` | Público; resúmenes y los mismos siete filtros que la web |
| `GET /api/eventos/{id}` | Token JWT válido en `Authorization: Bearer TOKEN` |
| `GET /api/admin/resumen` | ADMIN; cantidad de cuentas y eventos |
| `GET /api/eventos/fotos/{filename}` | JWT válido; descarga de fotografías privadas |

Parámetros de búsqueda: `name`, `videoGame`, `category`, `country`, `location` (ciudad), `date` (`AAAA-MM-DD`) y `modality` (`Presencial` u `Online`). Son opcionales y se combinan. Nombre y videojuego admiten texto parcial sin distinguir mayúsculas. Los resultados públicos usan `EventSummary` y no contienen descripción, dirección, enlace de acceso, requisitos, inscripción ni fotografías. El detalle API incluye esos datos y los nombres de archivo de las fotografías; descargarlos mediante la ruta API protegida.

El login devuelve `accessToken`, `tokenType` y `expiresIn` (900 segundos). Las tres cuentas de demostración existentes pueden autenticarse usando su contraseña. La API consulta las cuentas y eventos mediante JPA. Valida firma HS256, emisor, vencimiento y existencia de la cuenta; consulta los permisos actuales de la cuenta al recibir cada token. Los roles se guardan en `account_roles`: player1 es ADMIN y muestra «Administrador · GREEGAME» en su perfil; player2 y player3 son USER.

La API `/api/**` usa autenticación Bearer sin sesión y mantiene CSRF activo mediante cookie y token para las operaciones que modifican datos, incluido el login.
Ejemplo en PowerShell, después de iniciar la aplicación:

```powershell
$body = @{ email = 'player2@eventos.test'; password = $env:EVENTOS_DEMO_PASSWORD } | ConvertTo-Json
$csrf = Invoke-RestMethod http://127.0.0.1:8080/api/csrf -SessionVariable apiSession
$login = Invoke-RestMethod http://127.0.0.1:8080/api/auth/login -WebSession $apiSession -Headers @{ $csrf.headerName = $csrf.token } -Method Post -ContentType 'application/json' -Body $body
Invoke-RestMethod http://127.0.0.1:8080/api/eventos/1 -Headers @{ Authorization = "Bearer $($login.accessToken)" }
```

JJWT: https://github.com/jwtk/jjwt#installation

- Spring Boot, requisitos: <https://docs.spring.io/spring-boot/system-requirements.html>
- Spring Security, CSRF: <https://docs.spring.io/spring-security/reference/servlet/exploits/csrf.html>
- Spring Boot, bases SQL: <https://docs.spring.io/spring-boot/reference/data/sql.html>
- Spring Boot, inicialización y validación del esquema: <https://docs.spring.io/spring-boot/how-to/data-initialization.html>
- MySQL, instalación mediante ZIP en Windows: <https://dev.mysql.com/doc/refman/8.4/en/windows-install-archive.html>

Colección de Semana 5: importar `postman/GREEGAME_S5.postman_collection.json`. Ejecutar desde la raíz del proyecto para resolver `postman/fixtures/s5-prueba.png`. Incluye 23 solicitudes principales, 10 consultas auxiliares CSRF y 32 aserciones. Crea datos de prueba; usar una base separada para las verificaciones automatizadas.

### Revisión final de dependencias de Semana 5

Se fijan Logback 1.6.5 (core y classic) y json-smart 2.6.1 (alcance de pruebas). La regresión de json-smart comprueba el rechazo de un carácter 0x1A seguido de contenido inválido. Las fuentes del fabricante son https://logback.qos.ch/news.html y https://github.com/netplex/json-smart-v2/pull/305.

JAXB 4.0.9 conserva un aviso de SCA sobre XXE. No se encontró una versión corregida publicada en Maven Central al revisar esta entrega. Los controladores no reciben documentos XML externos y el login de la API rechaza application/xml con HTTP 415. Esto delimita la exposición observada y no equivale a resolver la vulnerabilidad de la biblioteca. Se conserva el aviso para seguimiento.

## Semana 6

Gestión de cuentas en `/admin/usuarios` y `/api/admin/usuarios`, restringida a ADMIN: listar, crear y editar nombres y roles USER/ADMIN. El correo de una cuenta existente, su contraseña, perfil y publicaciones se conservan. No hay eliminación de cuentas. El administrador no puede retirar su propio rol; los cambios de roles se serializan para evitar retirar mutuamente los últimos permisos. El servicio consulta el rol actual de la base incluso ante una sesión web antigua. Los formularios y escrituras de API mantienen CSRF y el acceso API requiere JWT.

Cada clase de producción tiene su test específico en `src/test/java/Informacion/Eventos`: 50 clases y 50 correspondencias, documentadas en `docs/S6/Matriz_clases_tests.csv`. Las pruebas unitarias aíslan dependencias con Mockito. Los repositorios e identidades persistentes se verifican adicionalmente con integración JPA: una interfaz de Spring Data o una entidad sin lógica no se presenta como un servicio unitario simulado. Las pruebas de regresión de semanas anteriores se conservan.

Referencia de organización del docente: https://github.com/cvalverd/bdget (commit revisado `4c404d6192f631e4933938559807895629052a26`). Se mantiene la versión de pruebas administrada por Spring Boot; no se copiaron configuraciones antiguas ni archivos de conexión del ejemplo.

Ejecutar desde la raíz:

```powershell
.\mvnw.cmd test
.\mvnw.cmd test '-Dsurefire.runOrder=reversealphabetical'
```

La preparación de Semana 6 pasó 127 pruebas con H2 y 127 con MySQL en una base separada. JaCoCo registró 98,10 % de líneas, 86,18 % de ramas y 94,54 % combinada. Los controladores del frontend alcanzaron 95,54 % de líneas. Esto mide Java; no significa cobertura de HTML o CSS. Las vistas se comprueban mediante peticiones MockMvc con renderizado Thymeleaf, validación, CSRF, roles y escape de texto. El reporte local está en `target/site/jacoco/index.html` y los resultados en `target/surefire-reports`.

La verificación MySQL crea datos de prueba: usar siempre una base nueva y separada de la habitual. No ejecutar las pruebas automatizadas contra cuentas o eventos personales. La entrega conserva el caso gamer y no incorpora `/recetas`.


## Semana 7 — moderación y cobertura

- Los comentarios nuevos quedan PENDING hasta la revisión de ADMIN. Los anteriores sin registro de moderación conservan su visibilidad y pueden revisarse desde el filtro APPROVED.
- Web privada: `/admin/comentarios`; API privada: GET `/api/admin/comentarios?status=PENDING&page=0` y PUT `/api/admin/comentarios/{id}`.
- La decisión usa JSON `{"decision":"APPROVED","reason":"Opinión respetuosa"}` o HIDDEN, con motivo obligatorio de hasta 240 caracteres. La escritura requiere JWT y CSRF en la API; formulario y CSRF en la web.
- La consulta y el contador de comunidad incluyen solamente comentarios aprobados o anteriores no moderados. Ocultar conserva texto y autor; se guarda la última decisión, motivo, administrador y fecha. No es un historial completo de todas las decisiones.
- La comprobación del rol vigente se realiza también en el servicio. La tabla adicional `comment_moderation` no altera columnas ni borra comentarios anteriores.
- `mvnw.cmd verify` ejecuta pruebas, informe y mínimos JaCoCo del 90 % (LINE por clase ejecutable y BRANCH del proyecto completo). Las interfaces sin código no tienen líneas ejecutables. HTML/CSS se verifican funcionalmente; no se atribuye cobertura JaCoCo a esos archivos.
