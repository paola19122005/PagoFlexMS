
package com.pagoflex.reportes.dto.response;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ReporteMensajeResponseTest {

    @Test
    void constructorCompleto_asignaCampos() {
        ReporteMensajeResponse response = new ReporteMensajeResponse(
                1L,
                10L,
                5L,
                "USUARIO",
                "Necesito ayuda",
                "06-12-2026"
        );

        assertEquals(1L, response.getId());
        assertEquals(10L, response.getIdReporte());
        assertEquals(5L, response.getIdRemitente());
        assertEquals("USUARIO", response.getRolRemitente());
        assertEquals("Necesito ayuda", response.getContenido());
        assertEquals("06-12-2026", response.getFechaHora());
    }

    @Test
    void constructorVacio_ySettersAsignanCampos() {
        ReporteMensajeResponse response = new ReporteMensajeResponse();

        response.setId(2L);
        response.setIdReporte(20L);
        response.setIdRemitente(7L);
        response.setRolRemitente("AGENTE");
        response.setContenido("Respuesta enviada");
        response.setFechaHora("07-12-2026");

        assertEquals(2L, response.getId());
        assertEquals(20L, response.getIdReporte());
        assertEquals(7L, response.getIdRemitente());
        assertEquals("AGENTE", response.getRolRemitente());
        assertEquals("Respuesta enviada", response.getContenido());
        assertEquals("07-12-2026", response.getFechaHora());
    }

    @Test
    void toString_contieneCampos() {
        ReporteMensajeResponse response = new ReporteMensajeResponse(
                1L,
                10L,
                5L,
                "USUARIO",
                "Necesito ayuda",
                "06-12-2026"
        );

        String resultado = response.toString();

        assertTrue(resultado.contains("1"));
        assertTrue(resultado.contains("10"));
        assertTrue(resultado.contains("5"));
        assertTrue(resultado.contains("USUARIO"));
        assertTrue(resultado.contains("Necesito ayuda"));
        assertTrue(resultado.contains("06-12-2026"));
    }
}
