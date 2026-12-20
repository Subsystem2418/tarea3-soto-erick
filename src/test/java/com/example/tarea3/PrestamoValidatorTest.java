package com.example.tarea3;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PrestamoValidatorTest {

    // Fecha fija para que las pruebas no dependan del día en que se ejecutan
    private static final LocalDate HOY = LocalDate.of(2026, 12, 20);

    private final PrestamoValidator validator = new PrestamoValidator();

    private List<ErrorCampo> validar(String codigo, String rut, String tipo, String prestamo, String devolucion) {
        return validator.validar(String.join(",", codigo, rut, tipo, prestamo, devolucion), HOY);
    }

    private void assertUnError(List<ErrorCampo> errores, String campo, String mensaje) {
        assertEquals(List.of(new ErrorCampo(campo, mensaje)), errores);
    }

    // Cadena completa

    @Test
    void solicitudValidaNoTieneErrores() {
        assertTrue(validar("INF-0042", "20.345.678-6", "estudiante", "2026-11-10", "2026-11-17").isEmpty());
    }

    @Test
    void cadenaConCuatroCamposEsInvalida() {
        assertUnError(validator.validar("INF-0042,20.345.678-6,estudiante,2026-11-10", HOY),
                "cadena", "La cadena debe contener exactamente 5 campos");
    }

    @Test
    void cadenaConSeisCamposEsInvalida() {
        assertUnError(validator.validar("INF-0042,20.345.678-6,estudiante,2026-11-10,2026-11-17,extra", HOY),
                "cadena", "La cadena debe contener exactamente 5 campos");
    }

    @Test
    void reportaTodosLosErroresEnElOrdenDeLaCadena() {
        List<ErrorCampo> errores = validar("INF-0042", "20.345.678-5", "estudiante", "2026-11-10", "2026-11-20");
        assertEquals(List.of(
                new ErrorCampo("rut_usuario", "Dígito verificador incorrecto"),
                new ErrorCampo("fecha_devolucion", "El plazo excede el máximo permitido para el tipo de usuario")
        ), errores);
    }

    // Regla 1: codigo_libro

    @Test
    void codigoDelCatalogoEsValido() {
        assertTrue(validar("HIS-0500", "20.345.678-6", "estudiante", "2026-11-10", "2026-11-17").isEmpty());
    }

    @Test
    void codigoConFormatoIncorrectoEsInvalido() {
        assertUnError(validar("inf-42", "20.345.678-6", "estudiante", "2026-11-10", "2026-11-17"),
                "codigo_libro", "Formato de código no válido");
    }

    @Test
    void codigoQueNoEstaEnElCatalogoEsInvalido() {
        assertUnError(validar("ABC-1234", "20.345.678-6", "estudiante", "2026-11-10", "2026-11-17"),
                "codigo_libro", "Código no encontrado en el catálogo");
    }

    // Regla 2: rut_usuario

    @Test
    void rutConDigitoKEsValido() {
        assertTrue(validar("INF-0042", "16.543.210-K", "estudiante", "2026-11-10", "2026-11-17").isEmpty());
    }

    @Test
    void rutConDigitoCeroEsValido() {
        assertTrue(validar("INF-0042", "19.876.543-0", "estudiante", "2026-11-10", "2026-11-17").isEmpty());
    }

    @Test
    void rutSinPuntosEsInvalido() {
        assertUnError(validar("INF-0042", "20345678-6", "estudiante", "2026-11-10", "2026-11-17"),
                "rut_usuario", "Formato de RUT no válido");
    }

    @Test
    void rutConKMinusculaEsInvalido() {
        assertUnError(validar("INF-0042", "16.543.210-k", "estudiante", "2026-11-10", "2026-11-17"),
                "rut_usuario", "Formato de RUT no válido");
    }

    @Test
    void rutConDigitoVerificadorIncorrectoEsInvalido() {
        assertUnError(validar("INF-0042", "20.345.678-5", "estudiante", "2026-11-10", "2026-11-17"),
                "rut_usuario", "Dígito verificador incorrecto");
    }

    // Regla 3: tipo_usuario

    @Test
    void tipoDocenteEsValido() {
        assertTrue(validar("INF-0042", "20.345.678-6", "docente", "2026-11-10", "2026-11-24").isEmpty());
    }

    @Test
    void tipoFueraDeLaListaEsInvalido() {
        assertUnError(validar("INF-0042", "20.345.678-6", "alumno", "2026-11-10", "2026-11-17"),
                "tipo_usuario", "Tipo de usuario no válido");
    }

    @Test
    void tipoEnMayusculasEsInvalido() {
        assertUnError(validar("INF-0042", "20.345.678-6", "Estudiante", "2026-11-10", "2026-11-17"),
                "tipo_usuario", "Tipo de usuario no válido");
    }

    // Regla 4: fecha_prestamo

    @Test
    void fechaPrestamoIgualAHoyEsValida() {
        assertTrue(validar("INF-0042", "20.345.678-6", "estudiante", "2026-12-20", "2026-12-27").isEmpty());
    }

    @Test
    void fechaPrestamoConFormatoIncorrectoEsInvalida() {
        assertUnError(validar("INF-0042", "20.345.678-6", "estudiante", "10/11/2026", "2026-11-17"),
                "fecha_prestamo", "Formato de fecha no válido");
    }

    @Test
    void fechaPrestamoInexistenteEsInvalida() {
        assertUnError(validar("INF-0042", "20.345.678-6", "estudiante", "2026-02-30", "2026-03-05"),
                "fecha_prestamo", "Formato de fecha no válido");
    }

    @Test
    void fechaPrestamoPosteriorAHoyEsInvalida() {
        assertUnError(validar("INF-0042", "20.345.678-6", "estudiante", "2026-12-21", "2026-12-25"),
                "fecha_prestamo", "La fecha de préstamo no puede ser posterior a la fecha actual");
    }

    // Regla 5: fecha_devolucion

    @Test
    void devolucionDentroDelPlazoDeFuncionarioEsValida() {
        assertTrue(validar("INF-0042", "20.345.678-6", "funcionario", "2026-11-10", "2026-11-20").isEmpty());
    }

    @Test
    void devolucionConFormatoIncorrectoEsInvalida() {
        assertUnError(validar("INF-0042", "20.345.678-6", "estudiante", "2026-11-10", "2026-11-31"),
                "fecha_devolucion", "Formato de fecha no válido");
    }

    @Test
    void devolucionIgualAlPrestamoEsInvalida() {
        assertUnError(validar("INF-0042", "20.345.678-6", "estudiante", "2026-11-10", "2026-11-10"),
                "fecha_devolucion", "La fecha de devolución debe ser posterior a la fecha de préstamo");
    }

    @Test
    void devolucionAnteriorAlPrestamoEsInvalida() {
        assertUnError(validar("INF-0042", "20.345.678-6", "estudiante", "2026-11-10", "2026-11-05"),
                "fecha_devolucion", "La fecha de devolución debe ser posterior a la fecha de préstamo");
    }

    @Test
    void plazoExcedidoParaEstudianteEsInvalido() {
        assertUnError(validar("INF-0042", "20.345.678-6", "estudiante", "2026-11-10", "2026-11-18"),
                "fecha_devolucion", "El plazo excede el máximo permitido para el tipo de usuario");
    }

    @Test
    void plazoExcedidoParaFuncionarioEsInvalido() {
        assertUnError(validar("INF-0042", "20.345.678-6", "funcionario", "2026-11-10", "2026-11-21"),
                "fecha_devolucion", "El plazo excede el máximo permitido para el tipo de usuario");
    }

    @Test
    void plazoExcedidoParaDocenteEsInvalido() {
        assertUnError(validar("INF-0042", "20.345.678-6", "docente", "2026-11-10", "2026-11-25"),
                "fecha_devolucion", "El plazo excede el máximo permitido para el tipo de usuario");
    }

    @Test
    void conTipoInvalidoLaDevolucionSoloValidaFormato() {
        assertUnError(validar("INF-0042", "20.345.678-6", "alumno", "2026-11-10", "2026-12-15"),
                "tipo_usuario", "Tipo de usuario no válido");
    }

    @Test
    void conPrestamoInvalidoLaDevolucionSoloValidaFormato() {
        assertUnError(validar("INF-0042", "20.345.678-6", "estudiante", "2026-02-30", "2026-01-01"),
                "fecha_prestamo", "Formato de fecha no válido");
    }

    @Test
    void conPrestamoInvalidoSeReportaDevolucionConFormatoIncorrecto() {
        assertEquals(List.of(
                new ErrorCampo("fecha_prestamo", "Formato de fecha no válido"),
                new ErrorCampo("fecha_devolucion", "Formato de fecha no válido")
        ), validar("INF-0042", "20.345.678-6", "estudiante", "2026-02-30", "fecha"));
    }
}
