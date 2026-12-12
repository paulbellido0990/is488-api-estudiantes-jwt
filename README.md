# API REST de estudiantes

Proyecto académico desarrollado a partir del ZIP inicial. Objetivo: construir una API de estudiantes y proteger sus endpoints con autenticación JWT y autorización por roles.

## Avance 01 — Base del proyecto

- Java 25, Spring Boot 4.2.0 y Maven Wrapper 3.9.11.
- Spring Web MVC, JPA, validación, H2 y OpenAPI 3.2.1.
- H2 en memoria; consola habilitada solamente con el perfil `dev`.
- En este avance todavía no existen entidades, endpoints CRUD ni autenticación JWT.

## Ejecutar en Windows (PowerShell)

```powershell
java -version
.\mvnw.cmd -v
.\mvnw.cmd clean test
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=dev"
```

Con la aplicación iniciada, verificar:

- Swagger: http://localhost:8080/swagger-ui/index.html (sin operaciones propias todavía).
- OpenAPI: http://localhost:8080/v3/api-docs
- H2: http://localhost:8080/h2-console (perfil dev).
  - JDBC URL: `jdbc:h2:mem:estudiantesdb`
  - Usuario: `sa`
  - Contraseña: vacía.

No exponer la consola H2 a redes públicas. El proyecto todavía no tiene seguridad.

## Historial de avances

```powershell
git log --oneline
git status
```

Antes del siguiente commit, configurar tu identidad Git local si aún no lo hiciste:

```powershell
git config user.name "TU NOMBRE"
git config user.email "TU CORREO DE GITHUB"
```

Los primeros commits fueron preparados localmente con una identidad genérica, sin publicación remota. La compilación está pendiente de comprobación en un equipo con JDK 25 y acceso a Maven Central.

## Próximo avance

Crear el modelo de estudiantes y su repositorio dentro del paquete funcional `estudiante`, sin incorporar todavía Spring Security.
