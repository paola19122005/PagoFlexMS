
package com.pagoflex.reportes.dto.request;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ReporteEstadoRequestValidationTest {

    private Validator validator;

    @BeforeEach
    void setUp() {
        validator = Validation.buildDefaultValidatorFactory().getValidator();
    }

    @Test
    void validarEstadoCorrecto() {
        ReporteEstadoRequest request =
                new ReporteEstadoRequest("FINALIZADO");

        assertTrue(validator.validate(request).isEmpty());
    }

    @Test
    void validarEstadoNulo() {
        ReporteEstadoRequest request =
                new ReporteEstadoRequest(null);

        assertFalse(validator.validate(request).isEmpty());
    }

    @Test
    void validarEstadoVacio() {
        ReporteEstadoRequest request =
                new ReporteEstadoRequest("");

        assertFalse(validator.validate(request).isEmpty());
    }

    @Test
    void validarEstadoSoloEspacios() {
        ReporteEstadoRequest request =
                new ReporteEstadoRequest("   ");

        assertFalse(validator.validate(request).isEmpty());
    }
}
