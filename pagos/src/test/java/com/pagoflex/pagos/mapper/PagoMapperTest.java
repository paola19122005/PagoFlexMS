
package com.pagoflex.pagos.mapper;

import com.pagoflex.pagos.dto.request.ComprobanteRegistroRequest;
import com.pagoflex.pagos.dto.request.PagoRegistroRequest;
import com.pagoflex.pagos.dto.response.ComprobanteResponse;
import com.pagoflex.pagos.dto.response.PagoResponse;
import com.pagoflex.pagos.entity.Comprobante;
import com.pagoflex.pagos.entity.Pago;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class PagoMapperTest {

    private PagoMapper mapper;

    private final LocalDateTime fechaPago =
            LocalDateTime.of(2026, 12, 5, 14, 30);

    private final LocalDateTime fechaComprobante =
            LocalDateTime.of(2026, 12, 5, 14, 35);

    private final LocalDate fechaVencimiento =
            LocalDate.of(2026, 12, 10);

    @BeforeEach
    void setUp() {
        mapper = new PagoMapper();
    }

    private PagoRegistroRequest crearRequest() {
        PagoRegistroRequest request = new PagoRegistroRequest();
        request.setUsuarioId(1L);
        request.setCompromisoId(10L);
        request.setEmpresaId(100L);
        request.setMontoPagado(50000);
        request.setMetodoPago("  Transferencia  ");
        request.setCanal("Web");
        request.setFotoUri("foto.jpg");
        return request;
    }

    private Pago convertir(PagoRegistroRequest request) {
        return mapper.toEntity(
                request,
                "PF-001",
                "CPR-001",
                fechaPago,
                2,
                fechaVencimiento
        );
    }

    @Test
    void toEntityCanalNullUsaApp() {
        PagoRegistroRequest request = crearRequest();
        request.setCanal(null);

        Pago pago = convertir(request);

        assertEquals("App", pago.getCanal());
    }

    @Test
    void toEntityCanalVacioUsaApp() {
        PagoRegistroRequest request = crearRequest();
        request.setCanal("");

        Pago pago = convertir(request);

        assertEquals("App", pago.getCanal());
    }

    @Test
    void toEntityCanalConEspaciosUsaApp() {
        PagoRegistroRequest request = crearRequest();
        request.setCanal("   ");

        Pago pago = convertir(request);

        assertEquals("App", pago.getCanal());
    }

    @Test
    void toEntityCanalConEspaciosLateralesHaceTrim() {
        PagoRegistroRequest request = crearRequest();
        request.setCanal("  Portal  ");

        Pago pago = convertir(request);

        assertEquals("Portal", pago.getCanal());
    }

    @Test
    void toEntityComprobanteAnidadoUsaUriYFecha() {
        PagoRegistroRequest request = crearRequest();

        ComprobanteRegistroRequest comprobante =
                new ComprobanteRegistroRequest();

        comprobante.setUri("  comprobante.pdf  ");
        comprobante.setFecha(fechaComprobante);

        request.setComprobante(comprobante);

        Pago pago = convertir(request);

        assertEquals(
                "comprobante.pdf",
                pago.getComprobante().getUri()
        );

        assertEquals(
                fechaComprobante,
                pago.getComprobante().getFecha()
        );
    }

    @Test
    void toEntityComprobanteNullUsaUriPlana() {
        PagoRegistroRequest request = crearRequest();

        request.setComprobante(null);
        request.setComprobanteUri("  plano.pdf  ");
        request.setComprobanteFecha(fechaComprobante);

        Pago pago = convertir(request);

        assertEquals(
                "plano.pdf",
                pago.getComprobante().getUri()
        );

        assertEquals(
                fechaComprobante,
                pago.getComprobante().getFecha()
        );
    }

    @Test
    void toEntityUriAnidadaVaciaUsaUriPlana() {
        PagoRegistroRequest request = crearRequest();

        ComprobanteRegistroRequest comprobante =
                new ComprobanteRegistroRequest();

        comprobante.setUri("   ");
        comprobante.setFecha(fechaComprobante);

        request.setComprobante(comprobante);
        request.setComprobanteUri("  respaldo.pdf  ");

        Pago pago = convertir(request);

        assertEquals(
                "respaldo.pdf",
                pago.getComprobante().getUri()
        );
    }

    @Test
    void toEntitySinUrisUsaUriPredeterminada() {
        PagoRegistroRequest request = crearRequest();

        request.setComprobante(null);
        request.setComprobanteUri("   ");

        Pago pago = convertir(request);

        assertEquals(
                "pagoflex://comprobantes/PF-001",
                pago.getComprobante().getUri()
        );
    }

    @Test
    void toEntityFechaAnidadaNullUsaFechaPlana() {
        PagoRegistroRequest request = crearRequest();

        ComprobanteRegistroRequest comprobante =
                new ComprobanteRegistroRequest();

        comprobante.setUri("comprobante.pdf");
        comprobante.setFecha(null);

        request.setComprobante(comprobante);
        request.setComprobanteFecha(fechaComprobante);

        Pago pago = convertir(request);

        assertEquals(
                fechaComprobante,
                pago.getComprobante().getFecha()
        );
    }

    @Test
    void toEntitySinFechasDeComprobanteUsaFechaPago() {
        PagoRegistroRequest request = crearRequest();

        request.setComprobante(null);
        request.setComprobanteFecha(null);

        Pago pago = convertir(request);

        assertEquals(
                fechaPago,
                pago.getComprobante().getFecha()
        );
    }

    @Test
    void toEntityEnlazaPagoYComprobanteBidireccionalmente() {
        PagoRegistroRequest request = crearRequest();

        Pago pago = convertir(request);
        Comprobante comprobante = pago.getComprobante();

        assertNotNull(comprobante);
        assertSame(pago, comprobante.getPago());
        assertSame(comprobante, pago.getComprobante());
    }

    @Test
    void toEntityMapeaTodosLosCamposDelPago() {
        PagoRegistroRequest request = crearRequest();

        Pago pago = convertir(request);

        assertEquals("PF-001", pago.getFolioUnico());
        assertEquals("CPR-001", pago.getNumeroComprobante());
        assertEquals(1L, pago.getIdUsuario());
        assertEquals(10L, pago.getIdCompromiso());
        assertEquals(100L, pago.getIdEmpresa());
        assertEquals(50000, pago.getMontoPagado());
        assertEquals(2, pago.getCuotaPagada());
        assertEquals("Transferencia", pago.getMetodoPago());
        assertEquals(fechaPago, pago.getFechaPago());
        assertEquals(fechaVencimiento, pago.getFechaVencimientoCuota());
        assertEquals("Web", pago.getCanal());
        assertEquals("foto.jpg", pago.getFotoUri());
    }

    @Test
    void toResponsePagoConComprobante() {
        Pago pago = new Pago();
        pago.setId(1L);
        pago.setFolioUnico("PF-001");
        pago.setNumeroComprobante("CPR-001");
        pago.setIdUsuario(2L);
        pago.setIdCompromiso(3L);
        pago.setIdEmpresa(4L);
        pago.setMontoPagado(50000);
        pago.setCuotaPagada(2);
        pago.setMetodoPago("Transferencia");
        pago.setFechaPago(fechaPago);
        pago.setFechaVencimientoCuota(fechaVencimiento);
        pago.setCanal("Web");
        pago.setFotoUri("foto.jpg");

        Comprobante comprobante = new Comprobante();
        comprobante.setId(20L);
        comprobante.setUri("comprobante.pdf");
        comprobante.setFecha(fechaComprobante);
        comprobante.setPago(pago);

        pago.setComprobante(comprobante);

        PagoResponse response = mapper.toResponse(pago);

        assertEquals(1L, response.getId());
        assertEquals("PF-001", response.getFolioUnico());
        assertEquals("CPR-001", response.getNumeroComprobante());
        assertEquals(2L, response.getUsuarioId());
        assertEquals(3L, response.getCompromisoId());
        assertEquals(4L, response.getEmpresaId());
        assertEquals(50000, response.getMontoPagado());
        assertEquals(2, response.getCuotaPagada());
        assertEquals("Transferencia", response.getMetodoPago());
        assertEquals(fechaPago, response.getFechaPago());
        assertEquals(fechaVencimiento, response.getFechaVencimientoCuota());
        assertEquals("Web", response.getCanal());
        assertEquals("foto.jpg", response.getFotoUri());

        assertNotNull(response.getComprobante());
        assertEquals(20L, response.getComprobante().getId());
        assertEquals(1L, response.getComprobante().getIdPago());
        assertEquals("comprobante.pdf", response.getComprobante().getUri());
        assertEquals(fechaComprobante, response.getComprobante().getFecha());
    }

    @Test
    void toResponsePagoSinComprobante() {
        Pago pago = new Pago();
        pago.setId(1L);
        pago.setFolioUnico("PF-001");
        pago.setComprobante(null);

        PagoResponse response = mapper.toResponse(pago);

        assertEquals(1L, response.getId());
        assertNull(response.getComprobante());
    }

    @Test
    void toResponseComprobanteConPago() {
        Pago pago = new Pago();
        pago.setId(15L);

        Comprobante comprobante = new Comprobante();
        comprobante.setId(20L);
        comprobante.setUri("comprobante.pdf");
        comprobante.setFecha(fechaComprobante);
        comprobante.setPago(pago);

        ComprobanteResponse response =
                mapper.toResponse(comprobante);

        assertEquals(20L, response.getId());
        assertEquals(15L, response.getIdPago());
        assertEquals("comprobante.pdf", response.getUri());
        assertEquals(fechaComprobante, response.getFecha());
    }

    @Test
    void toResponseComprobanteSinPago() {
        Comprobante comprobante = new Comprobante();
        comprobante.setId(20L);
        comprobante.setUri("comprobante.pdf");
        comprobante.setFecha(fechaComprobante);
        comprobante.setPago(null);

        ComprobanteResponse response =
                mapper.toResponse(comprobante);

        assertEquals(20L, response.getId());
        assertNull(response.getIdPago());
        assertEquals("comprobante.pdf", response.getUri());
        assertEquals(fechaComprobante, response.getFecha());
    }
}
