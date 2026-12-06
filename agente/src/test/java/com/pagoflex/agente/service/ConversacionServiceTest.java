
package com.pagoflex.agente.service;

import com.pagoflex.agente.dto.request.ConversacionEstadoRequest;
import com.pagoflex.agente.dto.request.ConversacionRegistroRequest;
import com.pagoflex.agente.dto.response.ConversacionResponse;
import com.pagoflex.agente.entity.Conversacion;
import com.pagoflex.agente.exception.ConversacionNoEncontradaException;
import com.pagoflex.agente.mapper.ConversacionMapper;
import com.pagoflex.agente.repository.ConversacionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ConversacionServiceTest {

    @Mock
    private ConversacionRepository conversacionRepository;

    @Mock
    private ConversacionMapper conversacionMapper;

    @InjectMocks
    private ConversacionService conversacionService;

    private Conversacion conversacion;
    private ConversacionResponse response;

    @BeforeEach
    void setUp() {
        conversacion = new Conversacion();
        conversacion.setId(1L);
        conversacion.setIdUsuario(10L);
        conversacion.setFechaCreacion("06-12-2026 10:00");
        conversacion.setEstado("PENDIENTE");

        response = new ConversacionResponse();
        response.setId(1L);
        response.setIdUsuario(10L);
        response.setFechaCreacion("06-12-2026 10:00");
        response.setEstado("PENDIENTE");
    }

    @Test
    void crearMapeaYGuarda() {
        ConversacionRegistroRequest request = new ConversacionRegistroRequest();
        when(conversacionMapper.toEntity(request)).thenReturn(conversacion);
        when(conversacionRepository.save(conversacion)).thenReturn(conversacion);
        when(conversacionMapper.toResponse(conversacion)).thenReturn(response);

        ConversacionResponse resultado = conversacionService.crear(request);

        assertSame(response, resultado);
        verify(conversacionMapper).toEntity(request);
        verify(conversacionRepository).save(conversacion);
        verify(conversacionMapper).toResponse(conversacion);
    }

    @Test
    void obtenerPorIdExistente() {
        when(conversacionRepository.findById(1L)).thenReturn(Optional.of(conversacion));
        when(conversacionMapper.toResponse(conversacion)).thenReturn(response);

        ConversacionResponse resultado = conversacionService.obtenerPorId(1L);

        assertSame(response, resultado);
        verify(conversacionRepository).findById(1L);
        verify(conversacionMapper).toResponse(conversacion);
    }

    @Test
    void obtenerPorIdInexistenteLanzaExcepcion() {
        when(conversacionRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(
                ConversacionNoEncontradaException.class,
                () -> conversacionService.obtenerPorId(99L)
        );

        verify(conversacionMapper, never()).toResponse(any());
    }

    @Test
    void listarTodosConElementos() {
        when(conversacionRepository.findAll()).thenReturn(List.of(conversacion));
        when(conversacionMapper.toResponse(conversacion)).thenReturn(response);

        List<ConversacionResponse> resultado = conversacionService.listarTodos();

        assertEquals(1, resultado.size());
        assertSame(response, resultado.get(0));
    }

    @Test
    void listarTodosVacio() {
        when(conversacionRepository.findAll()).thenReturn(List.of());

        List<ConversacionResponse> resultado = conversacionService.listarTodos();

        assertNotNull(resultado);
        assertTrue(resultado.isEmpty());
        verifyNoInteractions(conversacionMapper);
    }

    @Test
    void listarPorUsuarioConElementos() {
        when(conversacionRepository.findByIdUsuario(10L))
                .thenReturn(List.of(conversacion));
        when(conversacionMapper.toResponse(conversacion)).thenReturn(response);

        List<ConversacionResponse> resultado =
                conversacionService.listarPorUsuario(10L);

        assertEquals(1, resultado.size());
        assertSame(response, resultado.get(0));
    }

    @Test
    void listarPorUsuarioVacio() {
        when(conversacionRepository.findByIdUsuario(99L))
                .thenReturn(List.of());

        List<ConversacionResponse> resultado =
                conversacionService.listarPorUsuario(99L);

        assertNotNull(resultado);
        assertTrue(resultado.isEmpty());
        verifyNoInteractions(conversacionMapper);
    }

    @Test
    void actualizarEstadoExistente() {
        ConversacionEstadoRequest request = new ConversacionEstadoRequest();
        request.setEstado("FINALIZADO");

        when(conversacionRepository.findById(1L))
                .thenReturn(Optional.of(conversacion));
        when(conversacionRepository.save(conversacion))
                .thenReturn(conversacion);
        when(conversacionMapper.toResponse(conversacion))
                .thenReturn(response);

        ConversacionResponse resultado =
                conversacionService.actualizarEstado(1L, request);

        assertSame(response, resultado);
        assertEquals("FINALIZADO", conversacion.getEstado());
        verify(conversacionRepository).save(conversacion);
    }

    @Test
    void actualizarEstadoInexistenteLanzaExcepcion() {
        ConversacionEstadoRequest request = new ConversacionEstadoRequest();
        request.setEstado("FINALIZADO");

        when(conversacionRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                ConversacionNoEncontradaException.class,
                () -> conversacionService.actualizarEstado(99L, request)
        );

        verify(conversacionRepository, never()).save(any());
        verifyNoInteractions(conversacionMapper);
    }
}
