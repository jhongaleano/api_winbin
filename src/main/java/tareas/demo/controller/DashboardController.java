package tareas.demo.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import tareas.demo.config.OpenApiConstants;
import tareas.demo.dto.DashboardResumenDTO;
import tareas.demo.services.DashboardService;

@RestController
@RequestMapping("/api/dashboard")
@Tag(name = "Dashboard", description = "Panel de estadísticas y métricas para administradores")
public class DashboardController {
    
    private final DashboardService dashboardService;
    
    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }


    @Operation(
            summary = "Resumen completo del dashboard",
            description = """
            **Acceso:** `ADMIN`.

            Devuelve en una sola respuesta las estadísticas y métricas generales de la plataforma
            para el panel de administración.
            """
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Resumen de estadísticas"),
            @ApiResponse(responseCode = "401", description = "Token ausente o expirado", content = @Content),
            @ApiResponse(responseCode = "403", description = "Rol sin permiso (`ESTUDIANTE` o `PUENTE`)", content = @Content)
    })
    @GetMapping("/resumen-completo")
    public ResponseEntity<DashboardResumenDTO> getResumen() {
       return ResponseEntity.ok(dashboardService.obtenerResumenCompleto());
    }
}
