# API de gestión académica — UNSCH

API REST de estudiantes desarrollada para el laboratorio IS488. Incluye persistencia JPA/H2, validación, autenticación JWT y autorización por roles.

## Tecnologías

- Java 25, Spring Boot 4.2.0 y Maven Wrapper.
- Spring Web MVC, Spring Data JPA, Bean Validation y H2 en memoria.
- Spring Security, BCrypt, OAuth2 Resource Server y JWT HS256.
- Swagger/OpenAPI (springdoc 3.2.1), JUnit y Postman.

## Ejecución local (Windows PowerShell)

Desde la raíz del proyecto, define las contraseñas de demostración en la misma terminal. No las guardes en Git.

```powershell
$env:ESTUDIANTES_ADMIN_PASSWORD = "<contraseña de administrador>"
$env:ESTUDIANTES_USER_PASSWORD = "<contraseña de lector>"
.\mvnw.cmd clean test
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=dev"
```

Swagger: http://localhost:8080/swagger-ui/index.html

La base de datos es temporal y la consola H2 permanece deshabilitada. El perfil dev limita el servicio al equipo local. Sin `ESTUDIANTES_JWT_SECRET`, la clave de firma es aleatoria y se renueva al reiniciar. Si se configura, debe contener una clave aleatoria de al menos 32 bytes codificada en Base64. Los tokens tienen una duración de 1800 segundos; no incluyen contraseñas. El laboratorio no configura HTTPS ni almacenamiento persistente de usuarios; no está preparado para producción.

## Autenticación

Enviar `POST /api/auth/login` con JSON:

```json
{"usuario":"administrador","password":"<contraseña de administrador>"}
```

La respuesta contiene `accessToken`, `tokenType`, `expiresIn`, `usuario` y `roles`. Enviar el token como `Authorization: Bearer <token>` en cada operación protegida. En Swagger, pulsar Authorize y pegar solo el token.

Usuarios de demostración: `administrador` (ADMIN) y `lector` (USER). Ambos se gestionan en memoria con contraseñas BCrypt configuradas por entorno.

## Endpoints

| Método | Ruta | Permiso |
|---|---|---|
| POST | `/api/auth/login` | Público |
| GET | `/api/estudiantes` | ADMIN / USER |
| GET | `/api/estudiantes/{id}` | ADMIN / USER |
| GET | `/api/estudiantes/codigo/{codigo}` | ADMIN / USER |
| GET | `/api/estudiantes/filtros/escuela?escuela=...` | ADMIN / USER |
| GET | `/api/estudiantes/filtros/situacion?situacion=REGULAR` | ADMIN / USER |
| GET | `/api/estudiantes/filtros/apellidos?apellidos=...` | ADMIN / USER |
| POST | `/api/estudiantes` | ADMIN |
| PUT | `/api/estudiantes/{id}` | ADMIN |
| DELETE | `/api/estudiantes/{id}` | ADMIN |

## Pruebas

Ejecutar ` .\mvnw.cmd clean test ` para las pruebas de integración. Los casos de autorización incluyen falta de token, token alterado y expirado, permisos de lectura y escritura, y operaciones de administrador.

### Postman

1. Importar `postman/Gestion_Academica_JWT.postman_collection.json` en la aplicación de escritorio de Postman.
2. En Variables de la colección, configurar únicamente valores locales para `adminPassword` y `lectorPassword`, con las contraseñas usadas al iniciar Spring Boot. Mantener `baseUrl` en `http://localhost:8080`.
3. Abrir Run collection, seleccionar las 15 solicitudes en su orden original y una iteración. Ejecutar localmente. No activar la persistencia de valores del runner ni compartir secretos.
4. Los scripts guardan los tokens y el ID para las solicitudes siguientes. El caso 14 elimina únicamente el registro de prueba y el caso 15 verifica su ausencia. Si el recorrido se interrumpe, limpiar las variables de token y, si procede, eliminar el registro de prueba con el administrador.
5. Guardar evidencia de resultados sin exponer tokens ni contraseñas. No sustituir el JSON versionado por una exportación que contenga valores privados.

Resultados esperados: 200 para consultas y login válidos, 201 para registro, 204 para eliminación, 401 para autenticación inválida, 403 para escritura con USER y 404 para consulta del registro eliminado.

## Organización

`domain` (entidades), `repository` (JPA), `dto` (entrada/salida), `service` (negocio), `controller` (REST), `config` (seguridad y OpenAPI), `security` (usuarios y tokens). Las pruebas se ubican en `src/test/java`.

## Referencias

- https://docs.spring.io/spring-security/reference/servlet/oauth2/resource-server/jwt.html
- https://learning.postman.com/docs/use/send-requests/variables/variables
- https://learning.postman.com/docs/getting-started/importing-and-exporting/importing-data
