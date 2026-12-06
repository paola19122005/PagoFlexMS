package com.pagoflex.usuarios.dto.request;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class UsuarioDtoValidationTest {

    private static ValidatorFactory factory;
    private static Validator validator;

    @BeforeAll
    static void setUp() {
        factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @AfterAll
    static void tearDown() {
        factory.close();
    }

    @Test
    void usuarioActivoRequest_activoNulo_esInvalido() {
        UsuarioActivoRequest request = new UsuarioActivoRequest();

        assertFalse(validator.validate(request).isEmpty());
    }

    @Test
    void usuarioCambioContrasenaRequest_camposVacios_esInvalido() {
        UsuarioCambioContrasenaRequest request = new UsuarioCambioContrasenaRequest();

        assertFalse(validator.validate(request).isEmpty());
    }

    @Test
    void usuarioLoginRequest_camposVacios_esInvalido() {
        UsuarioLoginRequest request = new UsuarioLoginRequest();

        assertFalse(validator.validate(request).isEmpty());
    }

    @Test
    void usuarioPerfilRequest_camposOpcionalesVacios_esValido() {
        UsuarioPerfilRequest request = new UsuarioPerfilRequest();

        assertTrue(validator.validate(request).isEmpty());
    }

    @Test
    void usuarioRegistroRequest_camposObligatoriosVacios_esInvalido() {
        UsuarioRegistroRequest request = new UsuarioRegistroRequest();

        assertFalse(validator.validate(request).isEmpty());
    }

    @Test
    void usuarioResetContrasenaRequest_camposVacios_esInvalido() {
        UsuarioResetContrasenaRequest request = new UsuarioResetContrasenaRequest();

        assertFalse(validator.validate(request).isEmpty());
    }

    @Test
    void usuarioRolRequest_rolVacio_esInvalido() {
        UsuarioRolRequest request = new UsuarioRolRequest();

        assertFalse(validator.validate(request).isEmpty());
    }

    @Test
    void usuarioVerificarRespuestaRequest_camposVacios_esInvalido() {
        UsuarioVerificarRespuestaRequest request = new UsuarioVerificarRespuestaRequest();

        assertFalse(validator.validate(request).isEmpty());
    }
}