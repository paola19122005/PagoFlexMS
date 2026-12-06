
package com.pagoflex.empresas.exception;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EmpresaExcepcionesTest {

    @Test
    void empresaDuplicadaException_debeConservarMensaje() {
        EmpresaDuplicadaException exception =
                new EmpresaDuplicadaException("La empresa ya existe");

        assertEquals("La empresa ya existe", exception.getMessage());
        assertInstanceOf(RuntimeException.class, exception);
    }

    @Test
    void empresaNoEncontradaException_debeConservarMensaje() {
        EmpresaNoEncontradaException exception =
                new EmpresaNoEncontradaException("Empresa no encontrada");

        assertEquals("Empresa no encontrada", exception.getMessage());
        assertInstanceOf(RuntimeException.class, exception);
    }
}
