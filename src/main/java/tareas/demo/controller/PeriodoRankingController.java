package tareas.demo.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tareas.demo.config.OpenApiConstants;
import tareas.demo.models.PeriodoRanking;
import tareas.demo.repository.PeriodoRankingRepository;
import tareas.demo.services.CierrePeriodoService;
import tareas.demo.services.PeriodoRankingService;

@RestController
@RequestMapping("/api/PeriodoRanking")
@Tag(name = "Periodos de ranking",
        description = "Periodos de competencia con fechas, activación automática y cierre con reinicio de puntos")
public class PeriodoRankingController {

    private final PeriodoRankingRepository repositorio;
    private final PeriodoRankingService periodoService;
    private final CierrePeriodoService cierrePeriodoService;

    public PeriodoRankingController(
            PeriodoRankingRepository repositorio,
            PeriodoRankingService periodoService,
            CierrePeriodoService cierrePeriodoService) {
        this.repositorio = repositorio;
        this.periodoService = periodoService;
        this.cierrePeriodoService = cierrePeriodoService;
    }

    @Operation(
            summary = "Listar periodos",
            description = """
            **Acceso:** `ESTUDIANTE` o `ADMIN`.

            Devuelve todos los periodos de ranking, activos y cerrados.
            """
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista de periodos"),
            @ApiResponse(responseCode = "401", description = "Token ausente o expirado", content = @Content),
            @ApiResponse(responseCode = "403", description = "Rol sin permiso (por ejemplo `PUENTE`)", content = @Content)
    })
    @GetMapping
    public List<PeriodoRanking> listar() {
        return repositorio.findAll();
    }

    @Operation(
            summary = "Obtener periodo activo",
            description = """
            **Acceso:** `ESTUDIANTE` o `ADMIN`.

            Devuelve el periodo vigente. Si la fecha actual queda fuera del rango del periodo
            marcado como activo, **lo desactiva** y busca otro válido automáticamente.

            Responde 404 si no hay ningún periodo activo.
            """
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Periodo activo"),
            @ApiResponse(responseCode = "401", description = "Token ausente o expirado", content = @Content),
            @ApiResponse(responseCode = "403", description = "Rol sin permiso", content = @Content),
            @ApiResponse(responseCode = "404", description = "No hay periodo activo",
                    content = @Content(examples = @ExampleObject(value = """
                { "mensaje": "No hay ningún período de ranking activo actualmente" }
                """)))
    })
    @GetMapping("/activo")
    public ResponseEntity<?> obtenerPeriodoActivo() {
        return periodoService.obtenerOActualizarPeriodoActivo()
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(404)
                        .body(Map.of("mensaje", "No hay ningún período de ranking activo actualmente")));
    }

    @Operation(
            summary = "Crear periodo",
            description = """
            **Acceso:** `ADMIN`.

            Crea un periodo de competencia. Si no se envía `id_periodo`, se genera
            automáticamente con el formato `PER-YYYY-MM-XXXXXX`.
            """
    )
    @io.swagger.v3.oas.annotations.parameters.RequestBody(
            required = true,
            content = @Content(examples = @ExampleObject(value = """
            {
              "nombrePeriodo": "Noviembre 2026",
              "fechaInicio": "2026-11-01",
              "fechaFin": "2026-11-30",
              "activo": true
            }
            """)))
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Periodo creado; devuelve el periodo con su `id_periodo`"),
            @ApiResponse(responseCode = "401", description = "Token ausente o expirado", content = @Content),
            @ApiResponse(responseCode = "403", description = "Rol sin permiso", content = @Content)
    })
    @PostMapping
    public PeriodoRanking crear(@RequestBody PeriodoRanking nuevo) {
        return repositorio.save(nuevo);
    }

    @Operation(
            summary = "Cerrar periodo manualmente",
            description = """
            **Acceso:** `ADMIN`.

            Cierra el periodo en tres pasos:
            1. Guarda el top 10 de usuarios y cursos en el historial de ganadores.
            2. **Reinicia a 0 los puntos** de todos los usuarios y cursos.
            3. Marca el periodo como inactivo.

            ⚠️ **Acción irreversible:** los puntos no se pueden recuperar.
            """
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Periodo cerrado",
                    content = @Content(examples = @ExampleObject(value = """
            { "mensaje": "Período cerrado, ganadores guardados y puntos reiniciados a 0 con éxito." }
            """))),
            @ApiResponse(responseCode = "400", description = "El periodo ya estaba cerrado",
                    content = @Content(examples = @ExampleObject(value = """
            { "mensaje": "El período ya está cerrado" }
            """))),
            @ApiResponse(responseCode = "401", description = "Token ausente o expirado", content = @Content),
            @ApiResponse(responseCode = "403", description = "Rol sin permiso", content = @Content),
            @ApiResponse(responseCode = "404", description = "El periodo no existe",
                    content = @Content(examples = @ExampleObject(value = """
            { "mensaje": "Período no encontrado" }
            """)))
    })
    @PostMapping("/{id}/cerrar")
    public ResponseEntity<?> cerrarPeriodoManualmente(@PathVariable String id) {
        Optional<PeriodoRanking> opt = repositorio.findById(id);
        if (opt.isEmpty()) {
            return ResponseEntity.status(404)
                    .body(Map.of("mensaje", "Período no encontrado"));
        }
        PeriodoRanking periodo = opt.get();

        if (Boolean.FALSE.equals(periodo.getActivo())) {
            return ResponseEntity.badRequest()
                    .body(Map.of("mensaje", "El período ya está cerrado"));
        }
        cierrePeriodoService.ejecutarCierreYReiniciarPuntos(periodo);

        periodo.setActivo(false);
        repositorio.save(periodo);

        return ResponseEntity.ok(Map.of("mensaje", "Período cerrado, ganadores guardados y puntos reiniciados a 0 con éxito."));
    }
    @Operation(
            summary = "Eliminar periodo",
            description = "**Acceso:** `ADMIN`.\n\nElimina definitivamente el periodo. La respuesta no tiene cuerpo."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Periodo eliminado", content = @Content),
            @ApiResponse(responseCode = "401", description = "Token ausente o expirado", content = @Content),
            @ApiResponse(responseCode = "403", description = "Rol sin permiso", content = @Content),
            @ApiResponse(responseCode = "404", description = "El periodo no existe", content = @Content)
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(
            @Parameter(description = "ID del periodo", example = "PER-2026-11-A1B2C3")
            @PathVariable String id) {
        if (!repositorio.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        repositorio.deleteById(id);
        return ResponseEntity.ok().build();
    }
    @Operation(
            summary = "Actualizar periodo",
            description = """
            **Acceso:** `ADMIN`.

            Actualización parcial: solo se modifican los campos enviados
            (`nombrePeriodo`, `fechaInicio`, `fechaFin`, `activo`).
            """
    )
    @io.swagger.v3.oas.annotations.parameters.RequestBody(
            content = @Content(examples = @ExampleObject(value = """
            { "nombrePeriodo": "Noviembre 2026 (extendido)", "fechaFin": "2026-12-05" }
            """)))
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Periodo actualizado"),
            @ApiResponse(responseCode = "401", description = "Token ausente o expirado", content = @Content),
            @ApiResponse(responseCode = "403", description = "Rol sin permiso", content = @Content),
            @ApiResponse(responseCode = "404", description = "El periodo no existe", content = @Content)
    })
    @PatchMapping("/{id}")
    public ResponseEntity<PeriodoRanking> actualizar(
            @Parameter(description = "ID del periodo", example = "PER-2026-11-A1B2C3")
            @PathVariable String id, @RequestBody PeriodoRanking cambios) {
        return repositorio.findById(id).map(existente -> {
            if(cambios.getNombrePeriodo() != null){
                existente.setNombrePeriodo(cambios.getNombrePeriodo());
            }
            if(cambios.getFechaInicio() != null){
                existente.setFechaInicio(cambios.getFechaInicio());
            }
            if(cambios.getFechaFin() != null){
                existente.setFechaFin(cambios.getFechaFin());
            }
            if(cambios.getActivo() != null){
                existente.setActivo(cambios.getActivo());
            }
            PeriodoRanking actualizado = repositorio.save(existente);
            return ResponseEntity.ok(actualizado);
        }).orElse(ResponseEntity.notFound().build());
    }
}
