package com.pagoflex.compromisos.service;

import com.pagoflex.compromisos.dto.request.CompromisoActualizacionVencimientoRequest;
import com.pagoflex.compromisos.dto.response.CompromisoResponse;
import com.pagoflex.compromisos.entity.Compromiso;
import com.pagoflex.compromisos.entity.EstadoCompromiso;
import com.pagoflex.compromisos.exception.CompromisoNoEncontradoException;
import com.pagoflex.compromisos.exception.CompromisoPersistenciaException;
import com.pagoflex.compromisos.exception.EstadoNoEncontradoException;
import com.pagoflex.compromisos.mapper.CompromisoMapper;
import com.pagoflex.compromisos.repository.CompromisoRepository;
import com.pagoflex.compromisos.repository.EstadoCompromisoRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Locale;
import java.util.Set;

@Service
public class CompromisoActualizacionVencimientoService {

    /** Unicos estados a los que puede llevar esta operacion. */
    private static final Set<String> ESTADOS_DESTINO = Set.of("PENDIENTE", "VENCIDO");

    /** Estados finales: un compromiso en alguno de ellos ya no cambia por vencimiento. */
    private static final Set<String> ESTADOS_FINALES = Set.of("PAGADO", "ANULADO");

    private final CompromisoRepository compromisoRepository;
    private final EstadoCompromisoRepository estadoCompromisoRepository;
    private final CompromisoMapper compromisoMapper;

    public CompromisoActualizacionVencimientoService(CompromisoRepository compromisoRepository,
                                                    EstadoCompromisoRepository estadoCompromisoRepository,
                                                    CompromisoMapper compromisoMapper) {
        this.compromisoRepository = compromisoRepository;
        this.estadoCompromisoRepository = estadoCompromisoRepository;
        this.compromisoMapper = compromisoMapper;
    }

    @Transactional
    public CompromisoResponse actualizarPorVencimiento(Integer idCompromiso,
                                                      CompromisoActualizacionVencimientoRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("La solicitud de actualización por vencimiento no puede ser nula");
        }
        if (request.getEstado() == null || request.getEstado().isBlank()) {
            throw new IllegalArgumentException("El estado es obligatorio");
        }
        if (request.getEstado().length() > 30) {
            throw new IllegalArgumentException("El estado no puede superar 30 caracteres");
        }
        if (request.getRecargoAplicado() == null) {
            throw new IllegalArgumentException("El recargo aplicado es obligatorio");
        }
        if (request.getRecargoAplicado() < 0) {
            throw new IllegalArgumentException("El recargo aplicado no puede ser negativo");
        }

        String estadoSolicitado = request.getEstado().trim().toUpperCase(Locale.ROOT);
        if (!ESTADOS_DESTINO.contains(estadoSolicitado)) {
            throw new IllegalArgumentException(
                    "Esta operación solo permite los estados PENDIENTE o VENCIDO");
        }

        Compromiso compromiso = compromisoRepository.findById(idCompromiso)
                .orElseThrow(() -> new CompromisoNoEncontradoException(
                        "Compromiso no encontrado: " + idCompromiso));

        // Evita que una lista desactualizada de otro dispositivo revierta un pago o una anulacion.
        String estadoActual = compromiso.getEstado().getNombre().trim().toUpperCase(Locale.ROOT);
        if (ESTADOS_FINALES.contains(estadoActual)) {
            throw new IllegalArgumentException(
                    "El compromiso " + idCompromiso + " está en estado " + estadoActual
                            + " y ya no admite cambios por vencimiento");
        }

        EstadoCompromiso estadoNuevo = estadoCompromisoRepository
                .findByNombre(estadoSolicitado)
                .orElseThrow(() -> new EstadoNoEncontradoException(
                        "Estado no encontrado: " + estadoSolicitado));

        boolean cambioEstado = !estadoNuevo.getNombre().equals(compromiso.getEstado().getNombre());

        compromiso.setEstado(estadoNuevo);
        compromiso.setRecargoAplicado(request.getRecargoAplicado());

        if (cambioEstado) {
            compromiso.setFechaCambioEstado(LocalDateTime.now());
        }

        try {
            Compromiso actualizado = compromisoRepository.save(compromiso);
            return compromisoMapper.toResponse(actualizado);
        } catch (DataIntegrityViolationException ex) {
            throw new CompromisoPersistenciaException("Error al actualizar el compromiso por vencimiento", ex);
        }
    }
}