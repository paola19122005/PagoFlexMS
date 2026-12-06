package com.pagoflex.agente.dto;

import com.pagoflex.agente.dto.request.ConversacionEstadoRequest;
import com.pagoflex.agente.dto.request.ConversacionRegistroRequest;
import com.pagoflex.agente.dto.request.MensajeRegistroRequest;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DtoValidationTest {

    private static ValidatorFactory factory;
    private static Validator validator;

    @BeforeAll
    static void configurarValidador() {
        factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @AfterAll
    static void cerrarValidador() {
        factory.close();
    }

    @Test
    void conversacionRegistroRequestValidoNoTieneErrores() {
        ConversacionRegistroRequest request = new ConversacionRegistroRequest();
        request.setIdUsuario(1L);
        request.setFechaCreacion("06-12-2026 10:30");
        request.setEstado("PENDIENTE");

        assertTrue(validator.validate(request).isEmpty());
    }

    @Test
    void conversacionRegistroRequestInvalidoDetectaCampos() {
        ConversacionRegistroRequest request = new ConversacionRegistroRequest();
        request.setIdUsuario(0L);
        request.setFechaCreacion("");
        request.setEstado("ESTADO_DEMASIADO_LARGO");

        assertFalse(validator.validate(request).isEmpty());
        assertTrue(validator.validate(request).stream()
                .anyMatch(error -> error.getPropertyPath().toString()
                        .equals("idUsuario")));
        assertTrue(validator.validate(request).stream()
                .anyMatch(error -> error.getPropertyPath().toString()
                        .equals("fechaCreacion")));
    }

    @Test
    void conversacionEstadoRequestValidoNoTieneErrores() {
        ConversacionEstadoRequest request = new ConversacionEstadoRequest();
        request.setEstado("ACTIVA");

        assertTrue(validator.validate(request).isEmpty());
    }

    @Test
    void conversacionEstadoRequestConEstadoVacioEsInvalido() {
        ConversacionEstadoRequest request = new ConversacionEstadoRequest();
        request.setEstado("");

        assertFalse(validator.validate(request).isEmpty());
    }

    @Test
    void mensajeRegistroRequestValidoNoTieneErrores() {
        MensajeRegistroRequest request = new MensajeRegistroRequest();
        request.setIdRemitente(1L);
        request.setRolRemitente("USUARIO");
        request.setContenido("Hola, necesito ayuda.");
        request.setFechaHora("06-12-2026 10:30");

        assertTrue(validator.validate(request).isEmpty());
    }

    @Test
    void mensajeRegistroRequestInvalidoDetectaCampos() {
        MensajeRegistroRequest request = new MensajeRegistroRequest();
        request.setIdRemitente(0L);
        request.setRolRemitente("");
        request.setContenido("");
        request.setFechaHora("");

        assertFalse(validator.validate(request).isEmpty());

        assertEquals(4, validator.validate(request).size());
    }
}