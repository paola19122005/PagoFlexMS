
package com.pagoflex.reportes.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.*;

class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler handler;
    private HttpServletRequest request;

    @BeforeEach
    void setUp() {
        handler = new GlobalExceptionHandler();
        request = mock(HttpServletRequest.class);
        when(request.getRequestURI()).thenReturn("/api/reportes/5");
    }

    @Test
    void handleReporteNoEncontrado_devuelveNotFound() {
        ReporteNoEncontradoException exception =
                new ReporteNoEncontradoException("Reporte no encontrado: 5");

        ResponseEntity<ErrorResponse> response =
                handler.handleReporteNoEncontrado(exception, request);

        assertEquals(404, response.getStatusCode().value());
        assertEquals("REPORTE_NO_ENCONTRADO", response.getBody().getCode());
        assertEquals("Not Found", response.getBody().getError());
        assertEquals("Reporte no encontrado: 5", response.getBody().getMessage());
        assertEquals("/api/reportes/5", response.getBody().getPath());
        assertNull(response.getBody().getDetails());
    }

    @Test
    void handleIllegalArgument_devuelveBadRequest() {
        IllegalArgumentException exception =
                new IllegalArgumentException("Estado inválido");

        ResponseEntity<ErrorResponse> response =
                handler.handleIllegalArgument(exception, request);

        assertEquals(400, response.getStatusCode().value());
        assertEquals("DATOS_INVALIDOS", response.getBody().getCode());
        assertEquals("Bad Request", response.getBody().getError());
        assertEquals("Estado inválido", response.getBody().getMessage());
        assertEquals("/api/reportes/5", response.getBody().getPath());
        assertNull(response.getBody().getDetails());
    }

    @Test
    void handleGeneric_devuelveInternalServerError() {
        RuntimeException exception = new RuntimeException("Error privado");

        ResponseEntity<ErrorResponse> response =
                handler.handleGeneric(exception, request);

        assertEquals(500, response.getStatusCode().value());
        assertEquals("ERROR_INTERNO", response.getBody().getCode());
        assertEquals("Internal Server Error", response.getBody().getError());
        assertEquals("Error interno del servidor", response.getBody().getMessage());
        assertEquals("/api/reportes/5", response.getBody().getPath());
        assertNull(response.getBody().getDetails());
    }
}
