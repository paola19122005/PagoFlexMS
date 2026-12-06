
package com.pagoflex.agente.mapper;

import com.pagoflex.agente.dto.request.ConversacionRegistroRequest;
import com.pagoflex.agente.dto.response.ConversacionResponse;
import com.pagoflex.agente.entity.Conversacion;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ConversacionMapperTest {

    private ConversacionMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = new ConversacionMapper();
    }

    @Test
    void toEntityConEstadoNoNuloYNoBlanco() {
        ConversacionRegistroRequest request = new ConversacionRegistroRequest();
        request.setIdUsuario(10L);
        request.setFechaCreacion("06-12-2026 10:30");
        request.setEstado("FINALIZADO");

        Conversacion resultado = mapper.toEntity(request);

        assertEquals(10L, resultado.getIdUsuario());
        assertEquals("06-12-2026 10:30", resultado.getFechaCreacion());
        assertEquals("FINALIZADO", resultado.getEstado());
    }

    @Test
    void toEntityConEstadoNullConservaPendiente() {
        ConversacionRegistroRequest request = new ConversacionRegistroRequest();
        request.setIdUsuario(20L);
        request.setFechaCreacion("06-12-2026 11:00");
        request.setEstado(null);

        Conversacion resultado = mapper.toEntity(request);

        assertEquals("PENDIENTE", resultado.getEstado());
    }

    @Test
    void toEntityConEstadoVacioConservaPendiente() {
        ConversacionRegistroRequest request = new ConversacionRegistroRequest();
        request.setIdUsuario(30L);
        request.setFechaCreacion("06-12-2026 12:00");
        request.setEstado("");

        Conversacion resultado = mapper.toEntity(request);

        assertEquals("PENDIENTE", resultado.getEstado());
    }

    @Test
    void toEntityConEstadoSoloEspaciosConservaPendiente() {
        ConversacionRegistroRequest request = new ConversacionRegistroRequest();
        request.setIdUsuario(40L);
        request.setFechaCreacion("06-12-2026 13:00");
        request.setEstado("   ");

        Conversacion resultado = mapper.toEntity(request);

        assertEquals("PENDIENTE", resultado.getEstado());
    }

    @Test
    void toResponseMapeaTodosLosCampos() {
        Conversacion conversacion = new Conversacion();
        conversacion.setId(5L);
        conversacion.setIdUsuario(15L);
        conversacion.setFechaCreacion("06-12-2026 14:00");
        conversacion.setEstado("EN_PROCESO");

        ConversacionResponse resultado = mapper.toResponse(conversacion);

        assertEquals(5L, resultado.getId());
        assertEquals(15L, resultado.getIdUsuario());
        assertEquals("06-12-2026 14:00", resultado.getFechaCreacion());
        assertEquals("EN_PROCESO", resultado.getEstado());
    }
}
