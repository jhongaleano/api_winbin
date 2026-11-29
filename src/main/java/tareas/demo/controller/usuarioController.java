package tareas.demo.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import tareas.demo.dto.CambiarPasswordDTO;
import tareas.demo.dto.UsuarioRegistroDTO;
import tareas.demo.models.usuarios;
import tareas.demo.repository.UsuarioRepository;
import tareas.demo.repository.CursoRepository;
import tareas.demo.services.CursosService;
import tareas.demo.services.UsuarioService;
import org.springframework.messaging.simp.SimpMessagingTemplate;


@RestController
@RequestMapping("/api/usuarios")
@Tag(name = "Usuarios", description = "Gestión de usuarios, perfiles, roles, avatares y contraseñas")
public class usuarioController {

    private final CursosService cursosService;

    private final CursoRepository cursoRepository;

    private final UsuarioRepository repositorio;
    private final UsuarioService usuarioService;
    private final SimpMessagingTemplate messagingTemplate;

    public usuarioController(UsuarioRepository repositorio, UsuarioService usuarioService, CursoRepository cursoRepository, CursosService cursosService, SimpMessagingTemplate messagingTemplate) {
        this.repositorio = repositorio;
        this.usuarioService = usuarioService;
        this.cursoRepository = cursoRepository;
        this.cursosService = cursosService;
        this.messagingTemplate = messagingTemplate;
        

    }

    @Operation(
            summary = "Listar usuarios",
            description = """
        **Acceso:** `ESTUDIANTE` o `ADMIN`.

        Devuelve los usuarios que retorna `findAll()`. Si la entidad no filtra por
        `activo` (por ejemplo con `@Where`), incluye también los inactivos.
        """
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista de usuarios"),
            @ApiResponse(responseCode = "401", description = "Token ausente o expirado", content = @Content),
            @ApiResponse(responseCode = "403", description = "Rol sin permiso (por ejemplo `PUENTE`)", content = @Content)
    })
    @GetMapping
    public List<usuarios> listar() {
        return repositorio.findAll();
    }

    @Operation(
            summary = "Listar usuarios inactivos",
            description = """
        **Acceso:** `ESTUDIANTE` o `ADMIN`.

        Usuarios desactivados (borrado lógico, `activo = false`).
        """
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista de usuarios inactivos"),
            @ApiResponse(responseCode = "401", description = "Token ausente o expirado", content = @Content),
            @ApiResponse(responseCode = "403", description = "Rol sin permiso", content = @Content)
    })
    @GetMapping("/inactivos")
    public ResponseEntity<List<usuarios>> listarInactivos() {
        return ResponseEntity.ok(usuarioService.listarUsuariosInactivos());
    }
    @Operation(
            summary = "Listar todos los usuarios",
            description = """
        **Acceso:** `ESTUDIANTE` o `ADMIN`.

        Incluye usuarios activos e inactivos.
        """
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista completa de usuarios"),
            @ApiResponse(responseCode = "401", description = "Token ausente o expirado", content = @Content),
            @ApiResponse(responseCode = "403", description = "Rol sin permiso", content = @Content)
    })
    @GetMapping("/todos")
    public ResponseEntity<List<usuarios>> listarTodosInactivosYActivos() {
        return ResponseEntity.ok(usuarioService.listarTodosIncluyendoInactivos());
    }
    @Operation(
            summary = "Obtener mi perfil",
            description = "**Acceso:** cualquier usuario autenticado.\n\n"
                    + "Devuelve el perfil del usuario dueño del JWT (se identifica por el `documento` del token)."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Perfil del usuario autenticado"),
            @ApiResponse(responseCode = "400", description = "No se pudo obtener el perfil",
                    content = @Content(examples = @ExampleObject(value = "Error al obtener el perfil: ..."))),
            @ApiResponse(responseCode = "401", description = "Token ausente o expirado", content = @Content)
    })
    @GetMapping("/perfil")
    public ResponseEntity<?> obtenerMiPerfil(Authentication authentication) {
        try {
            String documentoUsuarioLogueado = authentication.getName();
            usuarios perfil = usuarioService.obtenerPerfil(documentoUsuarioLogueado);
            return ResponseEntity.ok(perfil);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error al obtener el perfil: " + e.getMessage());
        }
    }
    @Operation(
            summary = "Obtener usuario por documento",
            description = "**Acceso:** `ADMIN`."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Usuario encontrado"),
            @ApiResponse(responseCode = "400", description = "Usuario no encontrado",
                    content = @Content(examples = @ExampleObject(value = "Usuario no encontrado: ..."))),
            @ApiResponse(responseCode = "401", description = "Token ausente o expirado", content = @Content),
            @ApiResponse(responseCode = "403", description = "Rol sin permiso", content = @Content)
    })
    @GetMapping("/{documento}")
    public ResponseEntity<?> obtenerUsuarioPorDocumento(
            @Parameter(description = "Documento de identidad del usuario", example = "1234567890") @PathVariable String documento) {
        try {
            usuarios usuario = usuarioService.obtenerPerfil(documento);
            return ResponseEntity.ok(usuario);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Usuario no encontrado: " + e.getMessage());
        }
    }

    @Operation(
            summary = "Actualizar avatar",
            description = "**Acceso:** cualquier usuario autenticado.\n\n"
                    + "Actualiza la URL del avatar del usuario dueño del JWT."
    )
    @io.swagger.v3.oas.annotations.parameters.RequestBody(
            required = true,
            content = @Content(
                    schema = @Schema(type = "object"),
                    examples = @ExampleObject(value = """
                { "avatarUrl": "https://miservidor.com/avatares/panda.png" }
                """)))
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Avatar actualizado",
                    content = @Content(examples = @ExampleObject(value = """
                { "mensaje": "Avatar actualizado con éxito",
                  "avatarUrl": "https://miservidor.com/avatares/panda.png" }
                """))),
            @ApiResponse(responseCode = "400", description = "Falta `avatarUrl` o error al actualizar",
                    content = @Content(examples = @ExampleObject(value = "El campo 'avatarUrl' es obligatorio."))),
            @ApiResponse(responseCode = "401", description = "Token ausente o expirado", content = @Content)
    })
    @PatchMapping("/avatar")
    public ResponseEntity<?> actualizarAvatar(
            @RequestBody Map<String, String> body,
            Authentication authentication) {
        try {
            String documento = authentication.getName();
            String nuevaUrl = body.get("avatarUrl");

            if (nuevaUrl == null || nuevaUrl.trim().isEmpty()) {
                return ResponseEntity.badRequest().body("El campo 'avatarUrl' es obligatorio.");
            }

            usuarioService.actualizarAvatar(documento, nuevaUrl);

            return ResponseEntity.ok(Map.of(
                    "mensaje", "Avatar actualizado con éxito",
                    "avatarUrl", nuevaUrl));

        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error al actualizar avatar: " + e.getMessage());
        }
    }
    @Operation(
            summary = "Registrar usuario",
            description = """
            **Acceso:** público, no requiere token.

            Crea una cuenta de estudiante. La contraseña se almacena cifrada con BCrypt
            y el rol se asigna automáticamente como `ESTUDIANTE`.
            """

    )
    @SecurityRequirements
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Usuario registrado"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos o documento ya registrado",
                    content = @Content(examples = @ExampleObject(value = "Error al registrar: ...")))
    })
    @PostMapping("/registro")
    public ResponseEntity<?> registrar(@RequestBody UsuarioRegistroDTO dto) {
        try {
            usuarios usuarioGuardado = usuarioService.guardarUsuario(dto);
            return ResponseEntity.ok(usuarioGuardado);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error al registrar: " + e.getMessage());
        }
    }

    @Operation(
            summary = "Actualizar usuario",
            description = """
            **Acceso:** `ADMIN`.

            Actualización parcial: solo se modifican los campos enviados (`nombre`, `puntos`,
            `curso.id_curso`). Al guardar, se notifican por WebSocket los rankings de usuarios y cursos.
            """
    )
    @io.swagger.v3.oas.annotations.parameters.RequestBody(
            content = @Content(examples = @ExampleObject(value = """
            { "nombre": "Ana Pérez", "puntos": 150, "curso": { "id_curso": 3 } }
            """)))
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Usuario actualizado"),
            @ApiResponse(responseCode = "400", description = "El usuario no existe o los datos son inválidos",
                    content = @Content(examples = @ExampleObject(value = "Error al actualizar: El usuario con documento ... no existe"))),
            @ApiResponse(responseCode = "401", description = "Token ausente o expirado", content = @Content),
            @ApiResponse(responseCode = "403", description = "Rol sin permiso", content = @Content)
    })
    @PutMapping("/{documento}")
    public ResponseEntity<?> actualizar(
            @Parameter(description = "Documento del usuario a modificar", example = "1234567890")
            @PathVariable String documento,
            @RequestBody usuarios usuarioActualizado) {
        try {
            usuarios usuarioModificado = repositorio.findById(documento)
                    .map(usuario -> {
                        if (usuarioActualizado.getNombre() != null) {
                            usuario.setNombre(usuarioActualizado.getNombre());
                        }
                        if (usuarioActualizado.getPuntos() != null) {
                            usuario.setPuntos(usuarioActualizado.getPuntos());
                        }
                        if (usuarioActualizado.getCurso() != null && usuarioActualizado.getCurso().getId_curso() != null) {
                            Integer idCurso = usuarioActualizado.getCurso().getId_curso();
                            cursoRepository.findById(idCurso).ifPresent(cursoCompleto -> {
                            usuario.setCurso(cursoCompleto);
                            });
                        }
                       
                        return repositorio.saveAndFlush(usuario);
                    })
                    .orElseThrow(() -> new RuntimeException("El usuario con documento " + documento + " no existe"));
            usuarioService.notificarRankingsUsuariosWebsocket();
            cursosService.notificarRankingsCursosWebsocket();
            return ResponseEntity.ok(usuarioModificado);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error al actualizar: " + e.getMessage());
        }
    }

    @Operation(
            summary = "Cambiar rol de usuario",
            description = "**Acceso:** `ADMIN`.\n\nRoles válidos: `ESTUDIANTE`, `ADMIN`, `PUENTE`."
    )
    @io.swagger.v3.oas.annotations.parameters.RequestBody(
            required = true,
            content = @Content(examples = @ExampleObject(value = """
            { "rol": "ADMIN" }
            """)))
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Rol actualizado"),
            @ApiResponse(responseCode = "400", description = "Falta `rol`, rol inválido o usuario inexistente",
                    content = @Content(examples = @ExampleObject(value = "El campo 'rol' es obligatorio."))),
            @ApiResponse(responseCode = "401", description = "Token ausente o expirado", content = @Content),
            @ApiResponse(responseCode = "403", description = "Rol sin permiso", content = @Content)
    })
    @PutMapping("/{documento}/rol")
    public ResponseEntity<?> cambiarRol(
            @PathVariable String documento,
            @RequestBody Map<String, String> requestBody) {
        try {
            String nuevoRol = requestBody.get("rol");
            if (nuevoRol == null || nuevoRol.isBlank()) {
                return ResponseEntity.badRequest().body("El campo 'rol' es obligatorio.");
            }
            usuarios usuarioActualizado = usuarioService.cambiarRolUsuario(documento, nuevoRol);
            return ResponseEntity.ok(usuarioActualizado);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error al actualizar rol: " + e.getMessage());
        }
    }

    @Operation(
            summary = "Reactivar usuario",
            description = "**Acceso:** `ADMIN`.\n\nVuelve a poner `activo = true` en un usuario desactivado."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Usuario reactivado"),
            @ApiResponse(responseCode = "400", description = "El usuario no existe o ya estaba activo",
                    content = @Content(examples = @ExampleObject(value = "Error al reactivar usuario: ..."))),
            @ApiResponse(responseCode = "401", description = "Token ausente o expirado", content = @Content),
            @ApiResponse(responseCode = "403", description = "Rol sin permiso", content = @Content)
    })
    @PutMapping("/{documento}/reactivar")
    public ResponseEntity<?> reactivarUsuario(
            @Parameter(description = "Documento del usuario", example = "1234567890")
            @PathVariable String documento) {

        try {
            usuarios usuarioReactivado = usuarioService.reactivarUsuario(documento);
            return ResponseEntity.ok(usuarioReactivado);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error al reactivar usuario: " + e.getMessage());
        }
    }

    @Operation(
            summary = "Cambiar contraseña",
            description = """
            **Acceso:** cualquier usuario autenticado.

            Cambia la contraseña del usuario dueño del JWT. Exige la contraseña actual.
            """
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Contraseña actualizada",
                    content = @Content(examples = @ExampleObject(value = """
                { "mensaje": "Contraseña actualizada con éxito" }
                """))),
            @ApiResponse(responseCode = "400", description = "Contraseña actual incorrecta o datos inválidos",
                    content = @Content(examples = @ExampleObject(value = """
                { "error": "La contraseña actual no es correcta" }
                """))),
            @ApiResponse(responseCode = "401", description = "Token ausente o expirado", content = @Content)
    })
    @PutMapping("/perfil/cambiar-password")
    public ResponseEntity<?> cambiarPassword(@RequestBody CambiarPasswordDTO dto) {
        try {
            usuarioService.cambiarPasswordUsuarioAutenticado(dto);
            return ResponseEntity.ok(Map.of("mensaje", "Contraseña actualizada con éxito"));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @Operation(
            summary = "Desactivar usuario",
            description = "**Acceso:** `ADMIN`.\n\nBorrado lógico: marca `activo = false`, no elimina el registro. "
                    + "Se revierte con `PUT /{documento}/reactivar`."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Usuario desactivado"),
            @ApiResponse(responseCode = "400", description = "El usuario no existe",
                    content = @Content(examples = @ExampleObject(value = "Error al eliminar: ..."))),
            @ApiResponse(responseCode = "401", description = "Token ausente o expirado", content = @Content),
            @ApiResponse(responseCode = "403", description = "Rol sin permiso", content = @Content)
    })
    @DeleteMapping("/{documento}")
    public ResponseEntity<?> eliminar(@PathVariable String documento) {
        try {
            usuarioService.eliminarUsuario(documento);
            return ResponseEntity.ok("Usuario eliminado/desactivado correctamente");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error al eliminar: " + e.getMessage());
        }
    }
}
