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

    private static final String MENSAJE_VALIDO = "Préstamo validado correctamente";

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
            return ResponseEntity.ok(new RespuestaValidacion(true, MENSAJE_VALIDO, null, timestamp));
        }

        RespuestaValidacion respuesta = new RespuestaValidacion(false, null, errores, timestamp);
        // Solo el error de cantidad de campos responde 400; el resto de errores va con 200
        boolean errorDeCadena = errores.get(0).campo().equals(PrestamoValidator.CAMPO_CADENA);
        return errorDeCadena ? ResponseEntity.badRequest().body(respuesta) : ResponseEntity.ok(respuesta);
    }
}
