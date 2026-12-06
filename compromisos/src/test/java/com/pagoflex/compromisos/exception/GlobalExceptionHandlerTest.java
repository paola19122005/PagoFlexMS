
package com.pagoflex.compromisos.exception;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.FieldError;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler crearHandler() {
        return new GlobalExceptionHandler();
    }

    private MockHttpServletRequest crearRequest() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRequestURI("/api/compromisos");
        return request;
    }

    @Test
    void handleNotFound() {
        var response = crearHandler().handleNotFound(
                new CompromisoNoEncontradoException("no"),
                crearRequest()
        );

        assertEquals(404, response.getStatusCode().value());
        assertEquals("COMPROMISO_NO_ENCONTRADO", response.getBody().code());
    }

    @Test
    void handleOrigenConflict() {
        var response = crearHandler().handleOrigenDatosInconsistentes(
                new OrigenDatosInconsistentesException("msg"),
                crearRequest()
        );

        assertEquals(409, response.getStatusCode().value());
        assertEquals("ORIGEN_DATOS_INCONSISTENTES", response.getBody().code());
    }

    @Test
    void handleIllegalArgument() {
        var response = crearHandler().handleIllegalArgument(
                new IllegalArgumentException("msg"),
                crearRequest()
        );

        assertEquals(400, response.getStatusCode().value());
        assertEquals("DATOS_INVALIDOS", response.getBody().code());
    }

    @Test
    void handleValidation() {
        BeanPropertyBindingResult bindingResult =
                new BeanPropertyBindingResult(new Object(), "obj");

        org.springframework.web.bind.MethodArgumentNotValidException ex =
                new org.springframework.web.bind.MethodArgumentNotValidException(
                        new org.springframework.core.MethodParameter(
                                org.springframework.web.method.HandlerMethod.class.getDeclaredMethods()[0],
                                -1
                        ),
                        bindingResult
                );

        var response = crearHandler().handleValidation(ex, crearRequest());

        assertEquals(400, response.getStatusCode().value());
        assertEquals("VALIDACION_FALLIDA", response.getBody().code());
    }

    @Test
    void handleValidationConErroresDeCampos() {
        BeanPropertyBindingResult bindingResult =
                new BeanPropertyBindingResult(new Object(), "compromiso");

        bindingResult.addError(
                new FieldError(
                        "compromiso",
                        "concepto",
                        "El concepto es obligatorio"
                )
        );

        org.springframework.web.bind.MethodArgumentNotValidException ex =
                new org.springframework.web.bind.MethodArgumentNotValidException(
                        new org.springframework.core.MethodParameter(
                                org.springframework.web.method.HandlerMethod.class.getDeclaredMethods()[0],
                                -1
                        ),
                        bindingResult
                );

        var response = crearHandler().handleValidation(ex, crearRequest());

        assertEquals(400, response.getStatusCode().value());
        assertEquals("VALIDACION_FALLIDA", response.getBody().code());
        assertNotNull(response.getBody().details());
        assertEquals(1, response.getBody().details().size());
        assertEquals("concepto", response.getBody().details().get(0).field());
        assertEquals(
                "El concepto es obligatorio",
                response.getBody().details().get(0).message()
        );
    }

    @Test
    void handleTypeMismatch() {
        org.springframework.web.method.annotation.MethodArgumentTypeMismatchException ex =
                new org.springframework.web.method.annotation.MethodArgumentTypeMismatchException(
                        "x", String.class, "id", null, new RuntimeException()
                );

        var response = crearHandler().handleTypeMismatch(ex, crearRequest());

        assertEquals(400, response.getStatusCode().value());
        assertEquals("PARAMETRO_INVALIDO", response.getBody().code());
    }

    @Test
    void handleNotReadable() {
        var response = crearHandler().handleNotReadable(
                new org.springframework.http.converter.HttpMessageNotReadableException(
                        "msg",
                        (org.springframework.http.HttpInputMessage) null
                ),
                crearRequest()
        );

        assertEquals(400, response.getStatusCode().value());
        assertEquals("JSON_INVALIDO", response.getBody().code());
    }

    @Test
    void handleEstadoNoEncontrado() {
        var response = crearHandler().handleEstadoNoEncontrado(
                new EstadoNoEncontradoException("msg"),
                crearRequest()
        );

        assertEquals(400, response.getStatusCode().value());
        assertEquals("ESTADO_NO_ENCONTRADO", response.getBody().code());
    }

    @Test
    void handleMotivoNoEncontrado() {
        var response = crearHandler().handleMotivoNoEncontrado(
                new MotivoAnulacionNoEncontradoException("msg"),
                crearRequest()
        );

        assertEquals(500, response.getStatusCode().value());
        assertEquals("ERROR_CONFIGURACION_CATALOGO", response.getBody().code());
    }

    @Test
    void handleYaAnulado() {
        var response = crearHandler().handleYaAnulado(
                new CompromisoYaAnuladoException("msg"),
                crearRequest()
        );

        assertEquals(409, response.getStatusCode().value());
        assertEquals("COMPROMISO_YA_ANULADO", response.getBody().code());
    }

    @Test
    void handleViolacionIntegridad() {
        ViolacionIntegridadException exception =
                new ViolacionIntegridadException(
                        "COMPROMISO_DUPLICADO",
                        "El compromiso ya existe",
                        null
                );

        var response = crearHandler().handleViolacionIntegridad(
                exception,
                crearRequest()
        );

        assertEquals(409, response.getStatusCode().value());
        assertEquals("COMPROMISO_DUPLICADO", response.getBody().code());
        assertEquals("El compromiso ya existe", response.getBody().message());
    }

    @Test
    void handleErrorConfiguracion() {
        var response = crearHandler().handleErrorConfiguracion(
                new ErrorConfiguracionCatalogoException("Error de catálogo"),
                crearRequest()
        );

        assertEquals(500, response.getStatusCode().value());
        assertEquals("ERROR_CONFIGURACION_CATALOGO", response.getBody().code());
    }

    @Test
    void handlePersistencia() {
        var response = crearHandler().handlePersistencia(
                new CompromisoPersistenciaException("msg", new RuntimeException()),
                crearRequest()
        );

        assertEquals(500, response.getStatusCode().value());
        assertEquals("ERROR_PERSISTENCIA", response.getBody().code());
    }

    @Test
    void handleGeneric() {
        var response = crearHandler().handleGeneric(
                new RuntimeException("msg"),
                crearRequest()
        );

        assertEquals(500, response.getStatusCode().value());
        assertEquals("ERROR_INTERNO", response.getBody().code());
    }
}
