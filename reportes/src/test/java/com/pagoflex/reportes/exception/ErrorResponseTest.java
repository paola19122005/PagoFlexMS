
package com.pagoflex.reportes.exception;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class ErrorResponseTest {

    @Test
    void constructor_guardaTodosLosCampos() {
        LocalDateTime timestamp = LocalDateTime.of(2026, 12, 6, 10, 30);
        List<ErrorDetail> details = List.of(
                new ErrorDetail("tipo", "El tipo es obligatorio")
        );

        ErrorResponse response = new ErrorResponse(
                timestamp,
                400,
                "DATOS_INVALIDOS",
                "Bad Request",
                "Datos incorrectos",
                "/api/reportes",
                details
        );

        assertEquals(timestamp, response.getTimestamp());
        assertEquals(400, response.getStatus());
        assertEquals("DATOS_INVALIDOS", response.getCode());
        assertEquals("Bad Request", response.getError());
        assertEquals("Datos incorrectos", response.getMessage());
        assertEquals("/api/reportes", response.getPath());
        assertEquals(details, response.getDetails());
    }

    @Test
    void constructor_aceptaDetallesNulos() {
        ErrorResponse response = new ErrorResponse(
                LocalDateTime.now(),
                500,
                "ERROR_INTERNO",
                "Internal Server Error",
                "Error interno del servidor",
                "/api/reportes",
                null
        );

        assertNull(response.getDetails());
        assertEquals(500, response.getStatus());
    }

    @Test
    void constructor_aceptaListaDeDetallesVacia() {
        List<ErrorDetail> details = List.of();

        ErrorResponse response = new ErrorResponse(
                LocalDateTime.now(),
                400,
                "VALIDACION_ERROR",
                "Bad Request",
                "Existen errores de validación",
                "/api/reportes",
                details
        );

        assertEquals(0, response.getDetails().size());
    }
}
