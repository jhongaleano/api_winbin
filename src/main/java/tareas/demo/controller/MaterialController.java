package tareas.demo.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tareas.demo.models.Material;
import tareas.demo.repository.MaterialRepository;
import java.util.Map;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;

@RestController
@RequestMapping("/api/materiales")
@Tag(name = "Materiales",
        description = "Tipos de material reciclable (plástico, carton)")
public class MaterialController {

    private final MaterialRepository repositorio;

    public MaterialController(MaterialRepository repository) {
        this.repositorio = repository;
    }

    @Operation(
            summary = "Listar materiales",
            description = """
            **Acceso:** `ESTUDIANTE` o `ADMIN`.

            Devuelve todos los materiales reciclables registrados.
            """
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista de materiales"),
            @ApiResponse(responseCode = "401", description = "Token ausente o expirado", content = @Content),
            @ApiResponse(responseCode = "403", description = "Rol sin permiso (por ejemplo `PUENTE`)", content = @Content)
    })
    @GetMapping
    public List<Material> listar() {
        return repositorio.findAll();
    }
    @Operation(
            summary = "Crear material",
            description = """
            **Acceso:** `ADMIN`.

            Registra un nuevo tipo de material reciclable.
            """
    )
    @io.swagger.v3.oas.annotations.parameters.RequestBody(
            required = true,
            content = @Content(examples = @ExampleObject(value = """
            { "nombreMaterial": "Vidrio" }
            """)))
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Material creado; devuelve el material con su id"),
            @ApiResponse(responseCode = "400", description = "Falta `nombreMaterial`",
                    content = @Content(examples = @ExampleObject(value = """
            { "mensaje": "El campo 'nombreMaterial' es obligatorio" }
            """))),
            @ApiResponse(responseCode = "401", description = "Token ausente o expirado", content = @Content),
            @ApiResponse(responseCode = "403", description = "Rol sin permiso", content = @Content),
            @ApiResponse(responseCode = "409", description = "Ya existe un material con ese nombre",
                    content = @Content(examples = @ExampleObject(value = """
            { "mensaje": "Ya existe un material con ese nombre" }
            """)))
    })
    @PostMapping
    public ResponseEntity<?> crear(@RequestBody Material nuevo) {
        if (nuevo.getNombreMaterial() == null || nuevo.getNombreMaterial().isBlank()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("mensaje", "El campo 'nombreMaterial' es obligatorio"));
        }
        String nombre = nuevo.getNombreMaterial().trim();
        if (repositorio.existsByNombreMaterialIgnoreCase(nombre)) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("mensaje", "Ya existe un material con ese nombre"));
        }
        nuevo.setNombreMaterial(nombre);
        return ResponseEntity.ok(repositorio.save(nuevo));

    }

    @Operation(
            summary = "Eliminar material",
            description = """
            **Acceso:** `ADMIN`.

            Elimina definitivamente el material. La respuesta no tiene cuerpo.

            ⚠️ Si el material ya está asociado a registros de IA, la base de datos puede
            rechazar el borrado y la respuesta será 500.
            """
    )
    @ApiResponse(responseCode = "409", description = "El material está en uso y no se puede eliminar",
            content = @Content(examples = @ExampleObject(value = """
        { "mensaje": "El material está en uso y no se puede eliminar" }
        """)))
    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminar(
            @Parameter(description = "ID del material", example = "1")
            @PathVariable Integer id) {
        if (!repositorio.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        try {
            repositorio.deleteById(id);
            return ResponseEntity.ok().build();
        } catch (DataIntegrityViolationException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("mensaje", "El material está en uso y no se puede eliminar"));
        }
    }
    @Operation(
            summary = "Actualizar material",
            description = """
            **Acceso:** `ADMIN`.

            Actualización parcial: solo se modifica `nombreMaterial`; cualquier otro campo se ignora.
            """
    )
    @io.swagger.v3.oas.annotations.parameters.RequestBody(
            content = @Content(examples = @ExampleObject(value = """
            { "nombreMaterial": "Vidrio transparente" }
            """)))
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Material actualizado"),
            @ApiResponse(responseCode = "401", description = "Token ausente o expirado", content = @Content),
            @ApiResponse(responseCode = "403", description = "Rol sin permiso", content = @Content),
            @ApiResponse(responseCode = "404", description = "El material no existe", content = @Content)
    })

    @PatchMapping("/{id}")
    public ResponseEntity<Material> actualizar(
            @Parameter(description = "ID del material", example = "1")
            @PathVariable Integer id, @RequestBody Material cambios) {
        return repositorio.findById(id).map(existente -> {
            if(cambios.getNombreMaterial() != null){
                existente.setNombreMaterial(cambios.getNombreMaterial());
            }
            Material actualizado = repositorio.save(existente);
            return ResponseEntity.ok(actualizado);
        }).orElse(ResponseEntity.notFound().build());
    }
}
