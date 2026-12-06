package com.pagoflex.agente.entity;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ConversacionTest {

    @Test
    void constructorInicializaEstadoPendiente() {
        Conversacion conversacion = new Conversacion();

        assertEquals("PENDIENTE", conversacion.getEstado());
    }

    @Test
    void gettersYSettersFuncionanCorrectamente() {
        Conversacion conversacion = new Conversacion();

        conversacion.setId(1L);
        conversacion.setIdUsuario(10L);
        conversacion.setFechaCreacion("06-12-2026 10:30");
        conversacion.setEstado("CERRADA");

        assertEquals(1L, conversacion.getId());
        assertEquals(10L, conversacion.getIdUsuario());
        assertEquals("06-12-2026 10:30", conversacion.getFechaCreacion());
        assertEquals("CERRADA", conversacion.getEstado());
    }

    @Test
    void permiteModificarEstado() {
        Conversacion conversacion = new Conversacion();

        conversacion.setEstado("EN_CURSO");

        assertEquals("EN_CURSO", conversacion.getEstado());
    }
}