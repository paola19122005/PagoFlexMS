
package com.pagoflex.empresas.exception;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ErrorDetailTest {

    @Test
    void constructor_debeAsignarFieldYMessage() {
        ErrorDetail detail = new ErrorDetail("email", "El correo no es válido");

        assertEquals("email", detail.getField());
        assertEquals("El correo no es válido", detail.getMessage());
    }

    @Test
    void constructor_debeAceptarValoresNulos() {
        ErrorDetail detail = new ErrorDetail(null, null);

        assertNull(detail.getField());
        assertNull(detail.getMessage());
    }
}
