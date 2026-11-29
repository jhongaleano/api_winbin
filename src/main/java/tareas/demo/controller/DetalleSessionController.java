package tareas.demo.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import tareas.demo.dto.DetalleSessionDTO;
import tareas.demo.dto.UsuarioRegistroDTO;
import tareas.demo.models.DetalleSession;
import tareas.demo.models.usuarios;
import tareas.demo.repository.DetalleSessionRepository;

@RestController
@RequestMapping("/api/DetalleSession")
@Tag(name = "Sesiones", description = """
        Sesiones de clasificación/reciclaje. Cada sesión tiene un `id_session` (UUID) que agrupa \
        múltiples capturas de imagen enviadas a la IA durante una misma ronda.
        """)
public class DetalleSessionController {

    private final DetalleSessionRepository repositorio;

    public DetalleSessionController(DetalleSessionRepository repositorio) {
        this.repositorio = repositorio;
    }

    @Operation(
            summary = "Listar sesiones",
            description = """
            **Acceso:** `ESTUDIANTE` o `ADMIN`.

            Devuelve las sesiones registradas. Todos los filtros son opcionales y se pueden combinar:

            - `documento`: solo las sesiones de ese usuario.
            - `fecha`: sesiones de ese día (formato `YYYY-MM-DD`).
            - `idPeriodo`: sesiones de ese periodo de ranking.

            Sin filtros devuelve todas las sesiones.
            """
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista de sesiones (vacía si ninguna coincide)",
                    content = @Content(examples = @ExampleObject(value = """
                [
                  {
                    "id_session": "f47ac10b-58cc-4372-a567-0e02b2c3d479",
                    "fechaHora": "2026-11-29T10:15:30",
                    "documento": { "documento": "1234567890", "nombre": "Ana Pérez" },
                    "id_periodo": "PER-2026-11-A1B2C3",
                    "id_categoria": 1
                  }
                ]
                """))),
            @ApiResponse(responseCode = "401", description = "Token ausente o expirado", content = @Content),
            @ApiResponse(responseCode = "403", description = "Rol sin permiso (por ejemplo `PUENTE`)", content = @Content)
    })
    @GetMapping
    public List<DetalleSessionDTO> listar(
            @Parameter(description = "Número o ID del documento del usuario (Opcional)") @RequestParam(required = false) String documento,

            @Parameter(description = "Fecha exacta de la sesión en formato YYYY-MM-DD (Opcional)") @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha,

            @Parameter(description = "ID del periodo a consultar (Opcional)") @RequestParam(required = false) String idPeriodo) {

        LocalDateTime inicioDia = null;
        LocalDateTime finDia = null;

        if (fecha != null) {
            inicioDia = fecha.atStartOfDay();
            finDia = fecha.atTime(LocalTime.MAX);
        }

        List<DetalleSession> sesiones = repositorio.buscarPorFiltros(documento, idPeriodo, inicioDia, finDia);

        return sesiones.stream().map(sesion -> {
            DetalleSessionDTO dto = new DetalleSessionDTO();
            dto.setId_session(sesion.getId_session());
            dto.setFechaHora(sesion.getFechaHora());

            if (sesion.getDocumento() != null) {
                UsuarioRegistroDTO usuarioDto = new UsuarioRegistroDTO();
                usuarioDto.setDocumento(sesion.getDocumento().getDocumento());
                usuarioDto.setNombre(sesion.getDocumento().getNombre());
                
                dto.setDocumento(usuarioDto);
            }

            if (sesion.getId_periodo() != null) {
                dto.setId_periodo(sesion.getId_periodo().getId_periodo());
            }

            if (sesion.getId_categoria() != null) {
                dto.setId_categoria(sesion.getId_categoria().getId_categoria());
            }

            return dto;
        }).toList();
    }

    @Operation(
            summary = "Crear sesión de clasificación",
            description = """
            **Acceso:** cualquier usuario autenticado.

            Crea una nueva sesión de trabajo. **Llámalo una sola vez** al iniciar una ronda de capturas.

            El `id_session` (UUID) generado debe guardarse en el cliente y reutilizarse en cada foto
            (`POST /api/registroia/guardar-resultado`). Al terminar la ronda, el cliente lo descarta.
            """
    )
    @io.swagger.v3.oas.annotations.parameters.RequestBody(
            required = true,
            content = @Content(examples = @ExampleObject(value = """
            {
              "documento": { "documento": "1234567890" },
              "id_periodo": { "id_periodo": "PER-2026-11-A1B2C3" },
              "id_categoria": { "id_categoria": 1 }
            }
            """)))
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Sesión creada; devuelve la sesión con su `id_session`"),
            @ApiResponse(responseCode = "401", description = "Token ausente o expirado", content = @Content)
    })
    @PostMapping
    public DetalleSession crear(@RequestBody DetalleSession nuevo, Authentication auth) {
        usuarios dueno = new usuarios();
        dueno.setDocumento(auth.getName());
        nuevo.setDocumento(dueno);
        return repositorio.save(nuevo);
    }



}
