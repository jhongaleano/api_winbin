package tareas.demo.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import java.util.List;
import org.springframework.web.bind.annotation.*;
import tareas.demo.config.OpenApiConstants;
import tareas.demo.models.CategoriaPuntaje;
import tareas.demo.repository.CategoriaPuntajeRepository;

@RestController
@RequestMapping("/api/CategoriaPuntaje")
@Tag(name = "Categorías de puntaje", description = "Gestión de puntos otorgados según material y tamaño: pequeño, mediano o grande")
public class CategoriaPuntajeController {

    private final CategoriaPuntajeRepository repositorio;

    public CategoriaPuntajeController(CategoriaPuntajeRepository repositorio) {
        this.repositorio = repositorio;
    }

    @Operation(
            summary = "Listar categorías de puntaje",
            description = """
            **Acceso:** `ESTUDIANTE` o `ADMIN`.

            Devuelve todas las reglas de puntaje configuradas según el material y su tamaño.
            """
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista de categorías de puntaje"),
            @ApiResponse(responseCode = "401", description = "Token ausente o expirado", content = @Content),
            @ApiResponse(responseCode = "403", description = "Rol sin permiso (por ejemplo `PUENTE`)", content = @Content)
    })
    @GetMapping
    public List<CategoriaPuntaje> listar() {
        return repositorio.findAll();
    }

    @Operation(
            summary = "Crear categoría de puntaje",
            description = """
            **Acceso:** `ADMIN`.

            Registra una nueva regla de puntaje vinculada a un material.
            Valores válidos para `tamanno`: `pequeño`, `mediano`, `grande`.
            """
    )
    @io.swagger.v3.oas.annotations.parameters.RequestBody(
            required = true,
            content = @Content(examples = @ExampleObject(value = """
            {
              "tamanno": "mediano",
              "puntos": 25,
              "id_material": 1
            }
            """))
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Categoría creada con éxito"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos o faltantes", content = @Content),
            @ApiResponse(responseCode = "401", description = "Token ausente o expirado", content = @Content),
            @ApiResponse(responseCode = "403", description = "Rol sin permiso (requiere `ADMIN`)", content = @Content)
    })
    @PostMapping
    public CategoriaPuntaje crear(@RequestBody CategoriaPuntaje nuevo) {
        return repositorio.save(nuevo);
    }

    @Operation(
            summary = "Actualizar categoría de puntaje",
            description = """
            **Acceso:** `ADMIN`.

            Actualización parcial: solo se modifican los campos enviados (`tamanno`, `puntos`, `id_material`).
            """
    )
    @io.swagger.v3.oas.annotations.parameters.RequestBody(
            required = true,
            content = @Content(examples = @ExampleObject(value = """
            {
              "tamanno": "grande",
              "puntos": 50
            }
            """))
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Categoría actualizada con éxito"),
            @ApiResponse(responseCode = "401", description = "Token ausente o expirado", content = @Content),
            @ApiResponse(responseCode = "403", description = "Rol sin permiso (requiere `ADMIN`)", content = @Content),
            @ApiResponse(responseCode = "404", description = "Categoría no encontrada", content = @Content)
    })
    @PatchMapping("/{id}")
    public ResponseEntity<CategoriaPuntaje> actualizar(@PathVariable Integer id, @RequestBody CategoriaPuntaje cambios) {
        return repositorio.findById(id).map(existente -> {
            if(cambios.getTamanno() != null){
                existente.setTamanno(cambios.getTamanno());
            }
            if(cambios.getPuntos() != null){
                existente.setPuntos(cambios.getPuntos());
            }
            if(cambios.getId_material() != null){
                existente.setId_material(cambios.getId_material());
            }
            CategoriaPuntaje actualizado = repositorio.save(existente);
            return ResponseEntity.ok(actualizado);
        }).orElse(ResponseEntity.notFound().build());
    }
    @Operation(
            summary = "Eliminar categoría de puntaje",
            description = """
            **Acceso:** `ADMIN`.

            Elimina permanentemente la categoría de puntaje indicada por su `id`.
            """
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Categoría eliminada correctamente"),
            @ApiResponse(responseCode = "401", description = "Token ausente o expirado", content = @Content),
            @ApiResponse(responseCode = "403", description = "Rol sin permiso (requiere `ADMIN`)", content = @Content),
            @ApiResponse(responseCode = "404", description = "Categoría no encontrada", content = @Content)
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        if (!repositorio.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        repositorio.deleteById(id);
        return ResponseEntity.ok().build();
    }
}
