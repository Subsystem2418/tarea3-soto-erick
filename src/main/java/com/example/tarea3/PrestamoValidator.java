package com.example.tarea3;

import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Component
public class PrestamoValidator {

    private final Set<String> catalogo = new HashSet<>();

    public PrestamoValidator() {
        try (BufferedReader lector = new BufferedReader(new InputStreamReader(
                getClass().getResourceAsStream("/libros.csv"), StandardCharsets.UTF_8))) {
            lector.readLine();
            String linea;
            while ((linea = lector.readLine()) != null) {
                if (!linea.isBlank()) {
                    catalogo.add(linea.split(",")[0].trim());
                }
            }
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo leer libros.csv", e);
        }
    }

    public List<ErrorCampo> validar(String cadena, LocalDate hoy) {
        String[] campos = cadena.split(",", -1);
        if (campos.length != 5) {
            return List.of(new ErrorCampo("cadena", "La cadena debe contener exactamente 5 campos"));
        }
        List<ErrorCampo> errores = new ArrayList<>();

        if (!campos[0].matches("[A-Z]{3}-\\d{4}")) {
            errores.add(new ErrorCampo("codigo_libro", "Formato de código no válido"));
        } else if (!catalogo.contains(campos[0])) {
            errores.add(new ErrorCampo("codigo_libro", "Código no encontrado en el catálogo"));
        }

        if (!campos[1].matches("\\d{2}\\.\\d{3}\\.\\d{3}-[0-9K]")) {
            errores.add(new ErrorCampo("rut_usuario", "Formato de RUT no válido"));
        } else {
            String numero = campos[1].substring(0, 10).replace(".", "");
            int suma = 0;
            int factor = 2;
            for (int i = numero.length() - 1; i >= 0; i--) {
                suma += (numero.charAt(i) - '0') * factor;
                factor = factor == 7 ? 2 : factor + 1;
            }
            int resto = 11 - suma % 11;
            char dv = resto == 11 ? '0' : resto == 10 ? 'K' : (char) ('0' + resto);
            if (campos[1].charAt(11) != dv) {
                errores.add(new ErrorCampo("rut_usuario", "Dígito verificador incorrecto"));
            }
        }

        Integer plazo = Map.of("estudiante", 7, "funcionario", 10, "docente", 14).get(campos[2]);
        if (plazo == null) {
            errores.add(new ErrorCampo("tipo_usuario", "Tipo de usuario no válido"));
        }

        LocalDate prestamo = null;
        try {
            prestamo = LocalDate.parse(campos[3]);
            if (prestamo.isAfter(hoy)) {
                errores.add(new ErrorCampo("fecha_prestamo", "La fecha de préstamo no puede ser posterior a la fecha actual"));
                prestamo = null;
            }
        } catch (DateTimeParseException e) {
            errores.add(new ErrorCampo("fecha_prestamo", "Formato de fecha no válido"));
        }

        try {
            LocalDate devolucion = LocalDate.parse(campos[4]);
            if (prestamo != null && plazo != null) {
                if (!devolucion.isAfter(prestamo)) {
                    errores.add(new ErrorCampo("fecha_devolucion", "La fecha de devolución debe ser posterior a la fecha de préstamo"));
                } else if (ChronoUnit.DAYS.between(prestamo, devolucion) > plazo) {
                    errores.add(new ErrorCampo("fecha_devolucion", "El plazo excede el máximo permitido para el tipo de usuario"));
                }
            }
        } catch (DateTimeParseException e) {
            errores.add(new ErrorCampo("fecha_devolucion", "Formato de fecha no válido"));
        }

        return errores;
    }
}
