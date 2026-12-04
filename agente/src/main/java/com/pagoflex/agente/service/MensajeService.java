package com.pagoflex.agente.service;

import com.pagoflex.agente.dto.request.MensajeRegistroRequest;
import com.pagoflex.agente.dto.response.MensajeResponse;
import com.pagoflex.agente.entity.Mensaje;
import com.pagoflex.agente.exception.ConversacionNoEncontradaException;
import com.pagoflex.agente.mapper.MensajeMapper;
import com.pagoflex.agente.repository.ConversacionRepository;
import com.pagoflex.agente.repository.MensajeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class MensajeService {

    private static final String ROL_USUARIO = "USUARIO";
    private static final String ROL_SISTEMA = "SISTEMA";
    private static final String MENSAJE_SISTEMA =
            "Los agentes están ocupados en este momento. Por favor, espera en línea y un agente se comunicará contigo.";

    private final MensajeRepository mensajeRepository;
    private final ConversacionRepository conversacionRepository;
    private final MensajeMapper mensajeMapper;

    public MensajeService(MensajeRepository mensajeRepository,
                          ConversacionRepository conversacionRepository,
                          MensajeMapper mensajeMapper) {
        this.mensajeRepository = mensajeRepository;
        this.conversacionRepository = conversacionRepository;
        this.mensajeMapper = mensajeMapper;
    }

    @Transactional(readOnly = true)
    public List<MensajeResponse> listarPorConversacion(Long idConversacion) {
        if (!conversacionRepository.existsById(idConversacion)) {
            throw new ConversacionNoEncontradaException("Conversacion no encontrada: " + idConversacion);
        }
        return mensajeRepository.findByIdConversacionOrderByIdAsc(idConversacion).stream()
                .map(mensajeMapper::toResponse)
                .toList();
    }

    /**
     * Registra el mensaje. Igual que la app: tras el primer mensaje de un USUARIO en
     * una conversacion sin mensaje del sistema, agrega el aviso automatico.
     */
    @Transactional
    public MensajeResponse registrar(Long idConversacion, MensajeRegistroRequest request) {
        if (!conversacionRepository.existsById(idConversacion)) {
            throw new ConversacionNoEncontradaException("Conversacion no encontrada: " + idConversacion);
        }
        Mensaje mensaje = mensajeMapper.toEntity(idConversacion, request);
        Mensaje guardado = mensajeRepository.save(mensaje);

        boolean esDeUsuario = ROL_USUARIO.equalsIgnoreCase(request.getRolRemitente().trim());
        if (esDeUsuario
                && !mensajeRepository.existsByIdConversacionAndRolRemitente(idConversacion, ROL_SISTEMA)) {
            Mensaje sistema = new Mensaje();
            sistema.setIdConversacion(idConversacion);
            sistema.setIdRemitente(0L);
            sistema.setRolRemitente(ROL_SISTEMA);
            sistema.setContenido(MENSAJE_SISTEMA);
            sistema.setFechaHora(request.getFechaHora());
            mensajeRepository.save(sistema);
        }
        return mensajeMapper.toResponse(guardado);
    }
}