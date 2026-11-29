package tareas.demo.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import tareas.demo.models.Auditoria;
import tareas.demo.repository.AuditoriaRepository;

@RestController
@RequestMapping("/api/auditoria")
@Tag(name = "Auditoría", description = "Trazabilidad de operaciones INSERT, UPDATE y DELETE en el sistema, con notificaciones en tiempo real vía WebSocket `/topic/auditoria`")
public class AuditoriaController {

    private final AuditoriaRepository repositorio;

    public AuditoriaController(AuditoriaRepository repositorio) {
        this.repositorio = repositorio;
    }

    @Operation(
            summary = "Listar registros de auditoría (paginado)",
            description = """
            **Acceso:** `ADMIN`.

            Devuelve el historial paginado de cambios registrados en la base de datos (por defecto 15 registros por página ordenados por `fecha` descendente).
            Permite filtrar por tipo de operación (`INSERT`, `UPDATE`, `DELETE`) y usar parámetros estándar de paginación: `?page=0&size=20&sort=fecha,desc`.

            Eventos en tiempo real disponibles vía WebSocket STOMP en `wss://winbin-api.duckdns.org/ws` → `/topic/auditoria`.
            """
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Página de registros de auditoría"),
            @ApiResponse(responseCode = "401", description = "Token ausente o expirado", content = @Content),
            @ApiResponse(responseCode = "403", description = "Rol sin permiso (requiere `ADMIN`)", content = @Content)
    })
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Page<Auditoria> listar(
            @Parameter(description = "Filtro opcional por tipo de acción (`INSERT`, `UPDATE`, `DELETE`)", example = "UPDATE")
            @RequestParam(required = false) String accion,
            @ParameterObject
            @PageableDefault(size = 15, sort = "fecha", direction = Sort.Direction.DESC) Pageable pageable) {

        if (accion != null && !accion.trim().isEmpty()) {
            return repositorio.findByAccionIgnoreCase(accion, pageable);
        }
        return repositorio.findAll(pageable);
    }
}