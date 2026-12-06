
package com.pagoflex.pagos.service;

import com.pagoflex.pagos.dto.request.CompromisoNuevaCuotaRequest;
import com.pagoflex.pagos.dto.request.CompromisoPagoRequest;
import com.pagoflex.pagos.dto.response.CompromisoRemotoResponse;
import com.pagoflex.pagos.exception.ComunicacionServicioException;
import com.pagoflex.pagos.exception.CompromisoNoEncontradoException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class CompromisoIntegrationServiceTest {

    private RestTemplate restTemplate;
    private CompromisoIntegrationService service;

    @BeforeEach
    void setUp() {
        restTemplate = mock(RestTemplate.class);
        service = new CompromisoIntegrationService(
                restTemplate,
                "http://compromisos"
        );
    }

    @Test
    void obtenerCompromisoOk() {
        CompromisoRemotoResponse compromiso =
                new CompromisoRemotoResponse();

        when(restTemplate.getForObject(
                "http://compromisos/api/compromisos/{id}",
                CompromisoRemotoResponse.class,
                10L
        )).thenReturn(compromiso);

        CompromisoRemotoResponse resultado =
                service.obtenerCompromiso(10L);

        assertSame(compromiso, resultado);
    }

    @Test
    void obtenerCompromisoNullLanzaExcepcion() {
        when(restTemplate.getForObject(
                anyString(),
                eq(CompromisoRemotoResponse.class),
                eq(10L)
        )).thenReturn(null);

        assertThrows(
                CompromisoNoEncontradoException.class,
                () -> service.obtenerCompromiso(10L)
        );
    }

    @Test
    void obtenerCompromiso404LanzaExcepcion() {
        when(restTemplate.getForObject(
                anyString(),
                eq(CompromisoRemotoResponse.class),
                eq(10L)
        )).thenThrow(
                new HttpClientErrorException(HttpStatus.NOT_FOUND)
        );

        assertThrows(
                CompromisoNoEncontradoException.class,
                () -> service.obtenerCompromiso(10L)
        );
    }

    @Test
    void obtenerCompromiso500LanzaComunicacionServicioException() {
        when(restTemplate.getForObject(
                anyString(),
                eq(CompromisoRemotoResponse.class),
                eq(10L)
        )).thenThrow(
                new HttpServerErrorException(HttpStatus.INTERNAL_SERVER_ERROR)
        );

        assertThrows(
                ComunicacionServicioException.class,
                () -> service.obtenerCompromiso(10L)
        );
    }

    @Test
    void obtenerCompromisoErrorConexionLanzaComunicacionServicioException() {
        when(restTemplate.getForObject(
                anyString(),
                eq(CompromisoRemotoResponse.class),
                eq(10L)
        )).thenThrow(
                new ResourceAccessException("Error de conexión")
        );

        assertThrows(
                ComunicacionServicioException.class,
                () -> service.obtenerCompromiso(10L)
        );
    }

    @Test
    void marcarComoPagadoEnviaEstadoYDatosDelCompromiso() {
        CompromisoRemotoResponse compromiso =
                new CompromisoRemotoResponse();
        compromiso.setIdCompromiso(20L);
        compromiso.setNumeroCuota((short) 2);
        compromiso.setFechaVencimiento(LocalDate.now().plusDays(5));
        compromiso.setRecargoAplicado(1500);

        CompromisoRemotoResponse respuesta =
                new CompromisoRemotoResponse();

        when(restTemplate.exchange(
                eq("http://compromisos/api/compromisos/{id}/pago"),
                eq(HttpMethod.PUT),
                any(HttpEntity.class),
                eq(CompromisoRemotoResponse.class),
                eq(20L)
        )).thenReturn(ResponseEntity.ok(respuesta));

        CompromisoRemotoResponse resultado =
                service.marcarComoPagado(compromiso);

        assertSame(respuesta, resultado);

        verify(restTemplate).exchange(
                eq("http://compromisos/api/compromisos/{id}/pago"),
                eq(HttpMethod.PUT),
                any(HttpEntity.class),
                eq(CompromisoRemotoResponse.class),
                eq(20L)
        );
    }

    @Test
    void marcarComoPagadoConFechaNullUsaFechaActual() {
        CompromisoRemotoResponse compromiso =
                new CompromisoRemotoResponse();
        compromiso.setIdCompromiso(20L);
        compromiso.setNumeroCuota((short) 1);
        compromiso.setFechaVencimiento(null);
        compromiso.setRecargoAplicado(100);

        when(restTemplate.exchange(
                anyString(),
                eq(HttpMethod.PUT),
                any(HttpEntity.class),
                eq(CompromisoRemotoResponse.class),
                eq(20L)
        )).thenReturn(ResponseEntity.ok(new CompromisoRemotoResponse()));

        service.marcarComoPagado(compromiso);

        verify(restTemplate).exchange(
                anyString(),
                eq(HttpMethod.PUT),
                argThat(entity -> {
                    CompromisoPagoRequest request =
                            (CompromisoPagoRequest) entity.getBody();

                    return request != null
                            && "Pagado".equals(request.getEstado())
                            && LocalDate.now().equals(request.getFechaVencimiento());
                }),
                eq(CompromisoRemotoResponse.class),
                eq(20L)
        );
    }

    @Test
    void marcarComoPagadoConRecargoNullUsaCero() {
        CompromisoRemotoResponse compromiso =
                new CompromisoRemotoResponse();
        compromiso.setIdCompromiso(20L);
        compromiso.setNumeroCuota((short) 1);
        compromiso.setFechaVencimiento(LocalDate.now());
        compromiso.setRecargoAplicado(null);

        when(restTemplate.exchange(
                anyString(),
                eq(HttpMethod.PUT),
                any(HttpEntity.class),
                eq(CompromisoRemotoResponse.class),
                eq(20L)
        )).thenReturn(ResponseEntity.ok(new CompromisoRemotoResponse()));

        service.marcarComoPagado(compromiso);

        verify(restTemplate).exchange(
                anyString(),
                eq(HttpMethod.PUT),
                argThat(entity -> {
                    CompromisoPagoRequest request =
                            (CompromisoPagoRequest) entity.getBody();

                    return request != null
                            && Integer.valueOf(0).equals(
                                    request.getRecargoAplicado()
                            );
                }),
                eq(CompromisoRemotoResponse.class),
                eq(20L)
        );
    }

    @Test
    void marcarComoPagadoErrorHttpLanzaComunicacionServicioException() {
        CompromisoRemotoResponse compromiso =
                new CompromisoRemotoResponse();
        compromiso.setIdCompromiso(20L);

        when(restTemplate.exchange(
                anyString(),
                eq(HttpMethod.PUT),
                any(HttpEntity.class),
                eq(CompromisoRemotoResponse.class),
                eq(20L)
        )).thenThrow(
                new HttpServerErrorException(HttpStatus.INTERNAL_SERVER_ERROR)
        );

        assertThrows(
                ComunicacionServicioException.class,
                () -> service.marcarComoPagado(compromiso)
        );
    }

    @Test
    void marcarComoPagadoErrorConexionLanzaComunicacionServicioException() {
        CompromisoRemotoResponse compromiso =
                new CompromisoRemotoResponse();
        compromiso.setIdCompromiso(20L);

        when(restTemplate.exchange(
                anyString(),
                eq(HttpMethod.PUT),
                any(HttpEntity.class),
                eq(CompromisoRemotoResponse.class),
                eq(20L)
        )).thenThrow(
                new ResourceAccessException("Error de conexión")
        );

        assertThrows(
                ComunicacionServicioException.class,
                () -> service.marcarComoPagado(compromiso)
        );
    }

    @Test
    void crearSiguienteCuotaConNumeroCuotaNullNoHacePost() {
        CompromisoRemotoResponse compromiso =
                new CompromisoRemotoResponse();
        compromiso.setNumeroCuota(null);
        compromiso.setTotalCuotas((short) 3);
        compromiso.setFechaVencimiento(LocalDate.now());

        service.crearSiguienteCuota(compromiso);

        verify(restTemplate, never()).postForObject(
                anyString(),
                any(),
                eq(CompromisoRemotoResponse.class)
        );
    }

    @Test
    void crearSiguienteCuotaConTotalCuotasNullNoHacePost() {
        CompromisoRemotoResponse compromiso =
                new CompromisoRemotoResponse();
        compromiso.setNumeroCuota((short) 1);
        compromiso.setTotalCuotas(null);
        compromiso.setFechaVencimiento(LocalDate.now());

        service.crearSiguienteCuota(compromiso);

        verify(restTemplate, never()).postForObject(
                anyString(),
                any(),
                eq(CompromisoRemotoResponse.class)
        );
    }

    @Test
    void crearSiguienteCuotaCuandoNoQuedanCuotasNoHacePost() {
        CompromisoRemotoResponse compromiso =
                new CompromisoRemotoResponse();
        compromiso.setNumeroCuota((short) 3);
        compromiso.setTotalCuotas((short) 3);
        compromiso.setFechaVencimiento(LocalDate.now());

        service.crearSiguienteCuota(compromiso);

        verify(restTemplate, never()).postForObject(
                anyString(),
                any(),
                eq(CompromisoRemotoResponse.class)
        );
    }

    @Test
    void crearSiguienteCuotaConFechaNullNoHacePost() {
        CompromisoRemotoResponse compromiso =
                new CompromisoRemotoResponse();
        compromiso.setNumeroCuota((short) 1);
        compromiso.setTotalCuotas((short) 3);
        compromiso.setFechaVencimiento(null);

        service.crearSiguienteCuota(compromiso);

        verify(restTemplate, never()).postForObject(
                anyString(),
                any(),
                eq(CompromisoRemotoResponse.class)
        );
    }

    @Test
    void crearSiguienteCuotaEnviaDatosDeLaCuotaSiguiente() {
        CompromisoRemotoResponse compromiso =
                new CompromisoRemotoResponse();
        compromiso.setIdCompromiso(30L);
        compromiso.setIdUsuarioFinal(10L);
        compromiso.setIdEmpresa(5L);
        compromiso.setConcepto("Cuota mensual");
        compromiso.setNumeroCuota((short) 1);
        compromiso.setTotalCuotas((short) 4);
        compromiso.setMonto(25000);
        compromiso.setFechaVencimiento(LocalDate.now().plusMonths(2));

        when(restTemplate.postForObject(
                eq("http://compromisos/api/compromisos"),
                any(CompromisoNuevaCuotaRequest.class),
                eq(CompromisoRemotoResponse.class)
        )).thenReturn(new CompromisoRemotoResponse());

        service.crearSiguienteCuota(compromiso);

        verify(restTemplate).postForObject(
                eq("http://compromisos/api/compromisos"),
                argThat(obj -> {
                    CompromisoNuevaCuotaRequest request =
                            (CompromisoNuevaCuotaRequest) obj;

                    return request.getIdUsuarioFinal().equals(10L)
                            && request.getIdEmpresa().equals(5L)
                            && request.getConcepto().equals("Cuota mensual")
                            && request.getNumeroCuota().equals((short) 2)
                            && request.getTotalCuotas().equals((short) 4)
                            && request.getMonto().equals(25000)
                            && request.getFechaVencimiento() != null;
                }),
                eq(CompromisoRemotoResponse.class)
        );
    }

    @Test
    void crearSiguienteCuotaConFechaPasadaAvanzaHastaFechaNoVencida() {
        CompromisoRemotoResponse compromiso =
                new CompromisoRemotoResponse();
        compromiso.setIdCompromiso(30L);
        compromiso.setNumeroCuota((short) 1);
        compromiso.setTotalCuotas((short) 3);
        compromiso.setFechaVencimiento(LocalDate.now().minusMonths(3));

        when(restTemplate.postForObject(
                anyString(),
                any(CompromisoNuevaCuotaRequest.class),
                eq(CompromisoRemotoResponse.class)
        )).thenReturn(new CompromisoRemotoResponse());

        service.crearSiguienteCuota(compromiso);

        verify(restTemplate).postForObject(
                anyString(),
                argThat(obj -> {
                    CompromisoNuevaCuotaRequest request =
                            (CompromisoNuevaCuotaRequest) obj;

                    return request.getFechaVencimiento() != null
                            && !request.getFechaVencimiento().isBefore(LocalDate.now());
                }),
                eq(CompromisoRemotoResponse.class)
        );
    }

    @Test
    void crearSiguienteCuotaNoPropagaErrorDeComunicacion() {
        CompromisoRemotoResponse compromiso =
                new CompromisoRemotoResponse();
        compromiso.setIdCompromiso(30L);
        compromiso.setNumeroCuota((short) 1);
        compromiso.setTotalCuotas((short) 3);
        compromiso.setFechaVencimiento(LocalDate.now().plusMonths(1));

        when(restTemplate.postForObject(
                anyString(),
                any(CompromisoNuevaCuotaRequest.class),
                eq(CompromisoRemotoResponse.class)
        )).thenThrow(
                new ResourceAccessException("Error de conexión")
        );

        assertDoesNotThrow(
                () -> service.crearSiguienteCuota(compromiso)
        );
    }

    @Test
    void normalizaBaseUrlConBarraFinal() {
        CompromisoIntegrationService serviceConBarra =
                new CompromisoIntegrationService(
                        restTemplate,
                        "http://compromisos/"
                );

        when(restTemplate.getForObject(
                "http://compromisos/api/compromisos/{id}",
                CompromisoRemotoResponse.class,
                15L
        )).thenReturn(new CompromisoRemotoResponse());

        assertNotNull(serviceConBarra.obtenerCompromiso(15L));
    }
}
