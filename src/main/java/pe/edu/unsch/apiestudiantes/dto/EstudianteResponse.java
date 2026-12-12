package pe.edu.unsch.apiestudiantes.dto;

import java.time.LocalDateTime;

import pe.edu.unsch.apiestudiantes.domain.Estudiante;
import pe.edu.unsch.apiestudiantes.domain.SituacionAcademica;

public record EstudianteResponse(

    Long id,
    String codigo,
    String nombres,
    String apellidos,
    String correo,
    String escuelaProfesional,
    Integer semestre,
    SituacionAcademica situacion,
    LocalDateTime fechaRegistro

) {

    public static EstudianteResponse desde(Estudiante estudiante) {

        return new EstudianteResponse(
            estudiante.getId(),
            estudiante.getCodigo(),
            estudiante.getNombres(),
            estudiante.getApellidos(),
            estudiante.getCorreo(),
            estudiante.getEscuelaProfesional(),
            estudiante.getSemestre(),
            estudiante.getSituacion(),
            estudiante.getFechaRegistro()
        );
    }
}