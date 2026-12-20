package com.example.tarea3;

import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Component
public class PrestamoValidator {

    public static final String CAMPO_CADENA = "cadena";

    private static final Pattern FORMATO_CODIGO = Pattern.compile("[A-Z]{3}-\\d{4}");
    private static final Pattern FORMATO_RUT = Pattern.compile("\\d{2}\\.\\d{3}\\.\\d{3}-[0-9K]");
    private static final Pattern FORMATO_FECHA = Pattern.compile("\\d{4}-\\d{2}-\\d{2}");
    private static final Map<String, Integer> PLAZO_POR_TIPO = Map.of("estudiante", 7, "funcionario", 10, "docente", 14);
    private static final String FECHA_NO_VALIDA = "Formato de fecha no válido";

    private final Set<String> catalogo = cargarCatalogo();

    // Devuelve los errores en el orden de la cadena; una lista vacía significa que la solicitud es válida
    public List<ErrorCampo> validar(String cadena, LocalDate hoy) {
        String[] campos = cadena.split(",", -1);
        if (campos.length != 5) {
            return List.of(new ErrorCampo(CAMPO_CADENA, "La cadena debe contener exactamente 5 campos"));
        }

        List<ErrorCampo> errores = new ArrayList<>();
        agregar(errores, "codigo_libro", validarCodigo(campos[0]));
        agregar(errores, "rut_usuario", validarRut(campos[1]));

        Integer plazo = PLAZO_POR_TIPO.get(campos[2]);
        if (plazo == null) {
            agregar(errores, "tipo_usuario", "Tipo de usuario no válido");
        }

        LocalDate prestamo = parsearFecha(campos[3]);
        String errorPrestamo = validarPrestamo(prestamo, hoy);
        agregar(errores, "fecha_prestamo", errorPrestamo);

        // Si el préstamo falló, se pasa null para que la devolución solo revise su formato
        LocalDate prestamoValido = errorPrestamo == null ? prestamo : null;
        agregar(errores, "fecha_devolucion", validarDevolucion(campos[4], prestamoValido, plazo));
        return errores;
    }

    private void agregar(List<ErrorCampo> errores, String campo, String mensaje) {
        if (mensaje != null) {
            errores.add(new ErrorCampo(campo, mensaje));
        }
    }

    private String validarCodigo(String codigo) {
        if (!FORMATO_CODIGO.matcher(codigo).matches()) {
            return "Formato de código no válido";
        }
        if (!catalogo.contains(codigo)) {
            return "Código no encontrado en el catálogo";
        }
        return null;
    }

    private String validarRut(String rut) {
        if (!FORMATO_RUT.matcher(rut).matches()) {
            return "Formato de RUT no válido";
        }
        String numero = rut.substring(0, rut.indexOf('-')).replace(".", "");
        if (rut.charAt(rut.length() - 1) != calcularDigitoVerificador(numero)) {
            return "Dígito verificador incorrecto";
        }
        return null;
    }

    // Módulo 11: se multiplica cada dígito de derecha a izquierda por 2, 3, ..., 7 (y se repite)
    private char calcularDigitoVerificador(String numero) {
        int suma = 0;
        int factor = 2;
        for (int i = numero.length() - 1; i >= 0; i--) {
            suma += (numero.charAt(i) - '0') * factor;
            factor = factor == 7 ? 2 : factor + 1;
        }
        int resultado = 11 - suma % 11;
        if (resultado == 11) {
            return '0';
        }
        return resultado == 10 ? 'K' : (char) ('0' + resultado);
    }

    private String validarPrestamo(LocalDate prestamo, LocalDate hoy) {
        if (prestamo == null) {
            return FECHA_NO_VALIDA;
        }
        if (prestamo.isAfter(hoy)) {
            return "La fecha de préstamo no puede ser posterior a la fecha actual";
        }
        return null;
    }

    private String validarDevolucion(String texto, LocalDate prestamo, Integer plazo) {
        LocalDate devolucion = parsearFecha(texto);
        if (devolucion == null) {
            return FECHA_NO_VALIDA;
        }
        if (prestamo == null || plazo == null) {
            return null;
        }
        if (!devolucion.isAfter(prestamo)) {
            return "La fecha de devolución debe ser posterior a la fecha de préstamo";
        }
        if (ChronoUnit.DAYS.between(prestamo, devolucion) > plazo) {
            return "El plazo excede el máximo permitido para el tipo de usuario";
        }
        return null;
    }

    // Devuelve null si el texto no es yyyy-MM-dd o si la fecha no existe (ej: 2026-02-30)
    private LocalDate parsearFecha(String texto) {
        if (!FORMATO_FECHA.matcher(texto).matches()) {
            return null;
        }
        try {
            return LocalDate.parse(texto);
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    private static Set<String> cargarCatalogo() {
        InputStream archivo = Objects.requireNonNull(
                PrestamoValidator.class.getResourceAsStream("/libros.csv"), "No se encontró libros.csv");
        try (BufferedReader lector = new BufferedReader(new InputStreamReader(archivo, StandardCharsets.UTF_8))) {
            return lector.lines()
                    .skip(1)
                    .filter(linea -> !linea.isBlank())
                    .map(linea -> linea.split(",")[0].trim())
                    .collect(Collectors.toSet());
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo leer libros.csv", e);
        }
    }
}
