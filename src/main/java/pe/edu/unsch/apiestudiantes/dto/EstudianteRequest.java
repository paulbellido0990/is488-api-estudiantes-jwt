package pe.edu.unsch.apiestudiantes.dto;

import jakarta.validation.constraints.*;
import pe.edu.unsch.apiestudiantes.domain.SituacionAcademica;

public record EstudianteRequest(

    @NotBlank(message = "El codigo es obligatorio")
    @Size(max = 20)
    String codigo,

    @NotBlank(message = "Los nombres son obligatorios")
    @Size(max = 100)
    String nombres,

    @NotBlank(message = "Los apellidos son obligatorios")
    @Size(max = 100)
    String apellidos,

    @NotBlank(message = "El correo es obligatorio")
    @Email(message = "El correo no es valido")
    @Size(max = 150)
    String correo,

    @NotBlank(message = "La escuela profesional es obligatoria")
    @Size(max = 150)
    String escuelaProfesional,

    @NotNull(message = "El semestre es obligatorio")
    @Min(value = 1, message = "El semestre minimo es 1")
    @Max(value = 12, message = "El semestre maximo es 12")
    Integer semestre,

    @NotNull(message = "La situacion academica es obligatoria")
    SituacionAcademica situacion

) {
}