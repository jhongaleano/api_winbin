package tareas.demo.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tareas.demo.config.OpenApiConstants;
import tareas.demo.models.Cursos;
import tareas.demo.models.usuarios;
import tareas.demo.services.CursosService;
import tareas.demo.services.UsuarioService;

@RestController
@RequestMapping("/api/ranking")
@Tag(name = "Ranking",
        description = "Rankings de estudiantes y cursos ordenados por puntos acumulados")
public class RankingController {

    private final UsuarioService usuarioService;
    private final CursosService cursosService;

    public RankingController(UsuarioService usuarioService, CursosService cursosService) {
        this.usuarioService = usuarioService;
        this.cursosService = cursosService;
    }

    @Operation(
            summary = "Top 10 de estudiantes",
            description = """
            **Acceso:** `ESTUDIANTE` o `ADMIN`.

            Devuelve los 10 estudiantes con más puntos, de mayor a menor.
            """
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista con los 10 mejores estudiantes"),
            @ApiResponse(responseCode = "401", description = "Token ausente o expirado", content = @Content),
            @ApiResponse(responseCode = "403", description = "Rol sin permiso (por ejemplo `PUENTE`)", content = @Content)
    })
    @GetMapping("/top10/estudiantes")
    public ResponseEntity<List<usuarios>> getRankingGeneral() {
        return ResponseEntity.ok(usuarioService.obtenerTop10Estudiantes());
    }

    @Operation(
            summary = "Estudiante con más puntos",
            description = """
            **Acceso:** público, no requiere token.

            Devuelve el estudiante en la primera posición del ranking.
            """
    )
    @SecurityRequirements
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Estudiante número 1"),
            @ApiResponse(responseCode = "404", description = "Todavía no hay estudiantes en el ranking", content = @Content)
    })
    @GetMapping("/top-usuario")
    public ResponseEntity<?> getTopUsuario() {
        usuarios topUser = usuarioService.obtenerUsuarioTOP();
        if (topUser == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(topUser);
    }

    @Operation(
            summary = "Estudiantes paginados",
            description = """
            **Acceso:** `ESTUDIANTE` o `ADMIN`.

            Devuelve una página del ranking de estudiantes. El parámetro `page`
            es opcional y por defecto vale `1`.
            """
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Estudiantes de la página solicitada (lista vacía si no hay más)"),
            @ApiResponse(responseCode = "401", description = "Token ausente o expirado", content = @Content),
            @ApiResponse(responseCode = "403", description = "Rol sin permiso", content = @Content)
    })
    @GetMapping("/usuarios/paginado")
    public ResponseEntity<List<usuarios>> obtenerPaginados(@RequestParam(defaultValue = "1") int page) {
        return ResponseEntity.ok(usuarioService.obtenerUsuariosPaginados(page));
    }
    @Operation(
            summary = "Top 10 de cursos",
            description = """
            **Acceso:** `ESTUDIANTE` o `ADMIN`.

            Devuelve los 10 cursos con más puntos acumulados, de mayor a menor.
            """
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista con los 10 mejores cursos"),
            @ApiResponse(responseCode = "401", description = "Token ausente o expirado", content = @Content),
            @ApiResponse(responseCode = "403", description = "Rol sin permiso", content = @Content)
    })
    @GetMapping("/top10/cursos")
    public ResponseEntity<List<Cursos>> getRankingCursos() {
        return ResponseEntity.ok(cursosService.obtenerTop10Cursos());
    }
    @Operation(
            summary = "Curso con más puntos",
            description = """
            **Acceso:** público, no requiere token.

            Devuelve el curso en la primera posición del ranking.
            """
    )
    @SecurityRequirements
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Curso número 1"),
            @ApiResponse(responseCode = "404", description = "Todavía no hay cursos en el ranking", content = @Content)
    })
    @GetMapping("/top-curso")
    public ResponseEntity<?> getTopCurso() {
        Cursos topCurso = cursosService.obtenerCursoTop();
        if (topCurso == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(topCurso);
    }
    @Operation(
            summary = "Cursos paginados",
            description = """
            **Acceso:** `ESTUDIANTE` o `ADMIN`.

            Devuelve una página del ranking de cursos. El parámetro `page`
            es opcional y por defecto vale `1`.
            """
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Cursos de la página solicitada (lista vacía si no hay más)"),
            @ApiResponse(responseCode = "401", description = "Token ausente o expirado", content = @Content),
            @ApiResponse(responseCode = "403", description = "Rol sin permiso", content = @Content)
    })
    @GetMapping("cursos/paginado")
    public ResponseEntity<List<Cursos>> obtenerPaginadosCursos(@RequestParam(defaultValue = "1") int page) {
        return ResponseEntity.ok(cursosService.obtenerCursosPaginados(page));
    }
}
