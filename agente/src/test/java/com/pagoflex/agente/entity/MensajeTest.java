package com.pagoflex.agente.entity;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MensajeTest {

    @Test
    void constructorInicializaCamposEnNull() {
        Mensaje mensaje = new Mensaje();

        assertNull(mensaje.getId());
        assertNull(mensaje.getIdConversacion());
        assertNull(mensaje.getIdRemitente());
        assertNull(mensaje.getRolRemitente());
        assertNull(mensaje.getContenido());
        assertNull(mensaje.getFechaHora());
    }

    @Test
    void gettersYSettersFuncionanCorrectamente() {
        Mensaje mensaje = new Mensaje();

        mensaje.setId(1L);
        mensaje.setIdConversacion(2L);
        mensaje.setIdRemitente(10L);
        mensaje.setRolRemitente("AGENTE");
        mensaje.setContenido("Hola, ¿en qué puedo ayudarte?");
        mensaje.setFechaHora("06-12-2026 10:30");

        assertEquals(1L, mensaje.getId());
        assertEquals(2L, mensaje.getIdConversacion());
        assertEquals(10L, mensaje.getIdRemitente());
        assertEquals("AGENTE", mensaje.getRolRemitente());
        assertEquals("Hola, ¿en qué puedo ayudarte?", mensaje.getContenido());
        assertEquals("06-12-2026 10:30", mensaje.getFechaHora());
    }
}