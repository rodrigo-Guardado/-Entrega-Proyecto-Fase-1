# Sistema Bancario Académico — Fase 3 Web

Aplicación web académica construida a partir del sistema Desktop de Fase 2. Usa Java 17, Maven, HTML/JSP, Servlets, JavaBeans, JDBC, MySQL y Apache Tomcat 9. Conserva los módulos Desktop en el código y agrega acceso web con roles Administrador, Cajero y Cliente.

## Requisitos

- JDK 17 o superior
- MySQL 8.0 o compatible
- Apache Tomcat 9.0 (Servlet API `javax`)
- Maven Wrapper incluido (`mvnw.cmd`)

## Preparar la base existente de Fase 2

La base esperada es `sistema_bancario_poo901`. Como ya tienes el esquema Fase 2, ejecuta una sola vez `database/fase3_usuarios_migracion.sql` en MySQL Workbench. La migración agrega la cuenta bloqueada de demostración si falta y crea la tabla `usuarios` con cuentas iniciales. No reemplaza clientes, cuentas o transacciones que ya existan.

Para una instalación desde cero, ejecuta primero `database/sistema_bancario_poo901_fase3_completo.sql`; luego ejecuta `database/fase3_usuarios_migracion.sql`.

## Cuentas de demostración

| Rol | Usuario | Contraseña inicial |
|---|---|---|
| Administrador | `admin` | `Admin2026!` |
| Cajero | `cajero` | `Cajero2026!` |
| Cliente (Carlos Hernández) | `carlos` | `Cliente2026!` |

Son credenciales académicas de demostración. Cambia o elimina estas cuentas antes de cualquier uso fuera del entorno de clase. Las contraseñas se guardan como hashes PBKDF2-HMAC-SHA256, no como texto plano.

## Configurar la conexión JDBC

Por defecto la aplicación usa `jdbc:mysql://localhost:3306/sistema_bancario_poo901`, usuario `root` y contraseña vacía, según la configuración local indicada para el proyecto. Se recomienda definir variables de entorno antes de iniciar Tomcat:

- `BANCOS_DB_URL`
- `BANCOS_DB_USER`
- `BANCOS_DB_PASSWORD`

No guardes contraseñas reales en el repositorio.

## Construir y desplegar

Desde esta carpeta del proyecto:

```powershell
.\mvnw.cmd clean package
```

Copia `target/SistemaBancarioWeb.war` a `apache-tomcat-9/webapps/`, inicia Tomcat y abre:

```text
http://localhost:8080/SistemaBancarioWeb/
```

Si cambias el nombre final del WAR, la ruta contextual también cambiará. Los mensajes de aplicación se registran con Log4J 2 en `logs/sistema_bancario.log` respecto al directorio de ejecución de Tomcat.

## Funcionalidades web

- Inicio/cierre de sesión y control de sesión con timeout.
- Acceso por rol: Administrador registra clientes con su primera cuenta y acceso web, y consulta clientes, cuentas y reportes; Cajero realiza operaciones y consulta reportes; Cliente consulta sus cuentas y movimientos y realiza operaciones con control de propiedad de cuenta.
- Depósitos, retiros y transferencias mediante el `TransaccionService` y DAO existentes.
- Consulta de movimientos por ID e historial.
- Reportes de cuentas activas, cuentas bloqueadas, clientes, historial, movimientos por cuenta y totales por tipo.
- Formularios JSP con validación del servidor, tokens CSRF y páginas protegidas por filtro.

## Estructura relevante

- `src/main/java/web`: Servlets web.
- `src/main/java/seguridad`: filtro de autenticación, CSRF y hash de claves.
- `src/main/java/dao/RegistroClienteDAO.java`: alta atómica de cliente, primera cuenta y usuario web.
- `src/main/java/modelo/Usuario.java`: JavaBean de sesión.
- `src/main/webapp/WEB-INF/vistas`: páginas JSP no accesibles directamente.
- `src/main/webapp/assets`: estilos.
- `database`: esquema completo y migración de Fase 3.
- `database/verificacion_fase3.sql`: consultas de solo lectura para revisar tablas y datos requeridos.
- `documentacion`: documento técnico, defensa, informe de verificación local, UML y casos de prueba de Fase 2 y Fase 3.

## Notas de seguridad académica

Las claves usan PBKDF2 y se regeneran las sesiones al iniciar sesión. Las acciones web protegidas requieren sesión; los permisos de cliente verifican que la cuenta de origen pertenezca al usuario. Para un despliegue público se necesitaría HTTPS, políticas de contraseñas y revisión adicional de seguridad.
