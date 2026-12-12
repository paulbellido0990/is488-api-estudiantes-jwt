package pe.edu.unsch.apiestudiantes.dto;

import jakarta.validation.constraints.NotBlank;

public record CredencialesRequest(

    @NotBlank(message = "El usuario es obligatorio")
    String usuario,

    @NotBlank(message = "La contrasena es obligatoria")
    String password

) {
}