package com.example.tarea3;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.List;

// Los campos null no se envían: la respuesta válida no lleva "errores" y la inválida no lleva "mensaje"
@JsonInclude(JsonInclude.Include.NON_NULL)
public record RespuestaValidacion(boolean valido, String mensaje, List<ErrorCampo> errores, String timestamp) {
}
