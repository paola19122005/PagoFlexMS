
package com.pagoflex.usuarios.exception;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.http.MockHttpInputMessage;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.FieldError;
import org.springframework.core.MethodParameter;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import static org.junit.jupiter.api.Assertions.*;

class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler handler;
    private MockHttpServletRequest request;

    @SuppressWarnings("unused")
    private void metodoPrueba(String valor) {
    }

    @BeforeEach
    void setUp() {
        handler = new GlobalExceptionHandler();
        request = new MockHttpServletRequest();
        request.setRequestURI("/api/usuarios");
    }

    @Test
    void handleValidation_devuelveBadRequestConDetalles() throws Exception {
        Object target = new Object();
        BeanPropertyBindingResult bindingResult =
                new BeanPropertyBindingResult(target, "usuario");
        bindingResult.addError(new FieldError(
                "usuario", "email", "correo inválido"
        ));

        MethodParameter parameter = new MethodParameter(
                GlobalExceptionHandlerTest.class.getDeclaredMethod(
                        "metodoPrueba", String.class
                ), 0
        );

        MethodArgumentNotValidException exception =
                new MethodArgumentNotValidException(parameter, bindingResult);

        var response = handler.handleValidation(exception, request);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("VALIDACION_FALLIDA", response.getBody().code());
        assertEquals("/api/usuarios", response.getBody().path());
        assertEquals(1, response.getBody().details().size());
        assertEquals("email", response.getBody().details().get(0).field());
        assertEquals("correo inválido", response.getBody().details().get(0).message());
    }

    @Test
    void handleTypeMismatch_devuelveParametroInvalido() throws Exception {
        MethodParameter parameter = new MethodParameter(
                GlobalExceptionHandlerTest.class.getDeclaredMethod(
                        "metodoPrueba", String.class
                ), 0
        );

        MethodArgumentTypeMismatchException exception =
                new MethodArgumentTypeMismatchException(
                        "abc", Long.class, "id", parameter,
                        new NumberFormatException()
                );

        var response = handler.handleTypeMismatch(exception, request);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("PARAMETRO_INVALIDO", response.getBody().code());
        assertTrue(response.getBody().message().contains("id"));
        assertNull(response.getBody().details());
    }

    @Test
    void handleNotReadable_devuelveJsonInvalido() {
        HttpMessageNotReadableException exception =
                new HttpMessageNotReadableException(
                        "JSON incorrecto",
                        new MockHttpInputMessage(new byte[0])
                );

        var response = handler.handleNotReadable(exception, request);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("JSON_INVALIDO", response.getBody().code());
        assertEquals(
                "El cuerpo de la solicitud no puede interpretarse correctamente",
                response.getBody().message()
        );
    }

    @Test
    void handleNotFound_devuelveUsuarioNoEncontrado() {
        var response = handler.handleNotFound(
                new UsuarioNoEncontradoException("Usuario inexistente"),
                request
        );

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("USUARIO_NO_ENCONTRADO", response.getBody().code());
        assertEquals("Usuario inexistente", response.getBody().message());
    }

    @Test
    void handleCredenciales_devuelveNoAutorizado() {
        var response = handler.handleCredenciales(
                new CredencialesInvalidasException("Contraseña incorrecta"),
                request
        );

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("CREDENCIALES_INVALIDAS", response.getBody().code());
        assertEquals("Contraseña incorrecta", response.getBody().message());
    }

    @Test
    void handleCuentaDeshabilitada_devuelveProhibido() {
        var response = handler.handleCuentaDeshabilitada(
                new CuentaDeshabilitadaException("Cuenta deshabilitada"),
                request
        );

        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("CUENTA_DESHABILITADA", response.getBody().code());
        assertEquals("Cuenta deshabilitada", response.getBody().message());
    }

    @Test
    void handleEmailDuplicado_devuelveConflicto() {
        var response = handler.handleEmailDuplicado(
                new EmailDuplicadoException("Correo registrado"),
                request
        );

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("EMAIL_DUPLICADO", response.getBody().code());
        assertEquals("Correo registrado", response.getBody().message());
    }

    @Test
    void handleRolInvalido_devuelveBadRequest() {
        var response = handler.handleRolInvalido(
                new RolInvalidoException("Rol inválido"),
                request
        );

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("ROL_INVALIDO", response.getBody().code());
        assertEquals("Rol inválido", response.getBody().message());
    }

    @Test
    void handleIllegalArgument_devuelveDatosInvalidos() {
        var response = handler.handleIllegalArgument(
                new IllegalArgumentException("Datos incorrectos"),
                request
        );

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("DATOS_INVALIDOS", response.getBody().code());
        assertEquals("Datos incorrectos", response.getBody().message());
    }

    @Test
    void handleDataIntegrity_devuelveConflictoDatos() {
        var response = handler.handleDataIntegrity(
                new DataIntegrityViolationException("Restricción"),
                request
        );

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("CONFLICTO_DATOS", response.getBody().code());
        assertEquals(
                "La operacion viola una restriccion de la base de datos",
                response.getBody().message()
        );
    }

    @Test
    void handleGeneric_devuelveErrorInterno() {
        var response = handler.handleGeneric(
                new Exception("Error inesperado"),
                request
        );

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("ERROR_INTERNO", response.getBody().code());
        assertEquals("Error interno del servidor", response.getBody().message());
        assertFalse(response.getBody().message().contains("Error inesperado"));
    }

    @Test
    void respuestasIncluyenTimestampEstadoYRuta() {
        var response = handler.handleIllegalArgument(
                new IllegalArgumentException("Error"),
                request
        );

        ErrorResponse body = response.getBody();

        assertNotNull(body);
        assertNotNull(body.timestamp());
        assertEquals(400, body.status());
        assertEquals("/api/usuarios", body.path());
    }
}
