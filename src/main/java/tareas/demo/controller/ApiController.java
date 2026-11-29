package tareas.demo.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Map;
import java.util.TreeMap;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;
import tareas.demo.config.OpenApiConstants;

@RestController
@RequestMapping("/api")
@Tag(name = "Utilidades", description = "Índice automático y descubrimiento de endpoints REST disponibles")
public class ApiController {

    private final RequestMappingHandlerMapping handlerMapping;

    @Value("${server.url:" + OpenApiConstants.PRODUCTION_URL + "}")
    private String configuredServerUrl;

    public ApiController(RequestMappingHandlerMapping handlerMapping) {
        this.handlerMapping = handlerMapping;
    }

    @Operation(
            summary = "Índice de endpoints",
            description = """
            **Acceso:** público, no requiere token.

            Devuelve un mapa JSON ordenado alfabéticamente con todos los endpoints REST registrados bajo `/api`, resolviendo dinámicamente el host de origen (`X-Forwarded-Host` / `X-Forwarded-Proto`).

            **Producción:** `https://winbin-api.duckdns.org/api`

            **Documentación interactiva:** `https://winbin-api.duckdns.org/swagger-ui/index.html`
            """
    )
    @SecurityRequirements
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Mapa de rutas disponibles en la API",
                    content = @Content(examples = @ExampleObject(value = """
                    {
                      "auditoria": "https://winbin-api.duckdns.org/api/auditoria",
                      "auth/login": "https://winbin-api.duckdns.org/api/auth/login",
                      "cursos": "https://winbin-api.duckdns.org/api/cursos",
                      "usuarios/perfil": "https://winbin-api.duckdns.org/api/usuarios/perfil"
                    }
                    """)))
    })
    @GetMapping
    public Map<String, String> indexarEndpoints(HttpServletRequest request) {
        Map<String, String> endpoints = new TreeMap<>();
        String baseUrl = resolveBaseUrl(request);

        handlerMapping.getHandlerMethods().forEach((key, value) -> {
            key.getDirectPaths().forEach(path -> {
                if (path.startsWith("/api") && !path.equals("/api")) {
                    String nombreClave = generarNombreClave(path);
                    endpoints.put(nombreClave, baseUrl + path);
                }
            });
        });

        return endpoints;
    }

    /**
     * Resuelve la URL base sin usar String.replace("/api"), evitando alterar hostnames
     * que contengan "api" en el subdominio (por ejemplo, winbin-api.duckdns.org).
     */
    private String resolveBaseUrl(HttpServletRequest request) {
        String requestUrl = request.getRequestURL().toString();
        String uri = request.getRequestURI();

        if (uri != null && !uri.isEmpty() && requestUrl.endsWith(uri)) {
            return requestUrl.substring(0, requestUrl.length() - uri.length());
        }

        String forwardedProto = request.getHeader("X-Forwarded-Proto");
        String forwardedHost = request.getHeader("X-Forwarded-Host");
        if (forwardedProto != null && forwardedHost != null) {
            return forwardedProto + "://" + forwardedHost;
        }

        return configuredServerUrl.replaceAll("/$", "");
    }

    private String generarNombreClave(String path) {
        String limpio = path.replace("/api/", "").replaceAll("/\\{.*\\}", "");
        if (limpio.contains("-")) {
            String[] partes = limpio.split("-");
            StringBuilder sb = new StringBuilder(partes[0]);
            for (int i = 1; i < partes.length; i++) {
                sb.append(partes[i].substring(0, 1).toUpperCase()).append(
                        partes[i].substring(1)
                );
            }
            return sb.toString();
        }
        return limpio.isEmpty() ? "raiz" : limpio;
    }
}