package com.example.tarea3;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

@RestController
@RequestMapping("/api/prestamos")
public class PrestamoController {

    private final PrestamoValidator validator;

    public PrestamoController(PrestamoValidator validator) {
        this.validator = validator;
    }

    @PostMapping("/validar")
    public ResponseEntity<RespuestaValidacion> validar(@RequestBody SolicitudPrestamo solicitud) {
        String cadena = solicitud.cadena() == null ? "" : solicitud.cadena();
        List<ErrorCampo> errores = validator.validar(cadena, LocalDate.now());
        String timestamp = Instant.now().truncatedTo(ChronoUnit.SECONDS).toString();

        if (errores.isEmpty()) {
            return ResponseEntity.ok(new RespuestaValidacion(true, "Préstamo validado correctamente", null, timestamp));
        }
        RespuestaValidacion respuesta = new RespuestaValidacion(false, null, errores, timestamp);
        // Solo el error de cantidad de campos responde 400; el resto de errores va con 200
        if (errores.get(0).campo().equals("cadena")) {
            return ResponseEntity.badRequest().body(respuesta);
        }
        return ResponseEntity.ok(respuesta);
    }
}
