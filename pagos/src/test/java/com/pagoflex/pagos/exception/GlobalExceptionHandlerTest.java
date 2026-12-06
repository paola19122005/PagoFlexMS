package com.pagoflex.pagos.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.BindingResult;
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
        when(request.getRequestURI()).thenReturn("/api/pagos");
    }

    @Test
    void manejaIllegalArgument() {
        var response = handler.handleIllegalArgument(
                new IllegalArgumentException("Dato inválido"), request);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("DATOS_INVALIDOS", response.getBody().code());
        assertEquals("/api/pagos", response.getBody().path());
    }

    @Test
    void manejaValidacionConFieldErrors() {
        BindingResult bindingResult = new BeanPropertyBindingResult(new Object(), "request");
        bindingResult.addError(new FieldError("request", "usuarioId", "debe ser positivo"));

        MethodArgumentNotValidException exception =
                new MethodArgumentNotValidException(null, bindingResult);

        var response = handler.handleValidation(exception, request);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("VALIDACION_FALLIDA", response.getBody().code());
        assertEquals(1, response.getBody().details().size());
        assertEquals("usuarioId", response.getBody().details().get(0).field());
        assertEquals("debe ser positivo", response.getBody().details().get(0).message());
    }

    @Test
    void manejaTypeMismatch() {
        MethodArgumentTypeMismatchException exception =
                new MethodArgumentTypeMismatchException("abc", Long.class, "id", null, null);

        var response = handler.handleTypeMismatch(exception, request);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("PARAMETRO_INVALIDO", response.getBody().code());
        assertTrue(response.getBody().message().contains("id"));
    }

    @Test
    void manejaNotReadable() {
        var exception = new HttpMessageNotReadableException(
        "JSON incorrecto",
        mock(HttpInputMessage.class)
        );

        var response = handler.handleNotReadable(exception, request);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("JSON_INVALIDO", response.getBody().code());
    }

    @Test
    void manejaPagoNoEncontrado() {
        var response = handler.handlePagoNoEncontrado(
                new PagoNoEncontradoException("Pago inexistente"), request);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals("PAGO_NO_ENCONTRADO", response.getBody().code());
    }

    @Test
    void manejaComprobanteNoEncontrado() {
        var response = handler.handleComprobanteNoEncontrado(
                new ComprobanteNoEncontradoException("Comprobante inexistente"), request);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals("COMPROBANTE_NO_ENCONTRADO", response.getBody().code());
    }

    @Test
    void manejaCompromisoNoEncontrado() {
        var response = handler.handleCompromisoNoEncontrado(
                new CompromisoNoEncontradoException("Compromiso inexistente"), request);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals("COMPROMISO_NO_ENCONTRADO", response.getBody().code());
    }

    @Test
    void manejaUsuarioNoEncontrado() {
        var response = handler.handleUsuarioNoEncontrado(
                new UsuarioNoEncontradoException("Usuario inexistente"), request);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals("USUARIO_NO_ENCONTRADO", response.getBody().code());
    }

    @Test
    void manejaPagoDuplicado() {
        var response = handler.handlePagoDuplicado(
                new PagoDuplicadoException("Pago duplicado"), request);

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertEquals("PAGO_DUPLICADO", response.getBody().code());
    }

    @Test
    void manejaFolioDuplicado() {
        var response = handler.handleFolioDuplicado(
                new FolioDuplicadoException("Folio duplicado"), request);

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertEquals("FOLIO_DUPLICADO", response.getBody().code());
    }

    @Test
    void manejaUsuarioInactivo() {
        var response = handler.handleUsuarioInactivo(
                new UsuarioInactivoException("Usuario inactivo"), request);

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertEquals("USUARIO_INACTIVO", response.getBody().code());
    }

    @Test
    void manejaEstadoCompromisoInvalido() {
        var response = handler.handleEstadoCompromisoInvalido(
                new EstadoCompromisoInvalidoException("Estado inválido"), request);

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertEquals("ESTADO_COMPROMISO_INVALIDO", response.getBody().code());
    }

    @Test
    void manejaComunicacionServicio() {
        var response = handler.handleComunicacionServicio(
                new ComunicacionServicioException("Servicio no disponible"), request);

        assertEquals(HttpStatus.BAD_GATEWAY, response.getStatusCode());
        assertEquals("ERROR_COMUNICACION_SERVICIO", response.getBody().code());
    }

    @Test
    void manejaExcepcionGenerica() {
        var response = handler.handleGeneric(
                new RuntimeException("Error interno"), request);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertEquals("ERROR_INTERNO", response.getBody().code());
        assertEquals("Error interno del servidor", response.getBody().message());
    }
}