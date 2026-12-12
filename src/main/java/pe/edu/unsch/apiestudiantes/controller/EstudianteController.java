package pe.edu.unsch.apiestudiantes.controller;

import java.util.List;
import java.net.URI;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import pe.edu.unsch.apiestudiantes.domain.SituacionAcademica;
import pe.edu.unsch.apiestudiantes.dto.EstudianteRequest;
import pe.edu.unsch.apiestudiantes.dto.EstudianteResponse;
import pe.edu.unsch.apiestudiantes.service.EstudianteService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@io.swagger.v3.oas.annotations.security.SecurityRequirement(
    name = "bearerAuth"
)
@RestController
@RequestMapping("/api/estudiantes")
@Tag(
    name = "Gestion academica",
    description = "Operaciones de gestion de estudiantes"
)
public class EstudianteController {

    private final EstudianteService service;

    public EstudianteController(EstudianteService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Listar todos los estudiantes")
    public ResponseEntity<List<EstudianteResponse>> listar() {

        return ResponseEntity.ok(service.listar());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consultar estudiante por ID")
    public ResponseEntity<EstudianteResponse> buscarPorId(
            @PathVariable Long id) {

        return ResponseEntity.ok(service.buscarPorId(id));
    }

    @GetMapping("/codigo/{codigo}")
    @Operation(summary = "Consultar por codigo universitario")
    public ResponseEntity<EstudianteResponse> buscarPorCodigo(
            @PathVariable String codigo) {

        return ResponseEntity.ok(
            service.buscarPorCodigo(codigo)
        );
    }

    @PostMapping
    @Operation(summary = "Registrar un nuevo estudiante")
    public ResponseEntity<EstudianteResponse> registrar(
            @Valid @RequestBody EstudianteRequest request) {

        EstudianteResponse estudiante =
            service.registrar(request);

        URI ubicacion = URI.create(
            "/api/estudiantes/" + estudiante.id()
        );

        return ResponseEntity
            .created(ubicacion)
            .body(estudiante);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar datos del estudiante")
    public ResponseEntity<EstudianteResponse> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody EstudianteRequest request) {

        return ResponseEntity.ok(
            service.actualizar(id, request)
        );
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar un estudiante")
    public ResponseEntity<Void> eliminar(
            @PathVariable Long id) {

        service.eliminar(id);

        return ResponseEntity.noContent().build();
    }

    @GetMapping("/filtros/escuela")
    @Operation(summary = "Filtrar por escuela profesional")
    public ResponseEntity<List<EstudianteResponse>>
            buscarPorEscuela(@RequestParam String escuela) {

        return ResponseEntity.ok(
            service.buscarPorEscuela(escuela)
        );
    }

    @GetMapping("/filtros/situacion")
    @Operation(summary = "Filtrar por situacion academica")
    public ResponseEntity<List<EstudianteResponse>>
            buscarPorSituacion(
                @RequestParam SituacionAcademica situacion) {

        return ResponseEntity.ok(
            service.buscarPorSituacion(situacion)
        );
    }

    @GetMapping("/filtros/apellidos")
    @Operation(summary = "Buscar estudiantes por apellidos")
    public ResponseEntity<List<EstudianteResponse>>
            buscarPorApellidos(@RequestParam String apellidos) {

        return ResponseEntity.ok(
            service.buscarPorApellidos(apellidos)
        );
    }
}