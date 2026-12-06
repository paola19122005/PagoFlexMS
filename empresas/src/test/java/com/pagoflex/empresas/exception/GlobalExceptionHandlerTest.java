
package com.pagoflex.empresas.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler handler;
    private HttpServletRequest request;

    @BeforeEach
    void setUp() {
        handler = new GlobalExceptionHandler();
        request = mock(HttpServletRequest.class);

        when(request.getRequestURI()).thenReturn("/api/empresas");
    }

    @Test
    void handleNoEncontrada_debeRetornar404() {
        EmpresaNoEncontradaException exception =
                new EmpresaNoEncontradaException("Empresa no encontrada");

        ResponseEntity<ErrorResponse> response =
                handler.handleNoEncontrada(exception, request);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(404, response.getBody().getStatus());
        assertEquals("/api/empresas", response.getBody().getPath());
    }

    @Test
    void handleDuplicada_debeRetornar409() {
        EmpresaDuplicadaException exception =
                new EmpresaDuplicadaException("La empresa ya existe");

        ResponseEntity<ErrorResponse> response =
                handler.handleDuplicada(exception, request);

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(409, response.getBody().getStatus());
        assertEquals("/api/empresas", response.getBody().getPath());
    }

    @Test
    void handleValidation_debeRetornar400ConDetalles() {
        BeanPropertyBindingResult bindingResult =
                new BeanPropertyBindingResult(new Object(), "request");

        bindingResult.addError(
                new FieldError(
                        "request",
                        "email",
                        "El correo no es válido"
                )
        );

        MethodArgumentNotValidException exception =
                new MethodArgumentNotValidException(null, bindingResult);

        ResponseEntity<ErrorResponse> response =
                handler.handleValidation(exception, request);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(400, response.getBody().getStatus());
        assertNotNull(response.getBody().getDetails());
        assertEquals(1, response.getBody().getDetails().size());
        assertEquals("email", response.getBody().getDetails().get(0).getField());
    }

    @Test
    void handleValidation_sinErroresDeCampo_debeRetornarListaVacia() {
        BeanPropertyBindingResult bindingResult =
                new BeanPropertyBindingResult(new Object(), "request");

        MethodArgumentNotValidException exception =
                new MethodArgumentNotValidException(null, bindingResult);

        ResponseEntity<ErrorResponse> response =
                handler.handleValidation(exception, request);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertNotNull(response.getBody().getDetails());
        assertTrue(response.getBody().getDetails().isEmpty());
    }

    @Test
    void handleGeneric_debeRetornar500() {
        Exception exception = new Exception("Error interno de prueba");

        ResponseEntity<ErrorResponse> response =
                handler.handleGeneric(exception, request);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(500, response.getBody().getStatus());
        assertEquals("/api/empresas", response.getBody().getPath());
    }
}
