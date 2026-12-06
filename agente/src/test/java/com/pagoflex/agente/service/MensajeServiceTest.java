package com.pagoflex.agente.service;

import com.pagoflex.agente.dto.request.MensajeRegistroRequest;
import com.pagoflex.agente.dto.response.MensajeResponse;
import com.pagoflex.agente.entity.Mensaje;
import com.pagoflex.agente.exception.ConversacionNoEncontradaException;
import com.pagoflex.agente.mapper.MensajeMapper;
import com.pagoflex.agente.repository.ConversacionRepository;
import com.pagoflex.agente.repository.MensajeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MensajeServiceTest {

    @Mock
    private MensajeRepository mensajeRepository;

    @Mock
    private ConversacionRepository conversacionRepository;

    private MensajeService mensajeService;

    private MensajeRegistroRequest request;

    @BeforeEach
    void setUp() {
        mensajeService = new MensajeService(
                mensajeRepository,
                conversacionRepository,
                new MensajeMapper()
        );

        request = new MensajeRegistroRequest();
        request.setIdRemitente(15L);
        request.setRolRemitente("USUARIO");
        request.setContenido("Necesito ayuda con mi compromiso");
        request.setFechaHora("05-12-2026 23:00");
    }

    private void configurarGuardado() {
        when(mensajeRepository.save(any(Mensaje.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
    }

    @Test
    void listarPorConversacionExistente() {
        Mensaje mensaje = crearMensaje();

        when(conversacionRepository.existsById(10L)).thenReturn(true);
        when(mensajeRepository.findByIdConversacionOrderByIdAsc(10L))
                .thenReturn(List.of(mensaje));

        List<MensajeResponse> resultado =
                mensajeService.listarPorConversacion(10L);

        assertEquals(1, resultado.size());
        assertEquals("USUARIO", resultado.get(0).getRolRemitente());
        assertEquals("Mensaje de prueba", resultado.get(0).getContenido());

        verify(mensajeRepository).findByIdConversacionOrderByIdAsc(10L);
    }

    @Test
    void listarPorConversacionInexistente() {
        when(conversacionRepository.existsById(10L)).thenReturn(false);

        assertThrows(
                ConversacionNoEncontradaException.class,
                () -> mensajeService.listarPorConversacion(10L)
        );

        verify(mensajeRepository, never())
                .findByIdConversacionOrderByIdAsc(anyLong());
    }

    @Test
    void registrarMensajeDeUsuarioAgregaAvisoSistema() {
        configurarGuardado();

        when(conversacionRepository.existsById(10L)).thenReturn(true);
        when(mensajeRepository.existsByIdConversacionAndRolRemitente(10L, "SISTEMA"))
                .thenReturn(false);

        MensajeResponse resultado = mensajeService.registrar(10L, request);

        ArgumentCaptor<Mensaje> captor = ArgumentCaptor.forClass(Mensaje.class);
        verify(mensajeRepository, times(2)).save(captor.capture());

        List<Mensaje> guardados = captor.getAllValues();

        assertEquals("USUARIO", guardados.get(0).getRolRemitente());
        assertEquals("Necesito ayuda con mi compromiso",
                guardados.get(0).getContenido());

        Mensaje aviso = guardados.get(1);

        assertEquals(10L, aviso.getIdConversacion());
        assertEquals(0L, aviso.getIdRemitente());
        assertEquals("SISTEMA", aviso.getRolRemitente());
        assertTrue(aviso.getContenido().contains("Los agentes están ocupados"));
        assertEquals(request.getFechaHora(), aviso.getFechaHora());

        assertEquals("USUARIO", resultado.getRolRemitente());

        verify(mensajeRepository)
                .existsByIdConversacionAndRolRemitente(10L, "SISTEMA");
    }

    @Test
    void registrarUsuarioConRolEnMinusculasAgregaAvisoSistema() {
        configurarGuardado();

        request.setRolRemitente("usuario");

        when(conversacionRepository.existsById(10L)).thenReturn(true);
        when(mensajeRepository.existsByIdConversacionAndRolRemitente(10L, "SISTEMA"))
                .thenReturn(false);

        mensajeService.registrar(10L, request);

        verify(mensajeRepository, times(2)).save(any(Mensaje.class));
    }

    @Test
    void registrarUsuarioConEspaciosEnRolAgregaAvisoSistema() {
        configurarGuardado();

        request.setRolRemitente(" USUARIO ");

        when(conversacionRepository.existsById(10L)).thenReturn(true);
        when(mensajeRepository.existsByIdConversacionAndRolRemitente(10L, "SISTEMA"))
                .thenReturn(false);

        mensajeService.registrar(10L, request);

        verify(mensajeRepository, times(2)).save(any(Mensaje.class));
    }

    @Test
    void registrarMensajeDeAgenteNoAgregaAvisoSistema() {
        configurarGuardado();

        request.setRolRemitente("AGENTE");

        when(conversacionRepository.existsById(10L)).thenReturn(true);

        mensajeService.registrar(10L, request);

        verify(mensajeRepository, times(1)).save(any(Mensaje.class));
        verify(mensajeRepository, never())
                .existsByIdConversacionAndRolRemitente(anyLong(), anyString());
    }

    @Test
    void registrarMensajeCuandoYaExisteAvisoSistemaNoLoDuplica() {
        configurarGuardado();

        when(conversacionRepository.existsById(10L)).thenReturn(true);
        when(mensajeRepository.existsByIdConversacionAndRolRemitente(10L, "SISTEMA"))
                .thenReturn(true);

        mensajeService.registrar(10L, request);

        verify(mensajeRepository, times(1)).save(any(Mensaje.class));
        verify(mensajeRepository)
                .existsByIdConversacionAndRolRemitente(10L, "SISTEMA");
    }

    @Test
    void registrarMensajeEnConversacionInexistente() {
        when(conversacionRepository.existsById(10L)).thenReturn(false);

        assertThrows(
                ConversacionNoEncontradaException.class,
                () -> mensajeService.registrar(10L, request)
        );

        verify(mensajeRepository, never()).save(any(Mensaje.class));
        verify(mensajeRepository, never())
                .existsByIdConversacionAndRolRemitente(anyLong(), anyString());
    }

    private Mensaje crearMensaje() {
        Mensaje mensaje = new Mensaje();
        mensaje.setId(1L);
        mensaje.setIdConversacion(10L);
        mensaje.setIdRemitente(15L);
        mensaje.setRolRemitente("USUARIO");
        mensaje.setContenido("Mensaje de prueba");
        mensaje.setFechaHora("05-12-2026 23:00");
        return mensaje;
    }
}