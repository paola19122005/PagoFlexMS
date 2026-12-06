
package com.pagoflex.compromisos.service;

import com.pagoflex.compromisos.dto.response.CompromisoResponse;
import com.pagoflex.compromisos.entity.Compromiso;
import com.pagoflex.compromisos.entity.EstadoCompromiso;
import com.pagoflex.compromisos.exception.CompromisoNoEncontradoException;
import com.pagoflex.compromisos.exception.EstadoNoEncontradoException;
import com.pagoflex.compromisos.mapper.CompromisoMapper;
import com.pagoflex.compromisos.repository.CompromisoRepository;
import com.pagoflex.compromisos.repository.EstadoCompromisoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CompromisoConsultaServiceTest {

    @Mock
    private CompromisoRepository compromisoRepository;

    @Mock
    private EstadoCompromisoRepository estadoCompromisoRepository;

    @Mock
    private CompromisoMapper compromisoMapper;

    @InjectMocks
    private CompromisoConsultaService service;

    @Test
    void obtenerPorId() {
        Compromiso compromiso = new Compromiso();
        CompromisoResponse esperado = new CompromisoResponse();

        when(compromisoRepository.findById(1))
                .thenReturn(Optional.of(compromiso));
        when(compromisoMapper.toResponse(compromiso))
                .thenReturn(esperado);

        CompromisoResponse resultado = service.obtenerPorId(1);

        assertSame(esperado, resultado);
        verify(compromisoRepository).findById(1);
        verify(compromisoMapper).toResponse(compromiso);
    }

    @Test
    void obtenerPorFolio() {
        Compromiso compromiso = new Compromiso();
        CompromisoResponse esperado = new CompromisoResponse();

        when(compromisoRepository.findByFolio("F-001"))
                .thenReturn(Optional.of(compromiso));
        when(compromisoMapper.toResponse(compromiso))
                .thenReturn(esperado);

        CompromisoResponse resultado = service.obtenerPorFolio("F-001");

        assertSame(esperado, resultado);
        verify(compromisoRepository).findByFolio("F-001");
        verify(compromisoMapper).toResponse(compromiso);
    }

    @Test
    void listarPorUsuario() {
        Compromiso compromiso = new Compromiso();

        when(compromisoRepository.findByIdUsuarioFinal(1))
                .thenReturn(List.of(compromiso));
        when(compromisoMapper.toResponse(compromiso))
                .thenReturn(new CompromisoResponse());

        List<CompromisoResponse> resultado = service.listarPorUsuario(1);

        assertEquals(1, resultado.size());
        verify(compromisoRepository).findByIdUsuarioFinal(1);
        verify(compromisoMapper).toResponse(compromiso);
    }

    @Test
    void listarPorEmpresa() {
        Compromiso compromiso = new Compromiso();

        when(compromisoRepository.findByIdEmpresa(1))
                .thenReturn(List.of(compromiso));
        when(compromisoMapper.toResponse(compromiso))
                .thenReturn(new CompromisoResponse());

        List<CompromisoResponse> resultado = service.listarPorEmpresa(1);

        assertEquals(1, resultado.size());
        verify(compromisoRepository).findByIdEmpresa(1);
        verify(compromisoMapper).toResponse(compromiso);
    }

    @Test
    void listarPorUsuarioYEmpresa() {
        Compromiso compromiso = new Compromiso();

        when(compromisoRepository.findByIdUsuarioFinalAndIdEmpresa(1, 2))
                .thenReturn(List.of(compromiso));
        when(compromisoMapper.toResponse(compromiso))
                .thenReturn(new CompromisoResponse());

        List<CompromisoResponse> resultado =
                service.listarPorUsuarioYEmpresa(1, 2);

        assertEquals(1, resultado.size());
        verify(compromisoRepository)
                .findByIdUsuarioFinalAndIdEmpresa(1, 2);
        verify(compromisoMapper).toResponse(compromiso);
    }

    @Test
    void listarPorEstado() {
        EstadoCompromiso estado = new EstadoCompromiso();
        Compromiso compromiso = new Compromiso();

        when(estadoCompromisoRepository.findByNombre("Pendiente"))
                .thenReturn(Optional.of(estado));
        when(compromisoRepository.findByEstado(estado))
                .thenReturn(List.of(compromiso));
        when(compromisoMapper.toResponse(compromiso))
                .thenReturn(new CompromisoResponse());

        List<CompromisoResponse> resultado =
                service.listarPorEstado("Pendiente");

        assertEquals(1, resultado.size());
        verify(estadoCompromisoRepository).findByNombre("Pendiente");
        verify(compromisoRepository).findByEstado(estado);
        verify(compromisoMapper).toResponse(compromiso);
    }

    @Test
    void listarTodos() {
        Compromiso compromiso = new Compromiso();

        when(compromisoRepository.findAll())
                .thenReturn(List.of(compromiso));
        when(compromisoMapper.toResponse(compromiso))
                .thenReturn(new CompromisoResponse());

        List<CompromisoResponse> resultado = service.listarTodos();

        assertEquals(1, resultado.size());
        verify(compromisoRepository).findAll();
        verify(compromisoMapper).toResponse(compromiso);
    }

    @Test
    void notFoundId() {
        when(compromisoRepository.findById(1))
                .thenReturn(Optional.empty());

        assertThrows(
                CompromisoNoEncontradoException.class,
                () -> service.obtenerPorId(1)
        );

        verify(compromisoMapper, never()).toResponse(any(Compromiso.class));
    }

    @Test
    void notFoundFolio() {
        when(compromisoRepository.findByFolio("F-999"))
                .thenReturn(Optional.empty());

        assertThrows(
                CompromisoNoEncontradoException.class,
                () -> service.obtenerPorFolio("F-999")
        );

        verify(compromisoMapper, never()).toResponse(any(Compromiso.class));
    }

    @Test
    void estadoNoEncontrado() {
        when(estadoCompromisoRepository.findByNombre("X"))
                .thenReturn(Optional.empty());

        assertThrows(
                EstadoNoEncontradoException.class,
                () -> service.listarPorEstado("X")
        );

        verify(compromisoRepository, never()).findByEstado(any());
    }
}
