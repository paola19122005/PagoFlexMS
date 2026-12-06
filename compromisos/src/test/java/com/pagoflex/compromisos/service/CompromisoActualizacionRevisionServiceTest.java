package com.pagoflex.compromisos.service;

import com.pagoflex.compromisos.dto.response.CompromisoResponse;
import com.pagoflex.compromisos.entity.Compromiso;
import com.pagoflex.compromisos.entity.EstadoCompromiso;
import com.pagoflex.compromisos.exception.CompromisoNoEncontradoException;
import com.pagoflex.compromisos.exception.CompromisoPersistenciaException;
import com.pagoflex.compromisos.exception.ErrorConfiguracionCatalogoException;
import com.pagoflex.compromisos.mapper.CompromisoMapper;
import com.pagoflex.compromisos.repository.CompromisoRepository;
import com.pagoflex.compromisos.repository.EstadoCompromisoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CompromisoActualizacionRevisionServiceTest {

    @Mock
    private CompromisoRepository compromisoRepository;

    @Mock
    private EstadoCompromisoRepository estadoCompromisoRepository;

    @Mock
    private CompromisoMapper compromisoMapper;

    @InjectMocks
    private CompromisoActualizacionRevisionService service;

    private Compromiso crearCompromiso() {
        Compromiso compromiso = new Compromiso();

        EstadoCompromiso estadoActual = new EstadoCompromiso();
        estadoActual.setNombre("PENDIENTE");

        compromiso.setEstado(estadoActual);
        compromiso.setFechaCambioEstado(LocalDateTime.of(2026, 1, 1, 10, 0));

        return compromiso;
    }

    private EstadoCompromiso crearEstadoRevision() {
        EstadoCompromiso estado = new EstadoCompromiso();
        estado.setNombre("EN_REVISION");
        return estado;
    }

    @Test
    void cambiaEstadoARevision() {
        Compromiso compromiso = crearCompromiso();
        EstadoCompromiso estadoRevision = crearEstadoRevision();

        when(compromisoRepository.findById(1))
                .thenReturn(Optional.of(compromiso));

        when(estadoCompromisoRepository.findByNombre("EN_REVISION"))
                .thenReturn(Optional.of(estadoRevision));

        when(compromisoRepository.save(compromiso))
                .thenReturn(compromiso);

        when(compromisoMapper.toResponse(compromiso))
                .thenReturn(new CompromisoResponse());

        CompromisoResponse resultado = service.actualizarRevision(1);

        assertNotNull(resultado);
        assertEquals("EN_REVISION", compromiso.getEstado().getNombre());
        assertNotNull(compromiso.getFechaCambioEstado());

        verify(compromisoRepository).save(compromiso);
    }

    @Test
    void noCambiaFechaSiYaEstaEnRevision() {
        Compromiso compromiso = crearCompromiso();
        EstadoCompromiso estadoRevision = crearEstadoRevision();

        compromiso.setEstado(estadoRevision);

        LocalDateTime fechaOriginal = compromiso.getFechaCambioEstado();

        when(compromisoRepository.findById(1))
                .thenReturn(Optional.of(compromiso));

        when(estadoCompromisoRepository.findByNombre("EN_REVISION"))
                .thenReturn(Optional.of(estadoRevision));

        when(compromisoRepository.save(compromiso))
                .thenReturn(compromiso);

        when(compromisoMapper.toResponse(compromiso))
                .thenReturn(new CompromisoResponse());

        CompromisoResponse resultado = service.actualizarRevision(1);

        assertNotNull(resultado);
        assertEquals(fechaOriginal, compromiso.getFechaCambioEstado());

        verify(compromisoRepository).save(compromiso);
    }

    @Test
    void lanzaNotFoundCuandoNoExisteCompromiso() {
        when(compromisoRepository.findById(1))
                .thenReturn(Optional.empty());

        assertThrows(
                CompromisoNoEncontradoException.class,
                () -> service.actualizarRevision(1)
        );

        verifyNoInteractions(estadoCompromisoRepository);
        verify(compromisoRepository, never()).save(any());
    }

    @Test
    void lanzaErrorCuandoNoExisteEstadoRevision() {
        Compromiso compromiso = crearCompromiso();

        when(compromisoRepository.findById(1))
                .thenReturn(Optional.of(compromiso));

        when(estadoCompromisoRepository.findByNombre("EN_REVISION"))
                .thenReturn(Optional.empty());

        assertThrows(
                ErrorConfiguracionCatalogoException.class,
                () -> service.actualizarRevision(1)
        );

        verify(compromisoRepository, never()).save(any());
    }

    @Test
    void lanzaErrorPersistenciaCuandoFallaElGuardado() {
        Compromiso compromiso = crearCompromiso();
        EstadoCompromiso estadoRevision = crearEstadoRevision();

        when(compromisoRepository.findById(1))
                .thenReturn(Optional.of(compromiso));

        when(estadoCompromisoRepository.findByNombre("EN_REVISION"))
                .thenReturn(Optional.of(estadoRevision));

        when(compromisoRepository.save(compromiso))
                .thenThrow(new DataIntegrityViolationException("Error de integridad"));

        assertThrows(
                CompromisoPersistenciaException.class,
                () -> service.actualizarRevision(1)
        );

        verify(compromisoRepository).save(compromiso);
    }
}