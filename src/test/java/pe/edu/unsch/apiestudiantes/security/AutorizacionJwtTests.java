package pe.edu.unsch.apiestudiantes.security;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Instant;
import java.util.List;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;

import pe.edu.unsch.apiestudiantes.config.JwtConfig;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest(
    webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
    properties = {
        "spring.datasource.url=jdbc:h2:mem:autorizaciontest",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.h2.console.enabled=false"
    }
)
class AutorizacionJwtTests {

    @LocalServerPort
    private int puerto;

    @Autowired
    private JwtEncoder encoder;

    private final HttpClient cliente =
        HttpClient.newHttpClient();

    private static final String ESTUDIANTE_JSON = """
        {
          "codigo": "TEST2026",
          "nombres": "Estudiante",
          "apellidos": "De Prueba",
          "correo": "prueba@example.com",
          "escuelaProfesional": "Ingenieria de Sistemas",
          "semestre": 5,
          "situacion": "REGULAR"
        }
        """;

    // PRUEBA 1: Acceso sin token
    @Test
    void rechazarSolicitudSinToken() throws Exception {

        var respuesta = enviar(
            "GET", "/api/estudiantes", null, null
        );

        assertEquals(401, respuesta.statusCode());
    }

    // PRUEBA 2: Administrador puede consultar
    @Test
    void administradorPuedeConsultar() throws Exception {

        String token = generarToken("ADMIN", 1800);

        var respuesta = enviar(
            "GET", "/api/estudiantes", token, null
        );

        assertEquals(200, respuesta.statusCode());
    }

    // PRUEBA 3: Lector puede consultar
    @Test
    void lectorPuedeConsultar() throws Exception {

        String token = generarToken("USER", 1800);

        var respuesta = enviar(
            "GET", "/api/estudiantes", token, null
        );

        assertEquals(200, respuesta.statusCode());
    }

    // PRUEBA 4: Lector no puede registrar
    @Test
    void lectorNoPuedeRegistrar() throws Exception {

        String token = generarToken("USER", 1800);

        var respuesta = enviar(
            "POST", "/api/estudiantes",
            token, ESTUDIANTE_JSON
        );

        assertEquals(403, respuesta.statusCode());
    }

    // PRUEBA 5: Lector no puede actualizar
    @Test
    void lectorNoPuedeActualizar() throws Exception {

        String token = generarToken("USER", 1800);

        var respuesta = enviar(
            "PUT", "/api/estudiantes/1",
            token, ESTUDIANTE_JSON
        );

        assertEquals(403, respuesta.statusCode());
    }

    // PRUEBA 6: Lector no puede eliminar
    @Test
    void lectorNoPuedeEliminar() throws Exception {

        String token = generarToken("USER", 1800);

        var respuesta = enviar(
            "DELETE", "/api/estudiantes/1",
            token, null
        );

        assertEquals(403, respuesta.statusCode());
    }

    // PRUEBA 7: Token alterado
    @Test
    void rechazarTokenAlterado() throws Exception {

        String token = generarToken("ADMIN", 1800);

        String[] partes = token.split("\\.");

        String firma = partes[2];

        String firmaAlterada =
            (firma.startsWith("A") ? "B" : "A")
            + firma.substring(1);

        String tokenAlterado =
            partes[0] + "." +
            partes[1] + "." +
            firmaAlterada;

        var respuesta = enviar(
            "GET", "/api/estudiantes",
            tokenAlterado, null
        );

        assertEquals(401, respuesta.statusCode());
    }

    // PRUEBA 8: Token expirado
    @Test
    void rechazarTokenExpirado() throws Exception {

        String token = generarToken("ADMIN", -120);

        var respuesta = enviar(
            "GET", "/api/estudiantes", token, null
        );

        assertEquals(401, respuesta.statusCode());
    }

    // PRUEBA 9: Administrador puede modificar datos
    @Test
    void administradorPuedeGestionarEstudiantes()
            throws Exception {

        String token = generarToken("ADMIN", 1800);

        var registro = enviar(
            "POST", "/api/estudiantes",
            token, ESTUDIANTE_JSON
        );

        assertEquals(201, registro.statusCode());

        String ubicacion = registro.headers()
            .firstValue("Location")
            .orElseThrow();

        String ruta = URI.create(ubicacion).getPath();

        var actualizacion = enviar(
            "PUT", ruta, token, ESTUDIANTE_JSON
        );

        assertEquals(200, actualizacion.statusCode());

        var eliminacion = enviar(
            "DELETE", ruta, token, null
        );

        assertEquals(204, eliminacion.statusCode());
    }

    // Generar tokens exclusivos para las pruebas
    private String generarToken(
            String rol, long duracion) {

        Instant ahora = Instant.now();

        JwtClaimsSet claims = JwtClaimsSet.builder()
            .issuer(JwtConfig.EMISOR)
            .subject("usuario-prueba")
            .issuedAt(ahora.minusSeconds(600))
            .expiresAt(ahora.plusSeconds(duracion))
            .claim("roles", List.of(rol))
            .build();

        JwsHeader header = JwsHeader
            .with(MacAlgorithm.HS256)
            .build();

        return encoder.encode(
            JwtEncoderParameters.from(header, claims)
        ).getTokenValue();
    }

    // Enviar peticiones HTTP a la API de prueba
    private HttpResponse<String> enviar(
            String metodo,
            String ruta,
            String token,
            String json) throws Exception {

        HttpRequest.Builder solicitud =
            HttpRequest.newBuilder()
                .uri(URI.create(
                    "http://127.0.0.1:" + puerto + ruta
                ));

        if (token != null) {
            solicitud.header(
                "Authorization", "Bearer " + token
            );
        }

        if (json != null) {

            solicitud.header(
                "Content-Type", "application/json"
            );

            solicitud.method(
                metodo,
                HttpRequest.BodyPublishers.ofString(json)
            );

        } else {

            solicitud.method(
                metodo,
                HttpRequest.BodyPublishers.noBody()
            );
        }

        return cliente.send(
            solicitud.build(),
            HttpResponse.BodyHandlers.ofString()
        );
    }
}