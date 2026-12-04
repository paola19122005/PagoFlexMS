package com.pagoflex.pagos.service;

import com.pagoflex.pagos.dto.request.CompromisoPagoRequest;
import com.pagoflex.pagos.dto.response.CompromisoRemotoResponse;
import com.pagoflex.pagos.exception.ComunicacionServicioException;
import com.pagoflex.pagos.exception.CompromisoNoEncontradoException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import com.pagoflex.pagos.dto.request.CompromisoNuevaCuotaRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.time.LocalDate;

@Service
public class CompromisoIntegrationService {

    private static final String ESTADO_PAGADO = "Pagado";
    private static final Logger log = LoggerFactory.getLogger(CompromisoIntegrationService.class);
    

    private final RestTemplate restTemplate;
    private final String baseUrl;

        /**
     * Crea la cuota siguiente (numeroCuota + 1) cuando el compromiso pagado aun
     * tiene cuotas por delante. Igual que la app: mantiene el dia de vencimiento
     * y, si quedo en el pasado, avanza hasta el primer mes futuro.
     * Un fallo aqui no revierte el pago: solo se registra en el log.
     */
    public void crearSiguienteCuota(CompromisoRemotoResponse pagado) {
        Short cuota = pagado.getNumeroCuota();
        Short total = pagado.getTotalCuotas();
        if (cuota == null || total == null || cuota >= total || pagado.getFechaVencimiento() == null) {
            return;
        }

        CompromisoNuevaCuotaRequest request = new CompromisoNuevaCuotaRequest();
        request.setIdUsuarioFinal(pagado.getIdUsuarioFinal());
        request.setIdEmpresa(pagado.getIdEmpresa());
        request.setConcepto(pagado.getConcepto());
        request.setNumeroCuota((short) (cuota + 1));
        request.setTotalCuotas(total);
        request.setMonto(pagado.getMonto());
        request.setFechaVencimiento(calcularSiguienteVencimiento(pagado.getFechaVencimiento()));

        try {
            restTemplate.postForObject(baseUrl + "/api/compromisos", request, CompromisoRemotoResponse.class);
        } catch (RestClientException ex) {
            log.warn("No se pudo crear la cuota {} del compromiso {}: {}",
                    cuota + 1, pagado.getIdCompromiso(), ex.getMessage());
        }
    }

    private LocalDate calcularSiguienteVencimiento(LocalDate actual) {
        LocalDate siguiente = actual.plusMonths(1);
        LocalDate hoy = LocalDate.now();
        while (siguiente.isBefore(hoy)) {
            siguiente = siguiente.plusMonths(1);
        }
        return siguiente;
    }

    public CompromisoIntegrationService(RestTemplate restTemplate,
                                        @Value("${compromisos.base-url:http://compromisos}") String baseUrl) {
        this.restTemplate = restTemplate;
        this.baseUrl = normalizar(baseUrl);
    }

    public CompromisoRemotoResponse obtenerCompromiso(Long compromisoId) {
        try {
            CompromisoRemotoResponse compromiso = restTemplate.getForObject(
                    baseUrl + "/api/compromisos/{id}", CompromisoRemotoResponse.class, compromisoId);
            if (compromiso == null) {
                throw new CompromisoNoEncontradoException("Compromiso no encontrado: " + compromisoId);
            }
            return compromiso;
        } catch (HttpStatusCodeException ex) {
            if (ex.getStatusCode().isSameCodeAs(HttpStatusCode.valueOf(404))) {
                throw new CompromisoNoEncontradoException("Compromiso no encontrado: " + compromisoId);
            }
            throw new ComunicacionServicioException(
                    "No fue posible consultar el compromiso " + compromisoId + " en el microservicio compromisos", ex);
        } catch (RestClientException ex) {
            throw new ComunicacionServicioException(
                    "No fue posible comunicarse con el microservicio compromisos", ex);
        }
    }

    public CompromisoRemotoResponse marcarComoPagado(CompromisoRemotoResponse compromiso) {
        CompromisoPagoRequest request = new CompromisoPagoRequest();
        request.setEstado(ESTADO_PAGADO);
        request.setNumeroCuota(compromiso.getNumeroCuota());
        request.setFechaVencimiento(compromiso.getFechaVencimiento() != null
                ? compromiso.getFechaVencimiento()
                : LocalDate.now());
        request.setRecargoAplicado(compromiso.getRecargoAplicado() != null
                ? compromiso.getRecargoAplicado()
                : 0);

        try {
            ResponseEntity<CompromisoRemotoResponse> response = restTemplate.exchange(
                    baseUrl + "/api/compromisos/{id}/pago",
                    HttpMethod.PUT,
                    new HttpEntity<>(request),
                    CompromisoRemotoResponse.class,
                    compromiso.getIdCompromiso());
            return response.getBody();
        } catch (HttpStatusCodeException ex) {
            throw new ComunicacionServicioException(
                    "No fue posible actualizar el compromiso " + compromiso.getIdCompromiso()
                            + " a estado PAGADO", ex);
        } catch (RestClientException ex) {
            throw new ComunicacionServicioException(
                    "No fue posible comunicarse con el microservicio compromisos", ex);
        }
    }

    private String normalizar(String url) {
        return url.endsWith("/") ? url.substring(0, url.length() - 1) : url;
    }
}
