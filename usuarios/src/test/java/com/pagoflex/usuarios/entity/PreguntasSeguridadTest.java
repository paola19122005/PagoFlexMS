
package com.pagoflex.usuarios.entity;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PreguntasSeguridadTest {

    @Test
    void lista_contieneCincoPreguntas() {
        assertEquals(5, PreguntasSeguridad.LISTA.size());
    }

    @Test
    void preguntaDefault_correspondeAUnaPreguntaDeLaLista() {
        assertTrue(PreguntasSeguridad.LISTA.contains(PreguntasSeguridad.PREGUNTA_DEFAULT));
    }

    @Test
    void normalizarRespuesta_convierteAMinusculas() {
        assertEquals("perro", PreguntasSeguridad.normalizarRespuesta("PERRO"));
    }

    @Test
    void normalizarRespuesta_eliminaEspaciosExteriores() {
        assertEquals("gato", PreguntasSeguridad.normalizarRespuesta("  gato  "));
    }

    @Test
    void normalizarRespuesta_colapsaEspaciosInteriores() {
        assertEquals("mi primera mascota",
                PreguntasSeguridad.normalizarRespuesta("mi   primera    mascota"));
    }

    @Test
    void normalizarRespuesta_aceptaNull() {
        assertEquals(PreguntasSeguridad.RESPUESTA_DEFAULT,
                PreguntasSeguridad.normalizarRespuesta(null));
    }

    @Test
    void normalizarRespuesta_aceptaTextoVacio() {
        assertEquals(PreguntasSeguridad.RESPUESTA_DEFAULT,
                PreguntasSeguridad.normalizarRespuesta(""));
    }

    @Test
    void normalizarRespuesta_aceptaSoloEspacios() {
        assertEquals(PreguntasSeguridad.RESPUESTA_DEFAULT,
                PreguntasSeguridad.normalizarRespuesta("     "));
    }
}
