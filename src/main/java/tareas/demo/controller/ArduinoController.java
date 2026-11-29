package tareas.demo.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tareas.demo.services.ArduinoService;

import java.util.Map;

@RestController
@RequestMapping("/api/arduino")
@Tag(name = "Arduino / Hardware", description = "Cola de comandos de apertura de compuertas para el puente serial del contenedor inteligente")
public class ArduinoController {

    private final ArduinoService arduinoService;

    public ArduinoController(ArduinoService arduinoService) {
        this.arduinoService = arduinoService;
    }

    @Operation(
            summary = "Consultar siguiente orden pendiente",
            description = """
            **Acceso:** exclusivo para rol `PUENTE`.

            Extrae la siguiente orden de apertura de la cola FIFO para accionar los servomotores `MG995` conectados al `Arduino Uno`.
            Si existen órdenes pendientes, devuelve el `idMaterial` correspondiente (`200 OK`); si la cola está vacía, responde sin cuerpo (`204 No Content`).
            """
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Orden pendiente encontrada",
                    content = @Content(examples = @ExampleObject(value = """
                    {
                      "idMaterial": 1
                    }
                    """))),
            @ApiResponse(responseCode = "204", description = "No hay órdenes pendientes en la cola", content = @Content),
            @ApiResponse(responseCode = "401", description = "Token ausente o expirado", content = @Content),
            @ApiResponse(responseCode = "403", description = "Rol sin permiso (requiere rol `PUENTE`)", content = @Content)
    })

    @GetMapping("/pendiente")
    public ResponseEntity<Map<String, Integer>> pendiente() {
        Integer id = arduinoService.siguienteOrden();
        if (id == null) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(Map.of("idMaterial", id));
    }

}
