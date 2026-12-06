
package com.pagoflex.reportes.controller;

import com.pagoflex.reportes.dto.request.ReporteEstadoRequest;
import com.pagoflex.reportes.dto.request.ReporteMensajeRequest;
import com.pagoflex.reportes.dto.request.ReporteRegistroRequest;
import com.pagoflex.reportes.dto.response.ReporteMensajeResponse;
import com.pagoflex.reportes.dto.response.ReporteResponse;
import com.pagoflex.reportes.service.ReporteMensajeService;
import com.pagoflex.reportes.service.ReporteService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReporteControllerTest {

    @Mock
    private ReporteService reporteService;

    @Mock
    private ReporteMensajeService mensajeService;

    @InjectMocks
    private ReporteController controller;

    private ReporteResponse reporteResponse;
    private ReporteMensajeResponse mensajeResponse;

    @BeforeEach
    void setUp() {
        reporteResponse = mock(ReporteResponse.class);
        mensajeResponse = mock(ReporteMensajeResponse.class);
    }

    @Test
    void crear_devuelveCreatedYReporte() {
        ReporteRegistroRequest request = mock(ReporteRegistroRequest.class);
        when(reporteService.crear(request)).thenReturn(reporteResponse);

        ResponseEntity<ReporteResponse> response = controller.crear(request);

        assertAll(
                () -> assertEquals(201, response.getStatusCode().value()),
                () -> assertEquals(reporteResponse, response.getBody())
        );
        verify(reporteService).crear(request);
    }

    @Test
    void listarTodos_devuelveListaDeReportes() {
        List<ReporteResponse> reportes = List.of(reporteResponse);
        when(reporteService.listarTodos()).thenReturn(reportes);

        List<ReporteResponse> response = controller.listarTodos();

        assertEquals(reportes, response);
        verify(reporteService).listarTodos();
    }

    @Test
    void listarTodos_sinReportes_devuelveListaVacia() {
        when(reporteService.listarTodos()).thenReturn(List.of());

        List<ReporteResponse> response = controller.listarTodos();

        assertEquals(0, response.size());
        verify(reporteService).listarTodos();
    }

    @Test
    void obtenerPorId_devuelveReporte() {
        when(reporteService.obtenerPorId(5L)).thenReturn(reporteResponse);

        ReporteResponse response = controller.obtenerPorId(5L);

        assertEquals(reporteResponse, response);
        verify(reporteService).obtenerPorId(5L);
    }

    @Test
    void listarPorUsuario_devuelveReportesDelUsuario() {
        List<ReporteResponse> reportes = List.of(reporteResponse);
        when(reporteService.listarPorUsuario(10L)).thenReturn(reportes);

        List<ReporteResponse> response = controller.listarPorUsuario(10L);

        assertEquals(reportes, response);
        verify(reporteService).listarPorUsuario(10L);
    }

    @Test
    void listarPorUsuario_sinReportes_devuelveListaVacia() {
        when(reporteService.listarPorUsuario(10L)).thenReturn(List.of());

        List<ReporteResponse> response = controller.listarPorUsuario(10L);

        assertEquals(0, response.size());
        verify(reporteService).listarPorUsuario(10L);
    }

    @Test
    void actualizarEstado_devuelveReporteActualizado() {
        ReporteEstadoRequest request = mock(ReporteEstadoRequest.class);
        when(reporteService.actualizarEstado(5L, request))
                .thenReturn(reporteResponse);

        ReporteResponse response = controller.actualizarEstado(5L, request);

        assertEquals(reporteResponse, response);
        verify(reporteService).actualizarEstado(5L, request);
    }

    @Test
    void listarMensajes_devuelveMensajesDelReporte() {
        List<ReporteMensajeResponse> mensajes = List.of(mensajeResponse);
        when(mensajeService.listarPorReporte(5L)).thenReturn(mensajes);

        List<ReporteMensajeResponse> response = controller.listarMensajes(5L);

        assertEquals(mensajes, response);
        verify(mensajeService).listarPorReporte(5L);
    }

    @Test
    void listarMensajes_sinMensajes_devuelveListaVacia() {
        when(mensajeService.listarPorReporte(5L)).thenReturn(List.of());

        List<ReporteMensajeResponse> response = controller.listarMensajes(5L);

        assertEquals(0, response.size());
        verify(mensajeService).listarPorReporte(5L);
    }

    @Test
    void registrarMensaje_devuelveCreatedYMensaje() {
        ReporteMensajeRequest request = mock(ReporteMensajeRequest.class);
        when(mensajeService.registrar(5L, request)).thenReturn(mensajeResponse);

        ResponseEntity<ReporteMensajeResponse> response =
                controller.registrarMensaje(5L, request);

        assertAll(
                () -> assertEquals(201, response.getStatusCode().value()),
                () -> assertEquals(mensajeResponse, response.getBody())
        );
        verify(mensajeService).registrar(5L, request);
    }
}
