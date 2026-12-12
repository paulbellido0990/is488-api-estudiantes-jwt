package pe.edu.unsch.apiestudiantes.controller;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.CacheControl;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;

import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import pe.edu.unsch.apiestudiantes.dto.CredencialesRequest;
import pe.edu.unsch.apiestudiantes.dto.AutenticacionResponse;
import pe.edu.unsch.apiestudiantes.security.JwtService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/auth")
@Tag(
    name = "Autenticacion",
    description = "Inicio de sesion mediante JWT"
)
public class AutenticacionController {

    private final AuthenticationManager manager;
    private final JwtService jwtService;

    public AutenticacionController(
            AuthenticationManager manager,
            JwtService jwtService) {

        this.manager = manager;
        this.jwtService = jwtService;
    }

    @PostMapping("/login")
    @Operation(summary = "Iniciar sesion y obtener token JWT")
    public ResponseEntity<AutenticacionResponse> login(
            @Valid @RequestBody CredencialesRequest request) {

        try {

            Authentication authentication =
                manager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                        request.usuario(),
                        request.password()
                    )
                );

            AutenticacionResponse respuesta =
                jwtService.generarToken(authentication);

            return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(respuesta);

        } catch (AuthenticationException e) {

            throw new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "Usuario o contrasena incorrectos"
            );
        }
    }
}