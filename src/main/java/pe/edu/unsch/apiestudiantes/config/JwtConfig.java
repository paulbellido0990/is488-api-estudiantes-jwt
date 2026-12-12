package pe.edu.unsch.apiestudiantes.config;

import java.security.SecureRandom;
import java.util.Base64;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;

import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;

import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;

@Configuration
public class JwtConfig {

    public static final String EMISOR =
        "api-estudiantes-unsch";

    @Bean
    public SecretKey jwtSecretKey(
            @Value("${ESTUDIANTES_JWT_SECRET:}")
            String secreto) {

        byte[] clave;

        if (secreto.isBlank()) {
            clave = new byte[32];
            new SecureRandom().nextBytes(clave);
        } else {
            clave = Base64.getDecoder().decode(secreto);
        }

        if (clave.length < 32) {
            throw new IllegalArgumentException(
                "La clave JWT debe tener al menos 256 bits"
            );
        }

        return new SecretKeySpec(
            clave,
            "HmacSHA256"
        );
    }

    @Bean
    public JwtEncoder jwtEncoder(SecretKey clave) {

        return NimbusJwtEncoder
            .withSecretKey(clave)
            .algorithm(MacAlgorithm.HS256)
            .build();
    }

    @Bean
    public JwtDecoder jwtDecoder(SecretKey clave) {

        NimbusJwtDecoder decoder = NimbusJwtDecoder
            .withSecretKey(clave)
            .macAlgorithm(MacAlgorithm.HS256)
            .build();

        decoder.setJwtValidator(
            JwtValidators.createDefaultWithIssuer(EMISOR)
        );

        return decoder;
    }

    @Bean
    public AuthenticationManager authenticationManager(
            UserDetailsService usuarios,
            PasswordEncoder encoder) {

        DaoAuthenticationProvider provider =
            new DaoAuthenticationProvider(usuarios);

        provider.setPasswordEncoder(encoder);

        return new ProviderManager(provider);
    }
}