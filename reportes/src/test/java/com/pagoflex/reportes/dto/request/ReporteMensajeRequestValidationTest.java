
package com.pagoflex.reportes.dto.request;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ReporteMensajeRequestValidationTest {

    private Validator validator;

    @BeforeEach
    void setUp() {
        validator = Validation.buildDefaultValidatorFactory().getValidator();
    }

    private ReporteMensajeRequest valido() {
        return new ReporteMensajeRequest(
                5L,
                "USUARIO",
                "Necesito ayuda",
                "06-12-2026"
        );
    }

    @Test
    void validarRequestCorrecto() {
        assertTrue(validator.validate(valido()).isEmpty());
    }

    @Test
    void validarIdRemitenteNulo() {
        ReporteMensajeRequest request = valido();
        request.setIdRemitente(null);

        assertFalse(validator.validate(request).isEmpty());
    }

    @Test
    void validarRolVacio() {
        ReporteMensajeRequest request = valido();
        request.setRolRemitente("");

        assertFalse(validator.validate(request).isEmpty());
    }

    @Test
    void validarRolExcedeLimite() {
        ReporteMensajeRequest request = valido();
        request.setRolRemitente("A".repeat(21));

        assertFalse(validator.validate(request).isEmpty());
    }

    @Test
    void validarContenidoVacio() {
        ReporteMensajeRequest request = valido();
        request.setContenido("");

        assertFalse(validator.validate(request).isEmpty());
    }

    @Test
    void validarContenidoExcedeLimite() {
        ReporteMensajeRequest request = valido();
        request.setContenido("A".repeat(4001));

        assertFalse(validator.validate(request).isEmpty());
    }

    @Test
    void validarFechaHoraVacia() {
        ReporteMensajeRequest request = valido();
        request.setFechaHora("");

        assertFalse(validator.validate(request).isEmpty());
    }

    @Test
    void validarFechaHoraExcedeLimite() {
        ReporteMensajeRequest request = valido();
        request.setFechaHora("A".repeat(31));

        assertFalse(validator.validate(request).isEmpty());
    }
}
