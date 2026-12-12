package pe.edu.unsch.apiestudiantes.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import org.springframework.security.provisioning.InMemoryUserDetailsManager;

@Configuration
public class UsuariosConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public UserDetailsService userDetailsService(
            PasswordEncoder encoder,
            @Value("${ESTUDIANTES_ADMIN_PASSWORD:${random.uuid}}")
            String adminPassword,
            @Value("${ESTUDIANTES_USER_PASSWORD:${random.uuid}}")
            String userPassword) {

        UserDetails administrador = User.builder()
            .username("administrador")
            .password(encoder.encode(adminPassword))
            .roles("ADMIN")
            .build();

        UserDetails lector = User.builder()
            .username("lector")
            .password(encoder.encode(userPassword))
            .roles("USER")
            .build();

        return new InMemoryUserDetailsManager(
            administrador,
            lector
        );
    }
}