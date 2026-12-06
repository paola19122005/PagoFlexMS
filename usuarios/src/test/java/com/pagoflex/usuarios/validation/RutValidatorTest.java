
package com.pagoflex.usuarios.validation;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RutValidatorTest {

    @Test
    void esValido_rutConPuntosYGuion() {
        assertTrue(RutValidator.esValido("12.345.678-5"));
    }

    @Test
    void esValido_rutSinPuntos() {
        assertTrue(RutValidator.esValido("12345678-5"));
    }

    @Test
    void esValido_rutSinPuntosNiGuion() {
        assertTrue(RutValidator.esValido("123456785"));
    }

    @Test
    void esValido_rutConDigitoVerificadorK() {
        assertTrue(RutValidator.esValido("1.000.005-K"));
    }

    @Test
    void esValido_rutNuloDevuelveFalse() {
        assertFalse(RutValidator.esValido(null));
    }

    @Test
    void esValido_rutDemasiadoCortoDevuelveFalse() {
        assertFalse(RutValidator.esValido("1234567"));
    }

    @Test
    void esValido_rutDemasiadoLargoDevuelveFalse() {
        assertFalse(RutValidator.esValido("1234567890"));
    }

    @Test
    void esValido_cuerpoConLetrasDevuelveFalse() {
        assertFalse(RutValidator.esValido("12A45678-5"));
    }

    @Test
    void esValido_digitoVerificadorInvalidoDevuelveFalse() {
        assertFalse(RutValidator.esValido("12.345.678-9"));
    }

    @Test
    void esValido_cuerpoCompuestoSoloPorCerosDevuelveFalse() {
        assertFalse(RutValidator.esValido("00.000.000-0"));
    }

    @Test
    void esValido_digitoVerificadorConLetraInvalidaDevuelveFalse() {
        assertFalse(RutValidator.esValido("12.345.678-X"));
    }

    @Test
    void esValido_aceptaEspaciosEnElFormato() {
        assertTrue(RutValidator.esValido("12 345 678-5"));
    }
}
