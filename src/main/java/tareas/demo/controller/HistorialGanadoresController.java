package tareas.demo.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.slf4j.LoggerFactory;
import org.slf4j.Logger;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import tareas.demo.models.HistorialGanadores;
import tareas.demo.repository.HistorialGanadoresRepository;

@RestController
@RequestMapping("/api/HistorialGanadores")
@Tag(name = "Historial de ganadores",
        description = "Registro de ganadores individuales (INDIVIDUAL) y por curso (CURSO) al cerrar un periodo")
public class HistorialGanadoresController {

    private final HistorialGanadoresRepository repositorio;
    private static final Logger log =  LoggerFactory.getLogger(HistorialGanadoresController.class);


    public HistorialGanadoresController(HistorialGanadoresRepository repositorio) {
        this.repositorio = repositorio;
    }

    @Operation(
            summary = "Listar historial de ganadores",
            description = """
            **Acceso:** `ESTUDIANTE` o `ADMIN`.

            Devuelve los ganadores guardados al cerrar periodos.

            - Con `idPeriodo`: solo los ganadores de ese periodo, **ordenados por puesto**.
            - Sin `idPeriodo`: todos los registros, sin orden garantizado.
            """
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista de ganadores (vacía si el periodo no tiene registros)"),
            @ApiResponse(responseCode = "401", description = "Token ausente o expirado", content = @Content),
            @ApiResponse(responseCode = "403", description = "Rol sin permiso (por ejemplo `PUENTE`)", content = @Content)
    })
    @GetMapping
    public List<HistorialGanadores> listar(
            @Parameter(description = "ID del periodo para filtrar (opcional)", example = "PER-2026-11-A1B2C3")
            @RequestParam(required = false) String idPeriodo) {
        if(idPeriodo != null){
            return repositorio.findByPeriodoIdOrderByPuestoAsc(idPeriodo);
        }
        return repositorio.findAll();
    }

    @Operation(
            summary = "Actualizar registro de historial",
            description = """
            **Acceso:** `ADMIN`.

            Actualización parcial: solo se modifican los campos enviados
            (`puesto`, `tipoPremio`, `puntosLogrados`, `fecha`, `premioDado`,
            `documento`, `id_curso`, `id_periodo`).
            """
    )
    @io.swagger.v3.oas.annotations.parameters.RequestBody(
            content = @Content(examples = @ExampleObject(value = """
            { "premioDado": "Cupón de cafetería", "puesto": 2 }
            """)))
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Registro actualizado"),
            @ApiResponse(responseCode = "401", description = "Token ausente o expirado", content = @Content),
            @ApiResponse(responseCode = "403", description = "Rol sin permiso", content = @Content),
            @ApiResponse(responseCode = "404", description = "El registro no existe", content = @Content)
    })
    @PatchMapping("/{id}")
    public ResponseEntity<HistorialGanadores> actualizar(
            @Parameter(hidden = true)
            @PathVariable Integer id, @RequestBody HistorialGanadores cambios, Authentication auth) {
        log.warn("Historial {} modificado por {}", id, auth.getName());
        return repositorio.findById(id).map(existente -> {
            if(cambios.getPuesto() != null){
            existente.setPuesto(cambios.getPuesto());
            }
            if(cambios.getTipoPremio() != null){
            existente.setTipoPremio(cambios.getTipoPremio());
            }
            if(cambios.getPuntosLogrados() != null){
            existente.setPuntosLogrados(cambios.getPuntosLogrados());
            }
            if(cambios.getFecha() != null){
            existente.setFecha(cambios.getFecha());
            }
            if(cambios.getPremioDado() != null){
            existente.setPremioDado(cambios.getPremioDado());
            }
            if(cambios.getDocumento() != null){
            existente.setDocumento(cambios.getDocumento());
            }
            if(cambios.getId_curso() != null){
            existente.setId_curso(cambios.getId_curso());
            }
            if(cambios.getId_periodo() != null){
            existente.setId_periodo(cambios.getId_periodo());
            }
            HistorialGanadores actualizado = repositorio.save(existente);
            return ResponseEntity.ok(actualizado);
        }).orElse(ResponseEntity.notFound().build());
    }
}
