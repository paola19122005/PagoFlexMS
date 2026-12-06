
package com.pagoflex.reportes.mapper;

import com.pagoflex.reportes.dto.request.ReporteRegistroRequest;
import com.pagoflex.reportes.dto.response.ReporteResponse;
import com.pagoflex.reportes.entity.Reporte;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ReporteMapperTest {

    private final ReporteMapper mapper = new ReporteMapper();

    @Test
    void toEntity_copiaCamposYFijaEstadoPendiente() {
        ReporteRegistroRequest request = new ReporteRegistroRequest(
                "Problema",
                "CP-001",
                "Error en el pago",
                "06-12-2026",
                5L
        );

        Reporte resultado = mapper.toEntity(request);

        assertEquals("Problema", resultado.getTipo());
        assertEquals("CP-001", resultado.getCompromiso());
        assertEquals("Error en el pago", resultado.getDescripcion());
        assertEquals("06-12-2026", resultado.getFecha());
        assertEquals(5L, resultado.getIdUsuario());
        assertEquals("PENDIENTE", resultado.getEstado());
    }

    @Test
    void toResponse_copiaTodosLosCampos() {
        Reporte reporte = new Reporte();
        reporte.setId(10L);
        reporte.setTipo("Problema");
        reporte.setCompromiso("CP-001");
        reporte.setDescripcion("Error en el pago");
        reporte.setFecha("06-12-2026");
        reporte.setIdUsuario(5L);
        reporte.setEstado("FINALIZADO");

        ReporteResponse resultado = mapper.toResponse(reporte);

        assertEquals(10L, resultado.getId());
        assertEquals("Problema", resultado.getTipo());
        assertEquals("CP-001", resultado.getCompromiso());
        assertEquals("Error en el pago", resultado.getDescripcion());
        assertEquals("06-12-2026", resultado.getFecha());
        assertEquals(5L, resultado.getIdUsuario());
        assertEquals("FINALIZADO", resultado.getEstado());
    }

    @Test
    void toEntity_copiaCamposVacios() {
        ReporteRegistroRequest request = new ReporteRegistroRequest(
                "",
                "",
                "",
                "",
                1L
        );

        Reporte resultado = mapper.toEntity(request);

        assertEquals("", resultado.getTipo());
        assertEquals("", resultado.getCompromiso());
        assertEquals("", resultado.getDescripcion());
        assertEquals("", resultado.getFecha());
        assertEquals(1L, resultado.getIdUsuario());
        assertEquals("PENDIENTE", resultado.getEstado());
    }
}
