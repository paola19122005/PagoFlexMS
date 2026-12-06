
package com.pagoflex.empresas.exception;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ErrorResponseTest {

    @Test
    void constructor_debeAsignarTodosLosCampos() {
        LocalDateTime timestamp = LocalDateTime.now();
        List<ErrorDetail> details = List.of(
                new ErrorDetail("email", "Correo inválido")
        );

        ErrorResponse response = new ErrorResponse(
                timestamp,
                400,
                "VALIDATION_ERROR",
                "Bad Request",
                "Los datos enviados no son válidos",
                "/api/empresas",
                details
        );

        assertEquals(timestamp, response.getTimestamp());
        assertEquals(400, response.getStatus());
        assertEquals("VALIDATION_ERROR", response.getCode());
        assertEquals("Bad Request", response.getError());
        assertEquals("Los datos enviados no son válidos", response.getMessage());
        assertEquals("/api/empresas", response.getPath());
        assertEquals(details, response.getDetails());
    }

    @Test
    void constructor_debeAceptarDetailsNulos() {
        ErrorResponse response = new ErrorResponse(
                null,
                500,
                "INTERNAL_ERROR",
                "Internal Server Error",
                "Error interno",
                "/api/empresas",
                null
        );

        assertNull(response.getTimestamp());
        assertNull(response.getDetails());
        assertEquals(500, response.getStatus());
    }
}
