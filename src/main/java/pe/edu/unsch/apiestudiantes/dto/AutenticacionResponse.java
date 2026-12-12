package pe.edu.unsch.apiestudiantes.dto;

import java.util.List;

public record AutenticacionResponse(

    String accessToken,
    String tokenType,
    long expiresIn,
    String usuario,
    List<String> roles

) {
}