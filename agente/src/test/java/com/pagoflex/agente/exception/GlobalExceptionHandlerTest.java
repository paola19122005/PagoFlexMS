package com.pagoflex.agente.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.http.HttpInputMessage;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler handler;
    private HttpServletRequest request;

    @BeforeEach
    void setUp() {
        handler = new GlobalExceptionHandler();
        request = mock(HttpServletRequest.class);

        when(request.getRequestURI()).thenReturn("/api/conversaciones/1");
    }

    @Test
    void handleValidationDevuelveBadRequestConDetalles() {
        Object target = new Object();
        BeanPropertyBindingResult bindingResult =
                new BeanPropertyBindingResult(target, "request");

        bindingResult.addError(new FieldError(
                "request",
                "idUsuario",
                0L,
                false,
                null,
                null,
                "debe ser mayor que 0"
        ));

        MethodArgumentNotValidException exception =
                new MethodArgumentNotValidException(null, bindingResult);

        ResponseEntity<ErrorResponse> response =
                handler.handleValidation(exception, request);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("VALIDACION_FALLIDA", response.getBody().code());
        assertEquals("/api/conversaciones/1", response.getBody().path());
        assertEquals(400, response.getBody().status());
        assertEquals(1, response.getBody().details().size());
        assertEquals("idUsuario", response.getBody().details().get(0).field());
    }

    @Test
    void handleValidationSinErroresDevuelveDetallesVacios() {
        BeanPropertyBindingResult bindingResult =
                new BeanPropertyBindingResult(new Object(), "request");

        MethodArgumentNotValidException exception =
                new MethodArgumentNotValidException(null, bindingResult);

        ResponseEntity<ErrorResponse> response =
                handler.handleValidation(exception, request);

        assertNotNull(response.getBody());
        assertTrue(response.getBody().details().isEmpty());
    }

    @Test
    void handleTypeMismatchDevuelveParametroInvalido() {
        MethodArgumentTypeMismatchException exception =
                new MethodArgumentTypeMismatchException(
                        "abc",
                        Long.class,
                        "id",
                        null,
                        new IllegalArgumentException("Formato incorrecto")
                );

        ResponseEntity<ErrorResponse> response =
                handler.handleTypeMismatch(exception, request);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("PARAMETRO_INVALIDO", response.getBody().code());
        assertEquals("El parametro id tiene un formato invalido",
                response.getBody().message());
        assertEquals("/api/conversaciones/1", response.getBody().path());
        assertNull(response.getBody().details());
    }

    @Test
    void handleNotReadableDevuelveJsonInvalido() {
        HttpMessageNotReadableException exception =
                new HttpMessageNotReadableException(
                        "JSON incorrecto",
                        new RuntimeException("Error de lectura"),
                        mock(HttpInputMessage.class)
                );

        ResponseEntity<ErrorResponse> response =
                handler.handleNotReadable(exception, request);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("JSON_INVALIDO", response.getBody().code());
        assertEquals(
                "El cuerpo de la solicitud no puede interpretarse correctamente",
                response.getBody().message()
        );
        assertNull(response.getBody().details());
    }

    @Test
    void handleNotFoundDevuelveConversacionNoEncontrada() {
        ConversacionNoEncontradaException exception =
                new ConversacionNoEncontradaException("Conversación 1 no encontrada");

        ResponseEntity<ErrorResponse> response =
                handler.handleNotFound(exception, request);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals("CONVERSACION_NO_ENCONTRADA", response.getBody().code());
        assertEquals("Conversación 1 no encontrada", response.getBody().message());
    }

    @Test
    void handleIllegalArgumentDevuelveDatosInvalidos() {
        IllegalArgumentException exception =
                new IllegalArgumentException("El estado no es válido");

        ResponseEntity<ErrorResponse> response =
                handler.handleIllegalArgument(exception, request);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("DATOS_INVALIDOS", response.getBody().code());
        assertEquals("El estado no es válido", response.getBody().message());
    }

    @Test
    void handleGenericDevuelveErrorInterno() {
        Exception exception = new Exception("Error privado");

        ResponseEntity<ErrorResponse> response =
                handler.handleGeneric(exception, request);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertEquals("ERROR_INTERNO", response.getBody().code());
        assertEquals("Error interno del servidor", response.getBody().message());
        assertNull(response.getBody().details());
        assertFalse(response.getBody().message().contains("Error privado"));
    }
}