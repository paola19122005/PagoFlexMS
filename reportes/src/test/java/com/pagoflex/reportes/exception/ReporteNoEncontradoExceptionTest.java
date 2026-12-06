
package com.pagoflex.reportes.exception;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ReporteNoEncontradoExceptionTest {

    @Test
    void constructor_guardaMensaje() {
        ReporteNoEncontradoException exception =
                new ReporteNoEncontradoException("Reporte no encontrado: 10");

        assertEquals("Reporte no encontrado: 10", exception.getMessage());
    }

    @Test
    void constructor_aceptaMensajeNulo() {
        ReporteNoEncontradoException exception =
                new ReporteNoEncontradoException(null);

        assertEquals(null, exception.getMessage());
    }
}
