# Autoescuela

Aplicación web de ejemplo con **Spring Boot** y **Spring Security**: login por formulario con usuarios guardados en base de datos (MySQL), contraseñas cifradas con BCrypt y una página principal accesible solo tras autenticarse.

> ⚠️ Proyecto de prácticas / desarrollo. Las credenciales de la sección [Usuarios iniciales](#usuarios-iniciales) son de ejemplo y **no deben usarse en producción**.

## Tecnologías

| Componente | Versión / detalle |
|---|---|
| Java | 17 |
| Spring Boot | 4.1.4 |
| Spring Security | 7 (form login, CSRF, sesiones) |
| Spring Data JPA / Hibernate | `ddl-auto=update` |
| Base de datos | MySQL 8 (localhost, puerto 3306) |
| Vistas | Thymeleaf + Bootstrap 5.3 (CDN) + CSS propio |
| Build | Maven Wrapper (`mvnw`) |

## Requisitos previos

- JDK 17 (el proyecto no necesita Maven instalado: se usa el wrapper incluido).
- MySQL en marcha en `localhost:3306`. La base de datos `autoescuela` se crea automáticamente al arrancar si no existe (`createDatabaseIfNotExist=true`).
- Un usuario de MySQL con permisos sobre esa base de datos (por defecto: `root` sin contraseña).

## Puesta en marcha

```powershell
# 1. (Opcional) Si tu usuario de MySQL no es root o tiene contraseña:
$env:DB_USERNAME = "tu_usuario"
$env:DB_PASSWORD = "tu_contraseña"

# 2. Arrancar la aplicación
.\mvnw.cmd spring-boot:run
```

Luego abre http://localhost:8080 — serás redirigido a http://localhost:8080/login.

También puedes compilar y ejecutar el JAR:

```powershell
.\mvnw.cmd package
java -jar target\demo-0.0.1-SNAPSHOT.jar
```

### Configuración

Las propiedades están en [`src/main/resources/application.properties`](src/main/resources/application.properties):

```properties
spring.application.name=autoescuela
server.port=8080

spring.datasource.url=jdbc:mysql://localhost:3306/autoescuela?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Europe/Madrid
spring.datasource.username=${DB_USERNAME:root}
spring.datasource.password=${DB_PASSWORD:}
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.open-in-view=false

# Carga data.sql después de crear las tablas (usuarios, contraseñas y roles)
spring.jpa.defer-datasource-initialization=true
spring.sql.init.mode=always
```

- `DB_USERNAME` / `DB_PASSWORD`: variables de entorno para las credenciales de MySQL (valores por defecto entre `:`).
- `spring.jpa.hibernate.ddl-auto=update`: crea/actualiza la tabla `usuario` automáticamente.
- `spring.jpa.defer-datasource-initialization=true` + `spring.sql.init.mode=always`: ejecuta [`data.sql`](src/main/resources/data.sql) después de crear la tabla, para insertar los datos iniciales.
- En los tests se usa una base H2 en memoria ([`src/test/resources/application.properties`](src/test/resources/application.properties)), por lo que no necesitan MySQL.

## Usuarios iniciales

Al crear la base de datos, [`data.sql`](src/main/resources/data.sql) inserta estos usuarios **solo si aún no existen** (las contraseñas se guardan hasheadas con BCrypt; en el script solo se ven los hashes, nunca las contraseñas en claro):

| Usuario | Contraseña | Rol | Descripción |
|---|---|---|---|
| `admin` | `admin123` | `ROLE_ADMIN` | Administrador |
| `usuario` | `usuario123` | `ROLE_USER` | Usuario normal |

Si cambias una contraseña en la base de datos, el siguiente arranque no la sobrescribirá (los `INSERT` llevan `WHERE NOT EXISTS`). En producción, cambia estas credenciales y considera un sistema de registro/recuperación de contraseña.

## Endpoints

| Ruta | Acceso | Descripción |
|---|---|---|
| `GET /login` | Público | Formulario de inicio de sesión (con enlace a registro) |
| `POST /login` | Público (CSRF) | Procesa las credenciales; éxito → `/`, error → `/login?error` |
| `GET /registro` | Público | Formulario de registro |
| `POST /registro` | Público (CSRF) | Crea un usuario nuevo con rol `USER` y contraseña BCrypt; éxito → `/login?registro=ok` |
| `GET /` | Autenticado | Página principal con el nombre de usuario y sus roles (los administradores ven el botón de gestión de usuarios; el menú del usuario ofrece “Mi perfil” y “Cerrar sesión”) |
| `GET /perfil` | Autenticado | Hoja de usuario: datos de la cuenta (y el rol, solo para administradores) |
| `GET /admin/usuarios` | `ROLE_ADMIN` | Listado de usuarios (id, usuario, rol y estado) |
| `POST /admin/usuarios/{id}/rol` | `ROLE_ADMIN` (CSRF) | Cambia el rol de un usuario (`ADMIN` o `USER`) |
| `POST /logout` | Autenticado (CSRF) | Cierra la sesión; redirige a `/login?logout` |

## Estructura del proyecto

```text
src/main/java/com/example/demo/
├── DemoApplication.java                 # Punto de entrada Spring Boot
├── controller/
│   ├── AuthController.java              # GET /login, GET / y GET /perfil
│   ├── RegistroController.java          # GET/POST /registro (nuevos usuarios como USER)
│   ├── RegistroForm.java                # Formulario de registro
│   └── AdminController.java             # GET /admin/usuarios y cambio de rol
├── model/
│   ├── Usuario.java                     # Entidad JPA (tabla `usuario`)
│   └── Rol.java                         # Enum ADMIN / USER
├── repository/UsuarioRepository.java    # Acceso a datos (Spring Data JPA)
└── security/
    ├── SecurityConfig.java              # SecurityFilterChain, form login, BCrypt
    └── AppUserDetailsService.java       # Carga usuarios de la BD para Spring Security
src/main/resources/
├── application.properties               # Configuración y conexión a MySQL
├── data.sql                             # Datos iniciales al crear la BD: usuarios, contraseñas (BCrypt) y roles
├── static/css/
│   ├── tokens.css                       # Tokens Hallmark: colores, fuentes y radios
│   ├── base.css                         # Base Hallmark (foco, overflow, movimiento)
│   └── style.css                        # Estilos de login e inicio
└── templates/
    ├── login.html
    ├── registro.html
    ├── index.html
    ├── perfil.html                      # Hoja de usuario
    └── usuarios.html                    # Gestión de usuarios (solo administradores)
src/test/java/com/example/demo/
├── DemoApplicationTests.java
└── SecurityTests.java                   # Login público, / protegido, credenciales válidas/inválidas
```

## Diseño

Bootstrap 5.3 se usa solo como rejilla y utilidades; los colores por defecto
se sustituyen por la identidad propia de la autoescuela (asfalto y
señalización vial). Los tokens están en
[`tokens.css`](src/main/resources/static/css/tokens.css), la base en
[`base.css`](src/main/resources/static/css/base.css) y los estilos de las
vistas en [`style.css`](src/main/resources/static/css/style.css):

| Color | Hex | Uso |
|---|---|---|
| Azul asfalto | `#0E3A4D` | Principal, navbar, panel de marca |
| Azul profundo | `#0A2C3B` | Fondos oscuros |
| Amarillo señal | `#FFB703` | Acento: CTA principal y marca |
| Fondo | `#F4F6F7` | Gris azulado frío |

Tipografía: Archivo (titulares) e Inter (texto), desde Google Fonts. El
login es una pantalla partida (marca a la izquierda, formulario a la
derecha) y la página de inicio usa paneles diferenciados según el área
(Teoría, Prácticas, Examen y Tu sesión), sin datos que el backend no tenga.

El rediseño se hizo con la skill **Hallmark** (instalada en
`.agents/skills/hallmark` mediante `npx skills`), con `sloplint` como
detector de anti-patrones y el detector de **Impeccable** como contraste.
Hallmark dejó su sello en la cabecera de `style.css`; su comprobación sobre
CSS da limpio (`0 FAIL, 0 REFLEX, 0 WARN` en 3 archivos) y las vistas no
muestran hallazgos en el detector de Impeccable en escaneo estático, aunque
la revisión renderizada (`sloplint --url`) aún requiere la aplicación en
marcha con MySQL.

La identidad está fijada en la skill de proyecto
[`.qwen/skills/autoescuela-design/SKILL.md`](.qwen/skills/autoescuela-design/SKILL.md)
para que las vistas futuras la reutilicen.

## Tests

```powershell
.\mvnw.cmd test
```

Ejecutan contra H2 en memoria (sin necesidad de MySQL) y verifican que `/login` es público, que `/` exige autenticación, que el usuario sembrado puede entrar y que una contraseña incorrecta vuelve a `/login?error`, además de que el registro crea un usuario `USER` que puede iniciar sesión, que un usuario normal no accede a `/admin/usuarios` y que un administrador puede cambiar un rol (sin poder degradarse a sí mismo).

## Seguridad

- Contraseñas almacenadas únicamente como hash BCrypt.
- CSRF activado (el formulario de login y de logout lo requieren).
- La sesión se invalida al cerrar sesión y se borra la cookie `JSESSIONID`.
- Las credenciales de MySQL no están fijadas en el código: se leen de `DB_USERNAME` / `DB_PASSWORD`.

## Solución de problemas

- **`Access denied for user 'root'@'localhost'`**: define `DB_USERNAME` / `DB_PASSWORD` con un usuario válido.
- **`Communications link failure`**: MySQL no está en marcha o no escucha en `localhost:3306`.
- **No se ve la página tras el login**: comprueba que el usuario existe en la tabla `usuario` y que la contraseña coincide (hasheada, no en claro).
