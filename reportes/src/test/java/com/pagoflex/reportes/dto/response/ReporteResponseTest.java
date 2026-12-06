
package com.pagoflex.reportes.dto.response;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ReporteResponseTest {

    @Test
    void constructorCompleto_asignaCampos() {
        ReporteResponse response = new ReporteResponse(
                10L,
                "Problema",
                "CP-001",
                "Error en el pago",
                "06-12-2026",
                5L,
                "PENDIENTE"
        );

        assertEquals(10L, response.getId());
        assertEquals("Problema", response.getTipo());
        assertEquals("CP-001", response.getCompromiso());
        assertEquals("Error en el pago", response.getDescripcion());
        assertEquals("06-12-2026", response.getFecha());
        assertEquals(5L, response.getIdUsuario());
        assertEquals("PENDIENTE", response.getEstado());
    }

    @Test
    void constructorVacio_ySettersAsignanCampos() {
        ReporteResponse response = new ReporteResponse();

        response.setId(10L);
        response.setTipo("Consulta");
        response.setCompromiso("CP-002");
        response.setDescripcion("Consulta general");
        response.setFecha("06-12-2026");
        response.setIdUsuario(7L);
        response.setEstado("FINALIZADO");

        assertEquals(10L, response.getId());
        assertEquals("Consulta", response.getTipo());
        assertEquals("CP-002", response.getCompromiso());
        assertEquals("Consulta general", response.getDescripcion());
        assertEquals("06-12-2026", response.getFecha());
        assertEquals(7L, response.getIdUsuario());
        assertEquals("FINALIZADO", response.getEstado());
    }

    @Test
    void toString_contieneCampos() {
        ReporteResponse response = new ReporteResponse(
                10L,
                "Problema",
                "CP-001",
                "Error en el pago",
                "06-12-2026",
                5L,
                "PENDIENTE"
        );

        String resultado = response.toString();

        assertTrue(resultado.contains("10"));
        assertTrue(resultado.contains("Problema"));
        assertTrue(resultado.contains("CP-001"));
        assertTrue(resultado.contains("Error en el pago"));
        assertTrue(resultado.contains("06-12-2026"));
        assertTrue(resultado.contains("5"));
        assertTrue(resultado.contains("PENDIENTE"));
    }
}
