package pe.edu.unsch.apiestudiantes.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "estudiantes")
public class Estudiante {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Size(max = 20)
    @Column(nullable = false, unique = true, length = 20)
    private String codigo;

    @NotBlank
    @Size(max = 100)
    @Column(nullable = false, length = 100)
    private String nombres;

    @NotBlank
    @Size(max = 100)
    @Column(nullable = false, length = 100)
    private String apellidos;

    @NotBlank
    @Email
    @Size(max = 150)
    @Column(nullable = false, unique = true, length = 150)
    private String correo;

    @NotBlank
    @Size(max = 150)
    @Column(nullable = false, length = 150)
    private String escuelaProfesional;

    @NotNull
    @Min(1)
    @Max(12)
    @Column(nullable = false)
    private Integer semestre;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private SituacionAcademica situacion =
            SituacionAcademica.REGULAR;

    @Column(nullable = false, updatable = false)
    private LocalDateTime fechaRegistro;

    public Estudiante() {
    }

    @PrePersist
    public void asignarFechaRegistro() {
        if (fechaRegistro == null) {
            fechaRegistro = LocalDateTime.now();
        }
    }

    public Long getId() {
        return id;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public String getNombres() {
        return nombres;
    }

    public void setNombres(String nombres) {
        this.nombres = nombres;
    }

    public String getApellidos() {
        return apellidos;
    }

    public void setApellidos(String apellidos) {
        this.apellidos = apellidos;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public String getEscuelaProfesional() {
        return escuelaProfesional;
    }

    public void setEscuelaProfesional(String escuelaProfesional) {
        this.escuelaProfesional = escuelaProfesional;
    }

    public Integer getSemestre() {
        return semestre;
    }

    public void setSemestre(Integer semestre) {
        this.semestre = semestre;
    }

    public SituacionAcademica getSituacion() {
        return situacion;
    }

    public void setSituacion(SituacionAcademica situacion) {
        this.situacion = situacion;
    }

    public LocalDateTime getFechaRegistro() {
        return fechaRegistro;
    }
}