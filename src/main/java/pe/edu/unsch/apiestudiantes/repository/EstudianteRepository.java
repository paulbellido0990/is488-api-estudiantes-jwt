package pe.edu.unsch.apiestudiantes.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import pe.edu.unsch.apiestudiantes.domain.Estudiante;
import pe.edu.unsch.apiestudiantes.domain.SituacionAcademica;

import java.util.List;
import java.util.Optional;

@Repository
public interface EstudianteRepository
        extends JpaRepository<Estudiante, Long> {

    Optional<Estudiante> findByCodigo(String codigo);

    boolean existsByCodigo(String codigo);

    boolean existsByCorreoIgnoreCase(String correo);

    boolean existsByCodigoAndIdNot(
        String codigo, Long id);

    boolean existsByCorreoIgnoreCaseAndIdNot(
        String correo, Long id);

    List<Estudiante> findByEscuelaProfesionalIgnoreCase(
        String escuelaProfesional);

    List<Estudiante> findBySituacion(
        SituacionAcademica situacion);

    List<Estudiante> findByApellidosContainingIgnoreCase(
        String apellidos);
}