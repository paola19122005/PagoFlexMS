package com.pagoflex.pagos.controller;

import com.pagoflex.pagos.dto.request.PagoRegistroRequest;
import com.pagoflex.pagos.dto.response.ComprobanteResponse;
import com.pagoflex.pagos.dto.response.PagoResumenResponse;
import com.pagoflex.pagos.dto.response.PagoResponse;
import com.pagoflex.pagos.service.PagoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PagoControllerTest {

    @Mock
    private PagoService pagoService;

    private PagoController controller;

    @BeforeEach
    void setUp() {
        controller = new PagoController(pagoService);
    }

    @Test
    void registrarRetornaCreated() {
        PagoRegistroRequest request = new PagoRegistroRequest();
        PagoResponse response = new PagoResponse();

        when(pagoService.registrar(request)).thenReturn(response);

        var result = controller.registrar(request);

        assertEquals(HttpStatus.CREATED, result.getStatusCode());
        assertSame(response, result.getBody());
        verify(pagoService).registrar(request);
    }

    @Test
    void listarTodosDelegaServicio() {
        List<PagoResponse> expected = List.of(new PagoResponse());

        when(pagoService.listarTodos()).thenReturn(expected);

        assertSame(expected, controller.listarTodos());
        verify(pagoService).listarTodos();
    }

    @Test
    void obtenerPorIdDelegaServicio() {
        PagoResponse expected = new PagoResponse();

        when(pagoService.obtenerPorId(10L)).thenReturn(expected);

        assertSame(expected, controller.obtenerPorId(10L));
        verify(pagoService).obtenerPorId(10L);
    }

    @Test
    void obtenerPorFolioUnicoDelegaServicio() {
        PagoResponse expected = new PagoResponse();

        when(pagoService.obtenerPorFolioUnico("PF-001")).thenReturn(expected);

        assertSame(expected, controller.obtenerPorFolioUnico("PF-001"));
        verify(pagoService).obtenerPorFolioUnico("PF-001");
    }

    @Test
    void listarPorUsuarioDelegaServicio() {
        List<PagoResponse> expected = List.of(new PagoResponse());

        when(pagoService.listarPorUsuario(5L)).thenReturn(expected);

        assertSame(expected, controller.listarPorUsuario(5L));
        verify(pagoService).listarPorUsuario(5L);
    }

    @Test
    void listarPorCompromisoDelegaServicio() {
        List<PagoResponse> expected = List.of(new PagoResponse());

        when(pagoService.listarPorCompromiso(8L)).thenReturn(expected);

        assertSame(expected, controller.listarPorCompromiso(8L));
        verify(pagoService).listarPorCompromiso(8L);
    }

    @Test
    void listarPorEmpresaDelegaServicio() {
        List<PagoResponse> expected = List.of(new PagoResponse());

        when(pagoService.listarPorEmpresa(1001L)).thenReturn(expected);

        assertSame(expected, controller.listarPorEmpresa(1001L));
        verify(pagoService).listarPorEmpresa(1001L);
    }

    @Test
    void resumenPorEmpresaDelegaServicio() {
        PagoResumenResponse expected = new PagoResumenResponse();

        when(pagoService.resumenPorEmpresa(1001L)).thenReturn(expected);

        assertSame(expected, controller.resumenPorEmpresa(1001L));
        verify(pagoService).resumenPorEmpresa(1001L);
    }

    @Test
    void obtenerComprobantePorPagoDelegaServicio() {
        ComprobanteResponse expected = new ComprobanteResponse();

        when(pagoService.obtenerComprobantePorPago(10L)).thenReturn(expected);

        assertSame(expected, controller.obtenerComprobantePorPago(10L));
        verify(pagoService).obtenerComprobantePorPago(10L);
    }

    @Test
    void obtenerComprobantePorFolioDelegaServicio() {
        ComprobanteResponse expected = new ComprobanteResponse();

        when(pagoService.obtenerComprobantePorFolio("PF-001")).thenReturn(expected);

        assertSame(expected, controller.obtenerComprobantePorFolio("PF-001"));
        verify(pagoService).obtenerComprobantePorFolio("PF-001");
    }
}