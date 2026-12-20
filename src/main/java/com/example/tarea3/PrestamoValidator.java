package com.example.tarea3;

import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

@Component
public class PrestamoValidator {

    public List<ErrorCampo> validar(String cadena, LocalDate hoy) {
        throw new UnsupportedOperationException("Sin implementar");
    }
}
