package tareas.demo.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Value("${server.url:" + OpenApiConstants.PRODUCTION_URL + "}")
    private String serverUrl;

    @Bean
    public OpenAPI winBinOpenAPI() {
        final String schemeName = OpenApiConstants.BEARER_AUTH;

        return new OpenAPI()
                .info(new Info()
                        .title("WinBin API")
                        .version("1.0.0")
                        .description(DESCRIPTION)
                        .contact(new Contact()
                                .name("Equipo WinBin")
                                .url(OpenApiConstants.PRODUCTION_URL + "/api")
                                .email("padillacristhian2007@gnail.com"))
                        .license(new License()
                                .name("Apache 2.0")
                                .url("https://www.apache.org/licenses/LICENSE-2.0")))
                .addServersItem(new Server()
                        .url(serverUrl)
                        .description("Producción"))
                .addServersItem(new Server()
                        .url(OpenApiConstants.LOCAL_URL)
                        .description("Desarrollo local"))
                .addSecurityItem(new SecurityRequirement().addList(schemeName))
                .components(new Components()
                        .addSecuritySchemes(schemeName, new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                                .description("Token obtenido en `POST /api/auth/login`. "
                                        + "Pega **solo el token**, sin el prefijo `Bearer`.")));
    }

    private static final String DESCRIPTION = """
            
            # ♻️ WinBin — API REST de reciclaje gamificado

            Plataforma educativa para clasificar materiales reciclables con **IA**, \
            acumular puntos, competir en rankings por usuario y curso, y gestionar \
            periodos de competencia.

            ---

            ## 🔗 Enlaces rápidos

            | Recurso | Ruta |
            |:--|:--|
            | Índice de endpoints | `/api` |
            | OpenAPI JSON | `/v3/api-docs` |
            | OpenAPI YAML | `/v3/api-docs.yaml` |
            | WebSocket STOMP | `/ws` |

            ---

            ## 🔐 Autenticación

            1. Llama a `POST /api/auth/login` con `documento` y `contrasenna`.
            2. Copia el `token` de la respuesta.
            3. Pulsa **Authorize** 🔒 y pega **solo el token**.
            4. El token expira en **1 hora**.

            Para peticiones manuales usa el header:

            ```
            Authorization: Bearer <token>
            ```

            ---

            ## 👥 Roles

            | Rol | Alcance |
            |:--|:--|
            | `ESTUDIANTE` | Lectura (`GET`) en `/api/**`, excepto dashboard |
            | `ADMIN` | Lectura y escritura en todo `/api/**`, incluido dashboard |
            | `PUENTE` | Exclusivo para `/api/arduino/**` (integración con el dispositivo) |

            ---

            ## 🛡️ Matriz de permisos

            | Operación | Acceso |
            |:--|:--|
            | `POST /api/auth/**` | 🌐 Público |
            | `POST /api/usuarios/registro` | 🌐 Público |
            | `GET /api/cursos` | 🌐 Público |
            | `GET /api/ranking/top-usuario` · `/top-curso` | 🌐 Público |
            | `GET /api/usuarios/perfil` · `GET /api/auditoria` | 🔑 Cualquier usuario autenticado |
            | `PATCH /api/usuarios/avatar` · `PUT /api/usuarios/perfil/cambiar-password` | 🔑 Cualquier usuario autenticado |
            | `POST /api/registroia/**` · `POST /api/DetalleSession/**` | 🔑 Cualquier usuario autenticado |
            | `/api/arduino/**` | 🤖 Solo `PUENTE` |
            | `GET /api/dashboard/**` | 👑 Solo `ADMIN` |
            | `GET /api/**` (resto) | 🎓 `ESTUDIANTE` o `ADMIN` |
            | `POST` · `PUT` · `PATCH` · `DELETE` en `/api/**` (resto) | 👑 Solo `ADMIN` |

            ---

            ## 📸 Flujo de sesión con IA

            1. **Login** → guardar el `token` en el cliente (Flutter: `flutter_secure_storage`).
            2. **Iniciar sesión de clasificación** → `POST /api/DetalleSession` una sola vez → guardar `id_session`.
            3. **Cada foto** → enviar a la IA con el mismo `idSession`.
            4. **Guardar resultado** → `POST /api/registroia/guardar-resultado` con `idSession`, `idMaterial` e `idCategoria`.
            5. **Terminar** → borrar `id_session` del cliente; el JWT sigue válido.

            > 💡 **Importante:** el JWT identifica al **usuario**; el `id_session` identifica la **ronda de clasificación**. No son intercambiables.

            ---

            ## 📄 Paginación

            Disponible en `/api/registroia` y `/api/auditoria`:

            ```
            ?page=0&size=20&sort=fecha,desc
            ```

            ---

            ## 📋 Códigos HTTP

            | Código | Significado |
            |:--:|:--|
            | `200` / `201` | Éxito / recurso creado |
            | `400` | Datos inválidos o faltantes |
            | `401` | Token ausente, expirado o credenciales incorrectas |
            | `403` | Rol sin permiso para el recurso |
            | `404` | Recurso no encontrado |
            | `409` | Conflicto (por ejemplo, documento ya registrado) |
            | `500` | Error interno del servidor |
            """;
}