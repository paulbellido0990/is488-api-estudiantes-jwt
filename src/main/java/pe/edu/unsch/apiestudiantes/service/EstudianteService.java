package pe.edu.unsch.apiestudiantes.service;

import java.util.List;
import java.util.Locale;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import pe.edu.unsch.apiestudiantes.domain.Estudiante;
import pe.edu.unsch.apiestudiantes.domain.SituacionAcademica;
import pe.edu.unsch.apiestudiantes.dto.EstudianteRequest;
import pe.edu.unsch.apiestudiantes.dto.EstudianteResponse;
import pe.edu.unsch.apiestudiantes.repository.EstudianteRepository;

@Service
@Transactional(readOnly = true)
public class EstudianteService {

    private final EstudianteRepository repository;

    public EstudianteService(EstudianteRepository repository) {
        this.repository = repository;
    }

    // Listar estudiantes
    public List<EstudianteResponse> listar() {
        return repository.findAll()
            .stream()
            .map(EstudianteResponse::desde)
            .toList();
    }

    // Buscar estudiante por ID
    public EstudianteResponse buscarPorId(Long id) {
        return EstudianteResponse.desde(obtenerEstudiante(id));
    }

    // Buscar estudiante por codigo
    public EstudianteResponse buscarPorCodigo(String codigo) {
        return repository.findByCodigo(
                codigo.strip().toUpperCase(Locale.ROOT))
            .map(EstudianteResponse::desde)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Estudiante no encontrado"
            ));
    }

    // Registrar estudiante
    @Transactional
    public EstudianteResponse registrar(EstudianteRequest request) {

        String codigo = normalizarCodigo(request.codigo());
        String correo = normalizarCorreo(request.correo());

        if (repository.existsByCodigo(codigo)) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "El codigo universitario ya existe"
            );
        }

        if (repository.existsByCorreoIgnoreCase(correo)) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "El correo electronico ya existe"
            );
        }

        Estudiante estudiante = new Estudiante();

        asignarDatos(estudiante, request);

        return EstudianteResponse.desde(
            repository.save(estudiante)
        );
    }

    // Actualizar estudiante
    @Transactional
    public EstudianteResponse actualizar(
            Long id, EstudianteRequest request) {

        Estudiante estudiante = obtenerEstudiante(id);

        String codigo = normalizarCodigo(request.codigo());
        String correo = normalizarCorreo(request.correo());

        if (repository.existsByCodigoAndIdNot(codigo, id)) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "El codigo pertenece a otro estudiante"
            );
        }

        if (repository.existsByCorreoIgnoreCaseAndIdNot(correo, id)) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "El correo pertenece a otro estudiante"
            );
        }

        asignarDatos(estudiante, request);

        return EstudianteResponse.desde(
            repository.save(estudiante)
        );
    }

    // Eliminar estudiante
    @Transactional
    public void eliminar(Long id) {
        Estudiante estudiante = obtenerEstudiante(id);
        repository.delete(estudiante);
    }

    // Filtrar por escuela profesional
    public List<EstudianteResponse> buscarPorEscuela(
            String escuela) {

        return repository
            .findByEscuelaProfesionalIgnoreCase(escuela.strip())
            .stream()
            .map(EstudianteResponse::desde)
            .toList();
    }

    // Filtrar por situacion academica
    public List<EstudianteResponse> buscarPorSituacion(
            SituacionAcademica situacion) {

        return repository.findBySituacion(situacion)
            .stream()
            .map(EstudianteResponse::desde)
            .toList();
    }

    // Buscar por apellidos
    public List<EstudianteResponse> buscarPorApellidos(
            String apellidos) {

        return repository
            .findByApellidosContainingIgnoreCase(apellidos.strip())
            .stream()
            .map(EstudianteResponse::desde)
            .toList();
    }

    // Metodo auxiliar para obtener un estudiante
    private Estudiante obtenerEstudiante(Long id) {
        return repository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Estudiante no encontrado con ID: " + id
            ));
    }

    // Asignar datos del DTO a la entidad
    private void asignarDatos(
            Estudiante estudiante,
            EstudianteRequest request) {

        estudiante.setCodigo(
            normalizarCodigo(request.codigo()));

        estudiante.setNombres(request.nombres().strip());
        estudiante.setApellidos(request.apellidos().strip());

        estudiante.setCorreo(
            normalizarCorreo(request.correo()));

        estudiante.setEscuelaProfesional(
            request.escuelaProfesional().strip());

        estudiante.setSemestre(request.semestre());
        estudiante.setSituacion(request.situacion());
    }

    private String normalizarCodigo(String codigo) {
        return codigo.strip().toUpperCase(Locale.ROOT);
    }

    private String normalizarCorreo(String correo) {
        return correo.strip().toLowerCase(Locale.ROOT);
    }
}