
package com.pagoflex.reportes.service;

import com.pagoflex.reportes.dto.request.ReporteEstadoRequest;
import com.pagoflex.reportes.dto.request.ReporteRegistroRequest;
import com.pagoflex.reportes.dto.response.ReporteResponse;
import com.pagoflex.reportes.entity.Reporte;
import com.pagoflex.reportes.entity.ReporteMensaje;
import com.pagoflex.reportes.exception.ReporteNoEncontradoException;
import com.pagoflex.reportes.mapper.ReporteMapper;
import com.pagoflex.reportes.repository.ReporteMensajeRepository;
import com.pagoflex.reportes.repository.ReporteRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReporteServiceTest {

    @Mock
    private ReporteRepository reporteRepository;

    @Mock
    private ReporteMensajeRepository mensajeRepository;

    private ReporteMapper reporteMapper;
    private ReporteService reporteService;

    @BeforeEach
    void setUp() {
        reporteMapper = new ReporteMapper();
        reporteService = new ReporteService(
                reporteRepository,
                mensajeRepository,
                reporteMapper
        );
    }

    private Reporte crearReporte() {
        Reporte reporte = new Reporte();
        reporte.setId(10L);
        reporte.setTipo("Problema");
        reporte.setCompromiso("CP-001");
        reporte.setDescripcion("Error en el pago");
        reporte.setFecha("06-12-2026");
        reporte.setIdUsuario(5L);
        reporte.setEstado("PENDIENTE");
        return reporte;
    }

    @Test
    void crear_guardaReporteYMensajeInicial() {
        ReporteRegistroRequest request = new ReporteRegistroRequest(
                "Problema",
                "CP-001",
                "Error en el pago",
                "06-12-2026",
                5L
        );

        Reporte reporteGuardado = crearReporte();
        when(reporteRepository.save(any(Reporte.class)))
                .thenReturn(reporteGuardado);

        ReporteResponse response = reporteService.crear(request);

        assertEquals(10L, response.getId());
        assertEquals("Problema", response.getTipo());
        assertEquals("PENDIENTE", response.getEstado());

        ArgumentCaptor<ReporteMensaje> captor =
                ArgumentCaptor.forClass(ReporteMensaje.class);

        verify(mensajeRepository).save(captor.capture());

        ReporteMensaje mensaje = captor.getValue();

        assertEquals(10L, mensaje.getIdReporte());
        assertEquals(5L, mensaje.getIdRemitente());
        assertEquals("USUARIO", mensaje.getRolRemitente());
        assertEquals("Error en el pago", mensaje.getContenido());
        assertEquals("06-12-2026", mensaje.getFechaHora());
    }

    @Test
    void crear_fuerzaEstadoPendiente() {
        ReporteRegistroRequest request = new ReporteRegistroRequest(
                "Consulta",
                "CP-002",
                "Consulta general",
                "06-12-2026",
                7L
        );

        when(reporteRepository.save(any(Reporte.class)))
                .thenAnswer(invocation -> {
                    Reporte reporte = invocation.getArgument(0);
                    reporte.setId(20L);
                    return reporte;
                });

        reporteService.crear(request);

        ArgumentCaptor<Reporte> captor =
                ArgumentCaptor.forClass(Reporte.class);

        verify(reporteRepository).save(captor.capture());

        assertEquals("PENDIENTE", captor.getValue().getEstado());
    }

    @Test
    void listarTodos_devuelveReportes() {
        Reporte primero = crearReporte();
        Reporte segundo = crearReporte();
        segundo.setId(11L);

        when(reporteRepository.findAllByOrderByIdDesc())
                .thenReturn(List.of(primero, segundo));

        List<ReporteResponse> resultado = reporteService.listarTodos();

        assertEquals(2, resultado.size());
        assertEquals(10L, resultado.get(0).getId());
        assertEquals(11L, resultado.get(1).getId());
    }

    @Test
    void listarTodos_vacio() {
        when(reporteRepository.findAllByOrderByIdDesc())
                .thenReturn(List.of());

        List<ReporteResponse> resultado = reporteService.listarTodos();

        assertTrue(resultado.isEmpty());
    }

    @Test
    void listarPorUsuario_devuelveReportes() {
        when(reporteRepository.findByIdUsuarioOrderByIdDesc(5L))
                .thenReturn(List.of(crearReporte()));

        List<ReporteResponse> resultado =
                reporteService.listarPorUsuario(5L);

        assertEquals(1, resultado.size());
        assertEquals(5L, resultado.get(0).getIdUsuario());
        verify(reporteRepository).findByIdUsuarioOrderByIdDesc(5L);
    }

    @Test
    void listarPorUsuario_vacio() {
        when(reporteRepository.findByIdUsuarioOrderByIdDesc(5L))
                .thenReturn(List.of());

        List<ReporteResponse> resultado =
                reporteService.listarPorUsuario(5L);

        assertTrue(resultado.isEmpty());
    }

    @Test
    void obtenerPorId_encontrado() {
        when(reporteRepository.findById(10L))
                .thenReturn(Optional.of(crearReporte()));

        ReporteResponse resultado = reporteService.obtenerPorId(10L);

        assertEquals(10L, resultado.getId());
        assertEquals("Problema", resultado.getTipo());
    }

    @Test
    void obtenerPorId_noEncontrado() {
        when(reporteRepository.findById(99L))
                .thenReturn(Optional.empty());

        ReporteNoEncontradoException exception =
                assertThrows(
                        ReporteNoEncontradoException.class,
                        () -> reporteService.obtenerPorId(99L)
                );

        assertEquals("Reporte no encontrado: 99", exception.getMessage());
    }

    @Test
    void actualizarEstado_noEncontrado() {
        when(reporteRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                ReporteNoEncontradoException.class,
                () -> reporteService.actualizarEstado(
                        99L,
                        new ReporteEstadoRequest("FINALIZADO")
                )
        );

        verify(reporteRepository, never()).save(any(Reporte.class));
    }

    @Test
    void actualizarEstado_invalido() {
        when(reporteRepository.findById(10L))
                .thenReturn(Optional.of(crearReporte()));

        assertThrows(
                IllegalArgumentException.class,
                () -> reporteService.actualizarEstado(
                        10L,
                        new ReporteEstadoRequest("CERRADO")
                )
        );

        verify(reporteRepository, never()).save(any(Reporte.class));
    }

    @Test
    void actualizarEstado_minusculasNormaliza() {
        Reporte reporte = crearReporte();

        when(reporteRepository.findById(10L))
                .thenReturn(Optional.of(reporte));

        when(reporteRepository.save(any(Reporte.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ReporteResponse resultado = reporteService.actualizarEstado(
                10L,
                new ReporteEstadoRequest("finalizado")
        );

        assertEquals("FINALIZADO", resultado.getEstado());
        verify(reporteRepository).save(reporte);
    }

    @ParameterizedTest
    @ValueSource(strings = {"PENDIENTE", "EN_PROCESO", "FINALIZADO"})
    void actualizarEstado_estadosValidos(String estado) {
        Reporte reporte = crearReporte();

        when(reporteRepository.findById(10L))
                .thenReturn(Optional.of(reporte));

        when(reporteRepository.save(any(Reporte.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ReporteResponse resultado = reporteService.actualizarEstado(
                10L,
                new ReporteEstadoRequest(estado)
        );

        assertEquals(estado, resultado.getEstado());
        verify(reporteRepository).save(reporte);
    }
}
