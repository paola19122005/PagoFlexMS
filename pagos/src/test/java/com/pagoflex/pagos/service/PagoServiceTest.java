
package com.pagoflex.pagos.service;

import com.pagoflex.pagos.dto.request.PagoRegistroRequest;
import com.pagoflex.pagos.dto.response.ComprobanteResponse;
import com.pagoflex.pagos.dto.response.CompromisoRemotoResponse;
import com.pagoflex.pagos.dto.response.PagoResponse;
import com.pagoflex.pagos.dto.response.PagoResumenResponse;
import com.pagoflex.pagos.dto.response.UsuarioRemotoResponse;
import com.pagoflex.pagos.entity.Comprobante;
import com.pagoflex.pagos.entity.Pago;
import com.pagoflex.pagos.exception.ComprobanteNoEncontradoException;
import com.pagoflex.pagos.exception.EstadoCompromisoInvalidoException;
import com.pagoflex.pagos.exception.FolioDuplicadoException;
import com.pagoflex.pagos.exception.PagoDuplicadoException;
import com.pagoflex.pagos.exception.PagoNoEncontradoException;
import com.pagoflex.pagos.exception.UsuarioInactivoException;
import com.pagoflex.pagos.mapper.PagoMapper;
import com.pagoflex.pagos.repository.ComprobanteRepository;
import com.pagoflex.pagos.repository.PagoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PagoServiceTest {

    @Mock
    private PagoRepository pagoRepository;

    @Mock
    private ComprobanteRepository comprobanteRepository;

    @Mock
    private PagoMapper pagoMapper;

    @Mock
    private FolioGenerator folioGenerator;

    @Mock
    private UsuarioIntegrationService usuarioIntegrationService;

    @Mock
    private CompromisoIntegrationService compromisoIntegrationService;

    @InjectMocks
    private PagoService service;

    private PagoRegistroRequest request;
    private UsuarioRemotoResponse usuario;
    private CompromisoRemotoResponse compromiso;

    @BeforeEach
    void setUp() {
        request = new PagoRegistroRequest();
        request.setUsuarioId(10L);
        request.setCompromisoId(20L);
        request.setEmpresaId(30L);
        request.setMontoPagado(25000);
        request.setMetodoPago("Transferencia");
        request.setFolioUnico("PF-001");
        request.setNumeroComprobante("CPR-001");

        usuario = new UsuarioRemotoResponse();
        usuario.setActivo(true);

        compromiso = new CompromisoRemotoResponse();
        compromiso.setIdCompromiso(20L);
        compromiso.setIdUsuarioFinal(10L);
        compromiso.setIdEmpresa(30L);
        compromiso.setNumeroCuota((short) 2);
        compromiso.setTotalCuotas((short) 4);
        compromiso.setMonto(25000);
        compromiso.setFechaVencimiento(LocalDate.now().plusDays(10));
        compromiso.setEstado("Pendiente");
    }

    private void prepararRegistroValido() {
        when(usuarioIntegrationService.obtenerUsuario(10L))
                .thenReturn(usuario);

        when(compromisoIntegrationService.obtenerCompromiso(20L))
                .thenReturn(compromiso);

        lenient().when(pagoRepository.existsByFolioUnico("PF-001"))
        .thenReturn(false);

        when(pagoRepository.existsByNumeroComprobante("CPR-001"))
                .thenReturn(false);

        lenient().when(pagoMapper.toEntity(
                any(PagoRegistroRequest.class),
                eq("PF-001"),
                eq("CPR-001"),
                any(LocalDateTime.class),
                any(),
                any()
        )).thenReturn(new Pago());
    }

    @Test
    void registrarPagoValido() {
        prepararRegistroValido();

        Pago pago = new Pago();
        PagoResponse response = new PagoResponse();

        when(pagoRepository.save(any(Pago.class))).thenReturn(pago);
        when(pagoMapper.toResponse(pago)).thenReturn(response);

        PagoResponse resultado = service.registrar(request);

        assertSame(response, resultado);

        verify(pagoRepository).save(any(Pago.class));
        verify(compromisoIntegrationService).marcarComoPagado(compromiso);
        verify(compromisoIntegrationService).crearSiguienteCuota(compromiso);
    }

    @Test
    void registrarUsuarioInactivo() {
        usuario.setActivo(false);

        when(usuarioIntegrationService.obtenerUsuario(10L))
                .thenReturn(usuario);

        assertThrows(
                UsuarioInactivoException.class,
                () -> service.registrar(request)
        );

        verify(compromisoIntegrationService, never())
                .obtenerCompromiso(anyLong());
    }

    @Test
    void registrarUsuarioActivoNull() {
        usuario.setActivo(null);
        prepararRegistroValido();

        Pago pago = new Pago();
        when(pagoRepository.save(any(Pago.class))).thenReturn(pago);
        when(pagoMapper.toResponse(pago)).thenReturn(new PagoResponse());

        assertDoesNotThrow(() -> service.registrar(request));
    }

    @Test
    void registrarRequestNull() {
        assertThrows(
                IllegalArgumentException.class,
                () -> service.registrar(null)
        );

        verifyNoInteractions(usuarioIntegrationService);
    }

    @Test
    void registrarUsuarioIdNull() {
        request.setUsuarioId(null);

        assertThrows(
                IllegalArgumentException.class,
                () -> service.registrar(request)
        );
    }

    @Test
    void registrarUsuarioIdCero() {
        request.setUsuarioId(0L);

        assertThrows(
                IllegalArgumentException.class,
                () -> service.registrar(request)
        );
    }

    @Test
    void registrarCompromisoIdNull() {
        request.setCompromisoId(null);

        assertThrows(
                IllegalArgumentException.class,
                () -> service.registrar(request)
        );
    }

    @Test
    void registrarCompromisoIdCero() {
        request.setCompromisoId(0L);

        assertThrows(
                IllegalArgumentException.class,
                () -> service.registrar(request)
        );
    }

    @Test
    void registrarEmpresaIdNull() {
        request.setEmpresaId(null);

        assertThrows(
                IllegalArgumentException.class,
                () -> service.registrar(request)
        );
    }

    @Test
    void registrarEmpresaIdCero() {
        request.setEmpresaId(0L);

        assertThrows(
                IllegalArgumentException.class,
                () -> service.registrar(request)
        );
    }

    @Test
    void registrarMontoNull() {
        request.setMontoPagado(null);

        assertThrows(
                IllegalArgumentException.class,
                () -> service.registrar(request)
        );
    }

    @Test
    void registrarMontoCero() {
        request.setMontoPagado(0);

        assertThrows(
                IllegalArgumentException.class,
                () -> service.registrar(request)
        );
    }

    @Test
    void registrarMetodoPagoNull() {
        request.setMetodoPago(null);

        assertThrows(
                IllegalArgumentException.class,
                () -> service.registrar(request)
        );
    }

    @Test
    void registrarMetodoPagoBlank() {
        request.setMetodoPago("   ");

        assertThrows(
                IllegalArgumentException.class,
                () -> service.registrar(request)
        );
    }

    @Test
    void registrarCuotaPagadaCero() {
        request.setCuotaPagada(0);

        assertThrows(
                IllegalArgumentException.class,
                () -> service.registrar(request)
        );
    }


    @Test
    void registrarCompromisoDeOtroUsuario() {
        compromiso.setIdUsuarioFinal(99L);

        when(usuarioIntegrationService.obtenerUsuario(10L))
                .thenReturn(usuario);

        when(compromisoIntegrationService.obtenerCompromiso(20L))
                .thenReturn(compromiso);

        assertThrows(
                IllegalArgumentException.class,
                () -> service.registrar(request)
        );
    }

    @Test
    void registrarCompromisoConUsuarioNull() {
        compromiso.setIdUsuarioFinal(null);
        prepararRegistroValido();

        Pago pago = new Pago();
        when(pagoRepository.save(any(Pago.class))).thenReturn(pago);
        when(pagoMapper.toResponse(pago)).thenReturn(new PagoResponse());

        assertDoesNotThrow(() -> service.registrar(request));
    }

    @Test
    void registrarCompromisoDeOtraEmpresa() {
        compromiso.setIdEmpresa(99L);

        when(usuarioIntegrationService.obtenerUsuario(10L))
                .thenReturn(usuario);

        when(compromisoIntegrationService.obtenerCompromiso(20L))
                .thenReturn(compromiso);

        assertThrows(
                IllegalArgumentException.class,
                () -> service.registrar(request)
        );
    }

    @Test
    void registrarCompromisoConEmpresaNull() {
        compromiso.setIdEmpresa(null);
        prepararRegistroValido();

        Pago pago = new Pago();
        when(pagoRepository.save(any(Pago.class))).thenReturn(pago);
        when(pagoMapper.toResponse(pago)).thenReturn(new PagoResponse());

        assertDoesNotThrow(() -> service.registrar(request));
    }

    @Test
    void registrarCompromisoPagado() {
        compromiso.setEstado("Pagado");

        when(usuarioIntegrationService.obtenerUsuario(10L))
                .thenReturn(usuario);

        when(compromisoIntegrationService.obtenerCompromiso(20L))
                .thenReturn(compromiso);

        assertThrows(
                PagoDuplicadoException.class,
                () -> service.registrar(request)
        );
    }

    @Test
    void registrarCompromisoAnulado() {
        compromiso.setEstado("Anulado");

        when(usuarioIntegrationService.obtenerUsuario(10L))
                .thenReturn(usuario);

        when(compromisoIntegrationService.obtenerCompromiso(20L))
                .thenReturn(compromiso);

        assertThrows(
                EstadoCompromisoInvalidoException.class,
                () -> service.registrar(request)
        );
    }

    @Test
    void registrarCompromisoEnRevisionConTilde() {
        compromiso.setEstado("En revisión");

        when(usuarioIntegrationService.obtenerUsuario(10L))
                .thenReturn(usuario);

        when(compromisoIntegrationService.obtenerCompromiso(20L))
                .thenReturn(compromiso);

        assertThrows(
                EstadoCompromisoInvalidoException.class,
                () -> service.registrar(request)
        );
    }

    @Test
    void registrarCompromisoSinEstado() {
        compromiso.setEstado(null);
        prepararRegistroValido();

        Pago pago = new Pago();
        when(pagoRepository.save(any(Pago.class))).thenReturn(pago);
        when(pagoMapper.toResponse(pago)).thenReturn(new PagoResponse());

        assertDoesNotThrow(() -> service.registrar(request));
    }

    @Test
    void registrarUsaFechaPagoDelRequest() {
        LocalDateTime fecha = LocalDateTime.of(2026, 10, 15, 12, 30);
        request.setFechaPago(fecha);

        prepararRegistroValido();

        Pago pago = new Pago();
        when(pagoRepository.save(any(Pago.class))).thenReturn(pago);
        when(pagoMapper.toResponse(pago)).thenReturn(new PagoResponse());

        service.registrar(request);

        verify(pagoMapper).toEntity(
                eq(request),
                eq("PF-001"),
                eq("CPR-001"),
                eq(fecha),
                any(),
                any()
        );
    }

    @Test
    void registrarSinFechaPagoUsaFechaActual() {
        request.setFechaPago(null);
        prepararRegistroValido();

        Pago pago = new Pago();
        when(pagoRepository.save(any(Pago.class))).thenReturn(pago);
        when(pagoMapper.toResponse(pago)).thenReturn(new PagoResponse());

        service.registrar(request);

        ArgumentCaptor<LocalDateTime> captor =
                ArgumentCaptor.forClass(LocalDateTime.class);

        verify(pagoMapper).toEntity(
                eq(request),
                eq("PF-001"),
                eq("CPR-001"),
                captor.capture(),
                any(),
                any()
        );

        assertNotNull(captor.getValue());
    }

    @Test
    void registrarCuotaPagadaDelRequest() {
        request.setCuotaPagada(3);
        prepararRegistroValido();

        Pago pago = new Pago();
        when(pagoRepository.save(any(Pago.class))).thenReturn(pago);
        when(pagoMapper.toResponse(pago)).thenReturn(new PagoResponse());

        service.registrar(request);

        verify(pagoMapper).toEntity(
                eq(request),
                eq("PF-001"),
                eq("CPR-001"),
                any(LocalDateTime.class),
                eq(3),
                any()
        );
    }

    @Test
    void registrarCuotaPagadaDesdeCompromiso() {
        request.setCuotaPagada(null);
        compromiso.setNumeroCuota((short) 2);
        prepararRegistroValido();

        Pago pago = new Pago();
        when(pagoRepository.save(any(Pago.class))).thenReturn(pago);
        when(pagoMapper.toResponse(pago)).thenReturn(new PagoResponse());

        service.registrar(request);

        verify(pagoMapper).toEntity(
                eq(request),
                eq("PF-001"),
                eq("CPR-001"),
                any(LocalDateTime.class),
                eq(2),
                any()
        );
    }

    @Test
    void registrarCuotaPagadaNullSiCompromisoSinCuota() {
        request.setCuotaPagada(null);
        compromiso.setNumeroCuota(null);
        prepararRegistroValido();

        Pago pago = new Pago();
        when(pagoRepository.save(any(Pago.class))).thenReturn(pago);
        when(pagoMapper.toResponse(pago)).thenReturn(new PagoResponse());

        service.registrar(request);

        verify(pagoMapper).toEntity(
                eq(request),
                eq("PF-001"),
                eq("CPR-001"),
                any(LocalDateTime.class),
                isNull(),
                any()
        );
    }

    @Test
    void registrarVencimientoDelRequest() {
        LocalDate vencimiento = LocalDate.of(2026, 12, 20);
        request.setFechaVencimientoCuota(vencimiento);

        prepararRegistroValido();

        Pago pago = new Pago();
        when(pagoRepository.save(any(Pago.class))).thenReturn(pago);
        when(pagoMapper.toResponse(pago)).thenReturn(new PagoResponse());

        service.registrar(request);

        verify(pagoMapper).toEntity(
                eq(request),
                eq("PF-001"),
                eq("CPR-001"),
                any(LocalDateTime.class),
                any(),
                eq(vencimiento)
        );
    }

    @Test
    void registrarVencimientoDesdeCompromiso() {
        request.setFechaVencimientoCuota(null);
        LocalDate vencimiento = LocalDate.of(2026, 12, 20);
        compromiso.setFechaVencimiento(vencimiento);

        prepararRegistroValido();

        Pago pago = new Pago();
        when(pagoRepository.save(any(Pago.class))).thenReturn(pago);
        when(pagoMapper.toResponse(pago)).thenReturn(new PagoResponse());

        service.registrar(request);

        verify(pagoMapper).toEntity(
                eq(request),
                eq("PF-001"),
                eq("CPR-001"),
                any(LocalDateTime.class),
                any(),
                eq(vencimiento)
        );
    }


    @Test
    void obtenerPorIdExistente() {
        Pago pago = new Pago();
        PagoResponse response = new PagoResponse();

        when(pagoRepository.findById(1L))
                .thenReturn(Optional.of(pago));

        when(pagoMapper.toResponse(pago))
                .thenReturn(response);

        assertSame(response, service.obtenerPorId(1L));
    }

    @Test
    void obtenerPorIdNoExiste() {
        when(pagoRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                PagoNoEncontradoException.class,
                () -> service.obtenerPorId(99L)
        );
    }

    @Test
    void obtenerPorFolioBlank() {
        assertThrows(
                IllegalArgumentException.class,
                () -> service.obtenerPorFolioUnico("  ")
        );
    }

    @Test
    void obtenerPorFolioNull() {
        assertThrows(
                IllegalArgumentException.class,
                () -> service.obtenerPorFolioUnico(null)
        );
    }

    @Test
    void obtenerPorFolioExistenteTrim() {
        Pago pago = new Pago();
        PagoResponse response = new PagoResponse();

        when(pagoRepository.findByFolioUnico("PF-1"))
                .thenReturn(Optional.of(pago));

        when(pagoMapper.toResponse(pago))
                .thenReturn(response);

        assertSame(
                response,
                service.obtenerPorFolioUnico(" PF-1 ")
        );

        verify(pagoRepository).findByFolioUnico("PF-1");
    }

    @Test
    void obtenerPorFolioNoExiste() {
        when(pagoRepository.findByFolioUnico("PF-99"))
                .thenReturn(Optional.empty());

        assertThrows(
                PagoNoEncontradoException.class,
                () -> service.obtenerPorFolioUnico("PF-99")
        );
    }

    @Test
    void listarPorUsuario() {
        Pago pago = new Pago();
        when(pagoRepository.findByIdUsuario(10L))
                .thenReturn(List.of(pago));

        when(pagoMapper.toResponse(pago))
                .thenReturn(new PagoResponse());

        assertEquals(1, service.listarPorUsuario(10L).size());
    }

    @Test
    void listarPorCompromiso() {
        Pago pago = new Pago();
        when(pagoRepository.findByIdCompromiso(20L))
                .thenReturn(List.of(pago));

        when(pagoMapper.toResponse(pago))
                .thenReturn(new PagoResponse());

        assertEquals(1, service.listarPorCompromiso(20L).size());
    }

    @Test
    void listarPorEmpresa() {
        Pago pago = new Pago();
        when(pagoRepository.findByIdEmpresa(30L))
                .thenReturn(List.of(pago));

        when(pagoMapper.toResponse(pago))
                .thenReturn(new PagoResponse());

        assertEquals(1, service.listarPorEmpresa(30L).size());
    }

    @Test
    void listarTodos() {
        Pago pago = new Pago();
        when(pagoRepository.findAll())
                .thenReturn(List.of(pago));

        when(pagoMapper.toResponse(pago))
                .thenReturn(new PagoResponse());

        assertEquals(1, service.listarTodos().size());
    }

    @Test
    void listarTodosSinPagos() {
        when(pagoRepository.findAll())
                .thenReturn(List.of());

        assertTrue(service.listarTodos().isEmpty());
    }

    @Test
    void resumenPorEmpresaCalculaTotal() {
        Pago pago1 = new Pago();
        pago1.setMontoPagado(10000);

        Pago pago2 = new Pago();
        pago2.setMontoPagado(null);

        when(pagoRepository.findByIdEmpresa(30L))
                .thenReturn(List.of(pago1, pago2));

        PagoResumenResponse resultado =
                service.resumenPorEmpresa(30L);

        assertEquals(30L, resultado.getEmpresaId());
        assertEquals(2L, resultado.getCantidadPagos());
        assertEquals(10000L, resultado.getTotalRecaudado());
        assertNotNull(resultado.getFechaGeneracion());
    }

    @Test
    void resumenPorEmpresaSinPagos() {
        when(pagoRepository.findByIdEmpresa(30L))
                .thenReturn(List.of());

        PagoResumenResponse resultado =
                service.resumenPorEmpresa(30L);

        assertEquals(30L, resultado.getEmpresaId());
        assertEquals(0L, resultado.getCantidadPagos());
        assertEquals(0L, resultado.getTotalRecaudado());
    }



    @Test
    void obtenerComprobantePorPagoExistente() {
        Comprobante comprobante = new Comprobante();
        ComprobanteResponse response = new ComprobanteResponse();

        when(comprobanteRepository.findByPagoId(1L))
                .thenReturn(Optional.of(comprobante));

        when(pagoMapper.toResponse(comprobante))
                .thenReturn(response);

        assertSame(
                response,
                service.obtenerComprobantePorPago(1L)
        );
    }

    @Test
    void obtenerComprobantePorPagoNoExiste() {
        when(comprobanteRepository.findByPagoId(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                ComprobanteNoEncontradoException.class,
                () -> service.obtenerComprobantePorPago(99L)
        );
    }

    @Test
    void obtenerComprobantePorFolioBlank() {
        assertThrows(
                IllegalArgumentException.class,
                () -> service.obtenerComprobantePorFolio("")
        );
    }

    @Test
    void obtenerComprobantePorFolioNull() {
        assertThrows(
                IllegalArgumentException.class,
                () -> service.obtenerComprobantePorFolio(null)
        );
    }

    @Test
    void obtenerComprobantePorFolioExistente() {
        Comprobante comprobante = new Comprobante();
        ComprobanteResponse response = new ComprobanteResponse();

        when(comprobanteRepository.findByPagoFolioUnico("PF-1"))
                .thenReturn(Optional.of(comprobante));

        when(pagoMapper.toResponse(comprobante))
                .thenReturn(response);

        assertSame(
                response,
                service.obtenerComprobantePorFolio(" PF-1 ")
        );

        verify(comprobanteRepository)
                .findByPagoFolioUnico("PF-1");
    }

    @Test
    void obtenerComprobantePorFolioNoExiste() {
        when(comprobanteRepository.findByPagoFolioUnico("PF-99"))
                .thenReturn(Optional.empty());

        assertThrows(
                ComprobanteNoEncontradoException.class,
                () -> service.obtenerComprobantePorFolio("PF-99")
        );
    }



    @Test
    void registrarFolioInformadoDuplicado() {
        request.setFolioUnico(" pf-1 ");

        when(usuarioIntegrationService.obtenerUsuario(10L))
                .thenReturn(usuario);

        when(compromisoIntegrationService.obtenerCompromiso(20L))
                .thenReturn(compromiso);

        when(pagoRepository.existsByFolioUnico("PF-1"))
                .thenReturn(true);

        assertThrows(
                FolioDuplicadoException.class,
                () -> service.registrar(request)
        );

        verify(pagoRepository, never()).save(any(Pago.class));
    }


    @Test
    void registrarFolioAgotaIntentos() {
        request.setFolioUnico(null);

        when(usuarioIntegrationService.obtenerUsuario(10L))
                .thenReturn(usuario);

        when(compromisoIntegrationService.obtenerCompromiso(20L))
                .thenReturn(compromiso);

        when(folioGenerator.generarFolioUnico())
                .thenReturn("PF-1", "PF-2", "PF-3", "PF-4", "PF-5");

        when(pagoRepository.existsByFolioUnico(anyString()))
                .thenReturn(true);

        assertThrows(
                FolioDuplicadoException.class,
                () -> service.registrar(request)
        );

        verify(folioGenerator, times(5)).generarFolioUnico();
        verify(pagoRepository, never()).save(any(Pago.class));
    }

    @Test
    void registrarNumeroComprobanteDuplicado() {
        when(usuarioIntegrationService.obtenerUsuario(10L))
                .thenReturn(usuario);

        when(compromisoIntegrationService.obtenerCompromiso(20L))
                .thenReturn(compromiso);

        when(pagoRepository.existsByFolioUnico("PF-001"))
                .thenReturn(false);

        when(pagoRepository.existsByNumeroComprobante("CPR-001"))
                .thenReturn(true);

        assertThrows(
                FolioDuplicadoException.class,
                () -> service.registrar(request)
        );

        verify(pagoRepository, never()).save(any(Pago.class));
    }

    @Test
    void registrarNumeroComprobanteBlankGenera() {
        request.setNumeroComprobante(" ");

        when(usuarioIntegrationService.obtenerUsuario(10L))
                .thenReturn(usuario);

        when(compromisoIntegrationService.obtenerCompromiso(20L))
                .thenReturn(compromiso);

        when(pagoRepository.existsByFolioUnico("PF-001"))
                .thenReturn(false);

        when(folioGenerator.generarNumeroComprobante())
                .thenReturn("CPR-G");

        when(pagoRepository.existsByNumeroComprobante("CPR-G"))
                .thenReturn(false);

        Pago pago = new Pago();

        when(pagoMapper.toEntity(
                any(PagoRegistroRequest.class),
                eq("PF-001"),
                eq("CPR-G"),
                any(LocalDateTime.class),
                any(),
                any()
        )).thenReturn(pago);

        when(pagoRepository.save(pago)).thenReturn(pago);
        when(pagoMapper.toResponse(pago)).thenReturn(new PagoResponse());

        assertDoesNotThrow(() -> service.registrar(request));

        verify(folioGenerator).generarNumeroComprobante();
    }

    @Test
    void registrarNumeroComprobanteAgotaIntentos() {
        request.setNumeroComprobante(null);

        when(usuarioIntegrationService.obtenerUsuario(10L))
                .thenReturn(usuario);

        when(compromisoIntegrationService.obtenerCompromiso(20L))
                .thenReturn(compromiso);

        when(pagoRepository.existsByFolioUnico("PF-001"))
                .thenReturn(false);

        when(folioGenerator.generarNumeroComprobante())
                .thenReturn(
                        "CPR-1",
                        "CPR-2",
                        "CPR-3",
                        "CPR-4",
                        "CPR-5"
                );

        when(pagoRepository.existsByNumeroComprobante(anyString()))
                .thenReturn(true);

        assertThrows(
                FolioDuplicadoException.class,
                () -> service.registrar(request)
        );

        verify(folioGenerator, times(5))
                .generarNumeroComprobante();

        verify(pagoRepository, never()).save(any(Pago.class));
    }
}
