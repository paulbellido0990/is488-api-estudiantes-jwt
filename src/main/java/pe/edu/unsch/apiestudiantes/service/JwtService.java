package pe.edu.unsch.apiestudiantes.security;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;

import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;

import pe.edu.unsch.apiestudiantes.config.JwtConfig;
import pe.edu.unsch.apiestudiantes.dto.AutenticacionResponse;

@Service
public class JwtService {

    private static final long DURACION = 1800;

    private final JwtEncoder encoder;

    public JwtService(JwtEncoder encoder) {
        this.encoder = encoder;
    }

    public AutenticacionResponse generarToken(
            Authentication authentication) {

        Instant ahora = Instant.now();

        List<String> roles = authentication
            .getAuthorities()
            .stream()
            .map(GrantedAuthority::getAuthority)
            .map(rol -> rol.replaceFirst("^ROLE_", ""))
            .toList();

        JwtClaimsSet claims = JwtClaimsSet.builder()
            .issuer(JwtConfig.EMISOR)
            .subject(authentication.getName())
            .issuedAt(ahora)
            .expiresAt(ahora.plusSeconds(DURACION))
            .id(UUID.randomUUID().toString())
            .claim("roles", roles)
            .build();

        JwsHeader header = JwsHeader
            .with(MacAlgorithm.HS256)
            .build();

        String token = encoder.encode(
            JwtEncoderParameters.from(header, claims)
        ).getTokenValue();

        return new AutenticacionResponse(
            token,
            "Bearer",
            DURACION,
            authentication.getName(),
            roles
        );
    }
}