
package com.pagoflex.reportes.service;

import com.pagoflex.reportes.dto.request.ReporteMensajeRequest;
import com.pagoflex.reportes.dto.response.ReporteMensajeResponse;
import com.pagoflex.reportes.entity.ReporteMensaje;
import com.pagoflex.reportes.exception.ReporteNoEncontradoException;
import com.pagoflex.reportes.mapper.ReporteMensajeMapper;
import com.pagoflex.reportes.repository.ReporteMensajeRepository;
import com.pagoflex.reportes.repository.ReporteRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReporteMensajeServiceTest {

    @Mock
    private ReporteMensajeRepository mensajeRepository;

    @Mock
    private ReporteRepository reporteRepository;

    private ReporteMensajeMapper mensajeMapper;
    private ReporteMensajeService mensajeService;

    @BeforeEach
    void setUp() {
        mensajeMapper = new ReporteMensajeMapper();
        mensajeService = new ReporteMensajeService(
                mensajeRepository,
                reporteRepository,
                mensajeMapper
        );
    }

    private ReporteMensaje crearMensaje() {
        ReporteMensaje mensaje = new ReporteMensaje();
        mensaje.setId(1L);
        mensaje.setIdReporte(10L);
        mensaje.setIdRemitente(5L);
        mensaje.setRolRemitente("USUARIO");
        mensaje.setContenido("Necesito ayuda");
        mensaje.setFechaHora("06-12-2026");
        return mensaje;
    }

    @Test
    void listarPorReporte_devuelveMensajes() {
        when(reporteRepository.existsById(10L)).thenReturn(true);
        when(mensajeRepository.findByIdReporteOrderByIdAsc(10L))
                .thenReturn(List.of(crearMensaje()));

        List<ReporteMensajeResponse> resultado =
                mensajeService.listarPorReporte(10L);

        assertEquals(1, resultado.size());
        assertEquals(10L, resultado.get(0).getIdReporte());
        assertEquals("Necesito ayuda", resultado.get(0).getContenido());
    }

    @Test
    void listarPorReporte_sinMensajes() {
        when(reporteRepository.existsById(10L)).thenReturn(true);
        when(mensajeRepository.findByIdReporteOrderByIdAsc(10L))
                .thenReturn(List.of());

        List<ReporteMensajeResponse> resultado =
                mensajeService.listarPorReporte(10L);

        assertTrue(resultado.isEmpty());
    }

    @Test
    void listarPorReporte_reporteNoExiste() {
        when(reporteRepository.existsById(99L)).thenReturn(false);

        ReporteNoEncontradoException exception = assertThrows(
                ReporteNoEncontradoException.class,
                () -> mensajeService.listarPorReporte(99L)
        );

        assertEquals("Reporte no encontrado: 99", exception.getMessage());
        verifyNoInteractions(mensajeRepository);
    }

    @Test
    void registrar_reporteNoExiste() {
        when(reporteRepository.existsById(99L)).thenReturn(false);

        ReporteMensajeRequest request = new ReporteMensajeRequest(
                5L,
                "USUARIO",
                "Necesito ayuda",
                "06-12-2026"
        );

        assertThrows(
                ReporteNoEncontradoException.class,
                () -> mensajeService.registrar(99L, request)
        );

        verify(mensajeRepository, never()).save(any(ReporteMensaje.class));
    }

    @Test
    void registrar_rolInvalido() {
        when(reporteRepository.existsById(10L)).thenReturn(true);

        ReporteMensajeRequest request = new ReporteMensajeRequest(
                5L,
                "ADMIN",
                "Necesito ayuda",
                "06-12-2026"
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> mensajeService.registrar(10L, request)
        );

        verify(mensajeRepository, never()).save(any(ReporteMensaje.class));
    }

    @Test
    void registrar_rolUsuarioMinusculasNormaliza() {
        when(reporteRepository.existsById(10L)).thenReturn(true);

        ReporteMensajeRequest request = new ReporteMensajeRequest(
                5L,
                "usuario",
                "Necesito ayuda",
                "06-12-2026"
        );

        when(mensajeRepository.save(any(ReporteMensaje.class)))
                .thenAnswer(invocation -> {
                    ReporteMensaje mensaje = invocation.getArgument(0);
                    mensaje.setId(20L);
                    return mensaje;
                });

        ReporteMensajeResponse resultado =
                mensajeService.registrar(10L, request);

        assertEquals("USUARIO", request.getRolRemitente());
        assertEquals("USUARIO", resultado.getRolRemitente());
        assertEquals(20L, resultado.getId());

        ArgumentCaptor<ReporteMensaje> captor =
                ArgumentCaptor.forClass(ReporteMensaje.class);

        verify(mensajeRepository).save(captor.capture());

        assertEquals(10L, captor.getValue().getIdReporte());
        assertEquals(5L, captor.getValue().getIdRemitente());
    }

    @Test
    void registrar_rolAgenteMinusculasNormaliza() {
        when(reporteRepository.existsById(10L)).thenReturn(true);

        ReporteMensajeRequest request = new ReporteMensajeRequest(
                7L,
                "agente",
                "Respuesta enviada",
                "06-12-2026"
        );

        when(mensajeRepository.save(any(ReporteMensaje.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ReporteMensajeResponse resultado =
                mensajeService.registrar(10L, request);

        assertEquals("AGENTE", request.getRolRemitente());
        assertEquals("AGENTE", resultado.getRolRemitente());
    }

    @Test
    void registrar_rolUsuarioMayusculas() {
        when(reporteRepository.existsById(10L)).thenReturn(true);

        ReporteMensajeRequest request = new ReporteMensajeRequest(
                5L,
                "USUARIO",
                "Mensaje de prueba",
                "06-12-2026"
        );

        when(mensajeRepository.save(any(ReporteMensaje.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ReporteMensajeResponse resultado =
                mensajeService.registrar(10L, request);

        assertEquals("USUARIO", resultado.getRolRemitente());
        verify(mensajeRepository).save(any(ReporteMensaje.class));
    }
}
