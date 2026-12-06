
package com.pagoflex.reportes.dto.request;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ReporteRegistroRequestValidationTest {

    private Validator validator;

    @BeforeEach
    void setUp() {
        validator = Validation.buildDefaultValidatorFactory().getValidator();
    }

    private ReporteRegistroRequest valido() {
        return new ReporteRegistroRequest(
                "Problema",
                "CP-001",
                "Error en el pago",
                "06-12-2026",
                5L
        );
    }

    @Test
    void validarRequestCorrecto() {
        assertTrue(validator.validate(valido()).isEmpty());
    }

    @Test
    void validarTipoVacio() {
        ReporteRegistroRequest request = valido();
        request.setTipo("");

        assertFalse(validator.validate(request).isEmpty());
    }

    @Test
    void validarTipoNulo() {
        ReporteRegistroRequest request = valido();
        request.setTipo(null);

        assertFalse(validator.validate(request).isEmpty());
    }

    @Test
    void validarTipoExcedeLimite() {
        ReporteRegistroRequest request = valido();
        request.setTipo("A".repeat(101));

        assertFalse(validator.validate(request).isEmpty());
    }

    @Test
    void validarCompromisoVacio() {
        ReporteRegistroRequest request = valido();
        request.setCompromiso("");

        assertFalse(validator.validate(request).isEmpty());
    }

    @Test
    void validarCompromisoExcedeLimite() {
        ReporteRegistroRequest request = valido();
        request.setCompromiso("A".repeat(101));

        assertFalse(validator.validate(request).isEmpty());
    }

    @Test
    void validarDescripcionVacia() {
        ReporteRegistroRequest request = valido();
        request.setDescripcion("");

        assertFalse(validator.validate(request).isEmpty());
    }

    @Test
    void validarDescripcionExcedeLimite() {
        ReporteRegistroRequest request = valido();
        request.setDescripcion("A".repeat(256));

        assertFalse(validator.validate(request).isEmpty());
    }

    @Test
    void validarFechaVacia() {
        ReporteRegistroRequest request = valido();
        request.setFecha("");

        assertFalse(validator.validate(request).isEmpty());
    }

    @Test
    void validarFechaExcedeLimite() {
        ReporteRegistroRequest request = valido();
        request.setFecha("A".repeat(21));

        assertFalse(validator.validate(request).isEmpty());
    }

    @Test
    void validarIdUsuarioNulo() {
        ReporteRegistroRequest request = valido();
        request.setIdUsuario(null);

        assertFalse(validator.validate(request).isEmpty());
    }
}
