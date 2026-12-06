
package com.pagoflex.reportes.mapper;

import com.pagoflex.reportes.dto.request.ReporteMensajeRequest;
import com.pagoflex.reportes.dto.response.ReporteMensajeResponse;
import com.pagoflex.reportes.entity.ReporteMensaje;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ReporteMensajeMapperTest {

    private final ReporteMensajeMapper mapper =
            new ReporteMensajeMapper();

    @Test
    void toEntity_copiaTodosLosCampos() {
        ReporteMensajeRequest request = new ReporteMensajeRequest(
                5L,
                "USUARIO",
                "Necesito ayuda",
                "06-12-2026"
        );

        ReporteMensaje resultado = mapper.toEntity(10L, request);

        assertEquals(10L, resultado.getIdReporte());
        assertEquals(5L, resultado.getIdRemitente());
        assertEquals("USUARIO", resultado.getRolRemitente());
        assertEquals("Necesito ayuda", resultado.getContenido());
        assertEquals("06-12-2026", resultado.getFechaHora());
    }

    @Test
    void toResponse_copiaTodosLosCampos() {
        ReporteMensaje mensaje = new ReporteMensaje();
        mensaje.setId(1L);
        mensaje.setIdReporte(10L);
        mensaje.setIdRemitente(5L);
        mensaje.setRolRemitente("AGENTE");
        mensaje.setContenido("Respuesta enviada");
        mensaje.setFechaHora("06-12-2026");

        ReporteMensajeResponse resultado = mapper.toResponse(mensaje);

        assertEquals(1L, resultado.getId());
        assertEquals(10L, resultado.getIdReporte());
        assertEquals(5L, resultado.getIdRemitente());
        assertEquals("AGENTE", resultado.getRolRemitente());
        assertEquals("Respuesta enviada", resultado.getContenido());
        assertEquals("06-12-2026", resultado.getFechaHora());
    }
}
