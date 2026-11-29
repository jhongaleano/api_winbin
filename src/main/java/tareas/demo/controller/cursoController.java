package tareas.demo.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tareas.demo.models.Cursos;
import tareas.demo.repository.CursoRepository;
import java.util.Map;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;

@RestController
@RequestMapping("/api/cursos")
@Tag(name = "Cursos", description = "CRUD de cursos académicos y puntos totales acumulados")
public class cursoController {

    private final CursoRepository repositorio;

    public cursoController(CursoRepository repositorio) {
        this.repositorio = repositorio;
    }

    @Operation(
            summary = "Listar cursos",
            description = """
            **Acceso:** público, no requiere token.

            Devuelve todos los cursos con sus puntos totales. Se usa, por ejemplo,
            para mostrar la lista de cursos en el formulario de registro.
            """

    )
    @SecurityRequirements
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista de cursos",
                    content = @Content(examples = @ExampleObject(value = """
                [
                  { "id_curso": 1, "nombreCurso": "10-A", "puntosTotales": 3400 },
                  { "id_curso": 2, "nombreCurso": "10-B", "puntosTotales": 2950 }
                ]
                """)))
    })
    @GetMapping
    public List<Cursos> listar() {
        return repositorio.findAll();
    }

    @Operation(
            summary = "Crear curso",
            description = """
            **Acceso:** `ADMIN`.

            Registra un nuevo curso académico.
            """
    )
    @io.swagger.v3.oas.annotations.parameters.RequestBody(
            required = true,
            content = @Content(examples = @ExampleObject(value = """
            { "nombreCurso": "11-C" }
            """)))
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Curso creado; devuelve el curso con su id"),
            @ApiResponse(responseCode = "400", description = "Falta `nombreCurso`",
                    content = @Content(examples = @ExampleObject(value = """
            { "mensaje": "El campo 'nombreCurso' es obligatorio" }
            """))),
            @ApiResponse(responseCode = "401", description = "Token ausente o expirado", content = @Content),
            @ApiResponse(responseCode = "403", description = "Rol sin permiso", content = @Content),
            @ApiResponse(responseCode = "409", description = "Ya existe un curso con ese nombre",
                    content = @Content(examples = @ExampleObject(value = """
            { "mensaje": "Ya existe un curso con ese nombre" }
            """)))
    })
    @PostMapping
    public ResponseEntity<?> crear(@RequestBody Cursos nuevo) {
        if (nuevo.getNombreCurso() == null || nuevo.getNombreCurso().isBlank()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("mensaje", "El campo 'nombreCurso' es obligatorio"));
        }
        String nombre = nuevo.getNombreCurso().trim();
        if (repositorio.existsByNombreCursoIgnoreCase(nombre)) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("mensaje", "Ya existe un curso con ese nombre"));
        }
        nuevo.setNombreCurso(nombre);
        return ResponseEntity.ok(repositorio.save(nuevo));

    }

    @Operation(
            summary = "Eliminar curso",
            description = """
            **Acceso:** `ADMIN`.

            Elimina definitivamente el curso. La respuesta no tiene cuerpo.

            ⚠️ Si el curso tiene usuarios asociados, la base de datos puede rechazar
            el borrado y la respuesta será 500.
            """
    )
    @ApiResponse(responseCode = "409", description = "El curso tiene usuarios asociados y no se puede eliminar",
            content = @Content(examples = @ExampleObject(value = """
        { "mensaje": "El curso tiene usuarios asociados y no se puede eliminar" }
        """)))
    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminar(
            @Parameter(description = "ID del curso", example = "1")
            @PathVariable Integer id) {
        if (!repositorio.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        try {
            repositorio.deleteById(id);
            repositorio.flush();
            return ResponseEntity.ok().build();
        } catch (DataIntegrityViolationException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("mensaje", "El curso tiene usuarios asociados y no se puede eliminar"));
        }
    }
    @Operation(
            summary = "Actualizar curso",
            description = """
            **Acceso:** `ADMIN`.

            Actualización parcial: solo se modifican los campos enviados
            (`nombreCurso`, `puntosTotales`).

            ⚠️ Cambiar `puntosTotales` a mano altera el ranking de cursos.
            """
    )
    @io.swagger.v3.oas.annotations.parameters.RequestBody(
            content = @Content(examples = @ExampleObject(value = """
            { "nombreCurso": "11-C (jornada tarde)" }
            """)))
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Curso actualizado"),
            @ApiResponse(responseCode = "401", description = "Token ausente o expirado", content = @Content),
            @ApiResponse(responseCode = "403", description = "Rol sin permiso", content = @Content),
            @ApiResponse(responseCode = "404", description = "El curso no existe", content = @Content)
    })

    @PatchMapping("/{id}")
    public ResponseEntity<Cursos> actualizar(
            @Parameter(description = "ID del curso", example = "1")
            @PathVariable Integer id, @RequestBody Cursos cambios) {
        return repositorio.findById(id).map(existente -> {
            if(cambios.getNombreCurso() != null){
            existente.setNombreCurso(cambios.getNombreCurso());
            }
            if(cambios.getPuntosTotales() != null){
            existente.setPuntosTotales(cambios.getPuntosTotales());
            }
            Cursos actualizado = repositorio.save(existente);
            return ResponseEntity.ok(actualizado);
        }).orElse(ResponseEntity.notFound().build());
    }
}
