package tareas.demo.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import tareas.demo.config.OpenApiConstants;
import tareas.demo.models.CategoriaPuntaje;
import tareas.demo.models.DetalleSession;
import tareas.demo.models.Material;
import tareas.demo.models.RegistroIa;
import tareas.demo.repository.CategoriaPuntajeRepository;
import tareas.demo.repository.DetalleSessionRepository;
import tareas.demo.repository.MaterialRepository;
import tareas.demo.repository.RegistroIaRepository;
import tareas.demo.services.ArduinoService;
import org.springframework.data.web.PageableDefault;
import  tareas.demo.services.RegistroIaService;

import java.util.Map;

@RestController
@RequestMapping("/api/registroia")
@Tag(name = "Registro IA",
        description = "Resultados de clasificación de materiales generados por la IA")
public class RegistroIAController {

    private final RegistroIaRepository repositorio;
    private final DetalleSessionRepository sessionRepository;
    private final MaterialRepository materialRepository;
    private final CategoriaPuntajeRepository categoriaRepository;
    private  final ArduinoService arduinoService;
    private  final RegistroIaService registroIaService;

    public RegistroIAController(
            RegistroIaRepository repository,
            DetalleSessionRepository sessionRepository,
            MaterialRepository materialRepository,
            CategoriaPuntajeRepository categoriaRepository,
            ArduinoService arduinoService,
            RegistroIaService registroIaService) {
        this.repositorio = repository;
        this.sessionRepository = sessionRepository;
        this.materialRepository = materialRepository;
        this.categoriaRepository = categoriaRepository;
        this.arduinoService = arduinoService;
        this.registroIaService = registroIaService;
    }


    @Operation(
            summary = "Listar registros de IA (paginado)",
            description = """
            **Acceso:** `ADMIN`.

            Devuelve los registros de clasificación en páginas. Parámetros opcionales:
            `page` (desde 0), `size` (por defecto 20) y `sort` (ej. `idIa,desc`).
            """
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Página de registros de IA"),
            @ApiResponse(responseCode = "401", description = "Token ausente o expirado", content = @Content),
            @ApiResponse(responseCode = "403", description = "Rol sin permiso", content = @Content)
    })
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Page<RegistroIa> listar(@PageableDefault(size = 20) Pageable pageable) {
        return repositorio.findAll(pageable);
    }

    @Operation(
            summary = "Guardar resultado de la IA",
            description = """
            **Acceso:** cualquier usuario autenticado (incluye el servicio de IA en Python).

            Registra la clasificación de una foto dentro de una ronda de reciclaje.

            **Campos obligatorios:** `idSession`, `idMaterial`, `idCategoria`.
            Opcionales: `confianza` (0 a 1) y la URL de la imagen.

            Usa el **mismo** `idSession` (obtenido en `POST /api/DetalleSession`) para todas
            las fotos de una misma ronda.

            Tras guardar, se envía el material al Arduino. Si ese envío falla, el registro
            **igual se guarda** y la respuesta es 200.
            """
    )
    @io.swagger.v3.oas.annotations.parameters.RequestBody(
            required = true,
            content = @Content(examples = @ExampleObject(value = """
            {
              "idSession": "f47ac10b-58cc-4372-a567-0e02b2c3d479",
              "idMaterial": 1,
              "idCategoria": 2,
              "confianza": 0.95,
              "utlImagen": "https://storage.ejemplo.com/foto.jpg"
            }
            """)))
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Resultado guardado; devuelve el registro creado"),
            @ApiResponse(responseCode = "400", description = "Faltan `idSession`, `idMaterial` o `idCategoria`",
                    content = @Content(examples = @ExampleObject(value = "Faltan IDs requeridos"))),
            @ApiResponse(responseCode = "401", description = "Token ausente o expirado", content = @Content),
            @ApiResponse(responseCode = "500", description = "La sesión, el material o la categoría no existen (error interno)",
                    content = @Content)
    })
    @PostMapping("/guardar-resultado")
    public ResponseEntity<?> guardarDesdePython(@RequestBody RegistroIa nuevoRegistro) {
        if (nuevoRegistro.getIdSession() == null
                || nuevoRegistro.getIdMaterial() == null
                || nuevoRegistro.getIdCategoria() == null) {
            return ResponseEntity.badRequest().body("Faltan IDs requeridos");
        }
        DetalleSession sesion = sessionRepository.findById(nuevoRegistro.getIdSession())
                .orElseThrow(() -> new RuntimeException("Sesión no encontrada"));

        Material mat = materialRepository.findById(nuevoRegistro.getIdMaterial())
                .orElseThrow(() -> new RuntimeException("Material no encontrado"));

        CategoriaPuntaje cat = categoriaRepository.findById(nuevoRegistro.getIdCategoria())
                .orElseThrow(() -> new RuntimeException("Categoría no encontrada"));

        nuevoRegistro.setSession(sesion);
        nuevoRegistro.setMaterial(mat);
        nuevoRegistro.setCategoria(cat);

        RegistroIa guardado = repositorio.save(nuevoRegistro);

       
        
        try {
            arduinoService.enviarMaterial(nuevoRegistro.getIdMaterial());
        } catch (Exception e) {
            System.err.println("Error enviando al Arduino: " + e.getMessage());
        }

        return ResponseEntity.ok(guardado);
    }

    @Operation(
            summary = "Eliminar registro de IA",
            description = "**Acceso:** `ADMIN`.\n\nElimina definitivamente el registro. La respuesta no tiene cuerpo."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Registro eliminado", content = @Content),
            @ApiResponse(responseCode = "401", description = "Token ausente o expirado", content = @Content),
            @ApiResponse(responseCode = "403", description = "Rol sin permiso", content = @Content),
            @ApiResponse(responseCode = "404", description = "El registro no existe", content = @Content)
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(
            @Parameter(description = "ID del registro IA") @PathVariable Long id) {
        if (!repositorio.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        repositorio.deleteById(id);
        return ResponseEntity.ok().build();
    }

    @Operation(
            summary = "Actualizar registro de IA",
            description = """
            **Acceso:** `ADMIN`.

            Corrige el resultado de una clasificación (por ejemplo, material o categoría
            asignados por error). Si el registro no existe, o el cambio no se puede aplicar,
            responde 404.
            """
    )
    @io.swagger.v3.oas.annotations.parameters.RequestBody(
            content = @Content(examples = @ExampleObject(value = """
            { "idMaterial": 3, "idCategoria": 1, "confianza": 0.88 }
            """)))
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Registro actualizado"),
            @ApiResponse(responseCode = "401", description = "Token ausente o expirado", content = @Content),
            @ApiResponse(responseCode = "403", description = "Rol sin permiso", content = @Content),
            @ApiResponse(responseCode = "404", description = "Registro no encontrado", content = @Content)
    })
    @PatchMapping("/{id}")
    public ResponseEntity<?> actualizar(
            @Parameter(description = "ID del registro de IA", example = "42")
            @PathVariable Long id, @RequestBody RegistroIa cambios
    ) {
        try {
            RegistroIa actualizado = registroIaService.actualizarResultadoIA(id, cambios);
            return ResponseEntity.ok(actualizado);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
}
