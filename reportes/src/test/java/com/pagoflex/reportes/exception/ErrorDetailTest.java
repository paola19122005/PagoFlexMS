
package com.pagoflex.reportes.exception;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ErrorDetailTest {

    @Test
    void constructor_guardaCampoYMensaje() {
        ErrorDetail detail = new ErrorDetail("email", "Formato inválido");

        assertEquals("email", detail.getField());
        assertEquals("Formato inválido", detail.getMessage());
    }

    @Test
    void constructor_aceptaValoresNulos() {
        ErrorDetail detail = new ErrorDetail(null, null);

        assertEquals(null, detail.getField());
        assertEquals(null, detail.getMessage());
    }
}
