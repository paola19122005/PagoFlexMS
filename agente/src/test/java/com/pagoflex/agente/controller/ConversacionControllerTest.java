package com.pagoflex.agente.controller;

import com.pagoflex.agente.dto.request.ConversacionEstadoRequest;
import com.pagoflex.agente.dto.request.ConversacionRegistroRequest;
import com.pagoflex.agente.dto.request.MensajeRegistroRequest;
import com.pagoflex.agente.dto.response.ConversacionResponse;
import com.pagoflex.agente.dto.response.MensajeResponse;
import com.pagoflex.agente.service.ConversacionService;
import com.pagoflex.agente.service.MensajeService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ConversacionControllerTest {

    @Mock
    private ConversacionService conversacionService;

    @Mock
    private MensajeService mensajeService;

    @InjectMocks
    private ConversacionController controller;

    private ConversacionResponse conversacion;
    private MensajeResponse mensaje;

    @BeforeEach
    void setUp() {
        conversacion = new ConversacionResponse();
        conversacion.setId(1L);
        conversacion.setIdUsuario(10L);
        conversacion.setEstado("PENDIENTE");

        mensaje = new MensajeResponse();
        mensaje.setId(1L);
        mensaje.setIdConversacion(1L);
        mensaje.setIdRemitente(10L);
        mensaje.setRolRemitente("USUARIO");
        mensaje.setContenido("Hola");
    }

    @Test
    void crearDevuelveCreatedConConversacion() {
        ConversacionRegistroRequest request = new ConversacionRegistroRequest();

        when(conversacionService.crear(request)).thenReturn(conversacion);

        ResponseEntity<ConversacionResponse> response = controller.crear(request);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertSame(conversacion, response.getBody());
        verify(conversacionService).crear(request);
    }

    @Test
    void listarTodosDevuelveConversaciones() {
        when(conversacionService.listarTodos()).thenReturn(List.of(conversacion));

        List<ConversacionResponse> response = controller.listarTodos();

        assertEquals(1, response.size());
        assertSame(conversacion, response.get(0));
        verify(conversacionService).listarTodos();
    }

    @Test
    void listarTodosCuandoNoHayConversacionesDevuelveListaVacia() {
        when(conversacionService.listarTodos()).thenReturn(List.of());

        List<ConversacionResponse> response = controller.listarTodos();

        assertTrue(response.isEmpty());
        verify(conversacionService).listarTodos();
    }

    @Test
    void obtenerPorIdDevuelveConversacion() {
        when(conversacionService.obtenerPorId(1L)).thenReturn(conversacion);

        ConversacionResponse response = controller.obtenerPorId(1L);

        assertSame(conversacion, response);
        verify(conversacionService).obtenerPorId(1L);
    }

    @Test
    void listarPorUsuarioDevuelveConversaciones() {
        when(conversacionService.listarPorUsuario(10L)).thenReturn(List.of(conversacion));

        List<ConversacionResponse> response = controller.listarPorUsuario(10L);

        assertEquals(1, response.size());
        assertSame(conversacion, response.get(0));
        verify(conversacionService).listarPorUsuario(10L);
    }

    @Test
    void listarPorUsuarioSinConversacionesDevuelveListaVacia() {
        when(conversacionService.listarPorUsuario(10L)).thenReturn(List.of());

        List<ConversacionResponse> response = controller.listarPorUsuario(10L);

        assertTrue(response.isEmpty());
        verify(conversacionService).listarPorUsuario(10L);
    }

    @Test
    void actualizarEstadoDevuelveConversacionActualizada() {
        ConversacionEstadoRequest request = new ConversacionEstadoRequest();
        request.setEstado("CERRADA");

        when(conversacionService.actualizarEstado(1L, request)).thenReturn(conversacion);

        ConversacionResponse response = controller.actualizarEstado(1L, request);

        assertSame(conversacion, response);
        verify(conversacionService).actualizarEstado(1L, request);
    }

    @Test
    void listarMensajesDevuelveMensajes() {
        when(mensajeService.listarPorConversacion(1L)).thenReturn(List.of(mensaje));

        List<MensajeResponse> response = controller.listarMensajes(1L);

        assertEquals(1, response.size());
        assertSame(mensaje, response.get(0));
        verify(mensajeService).listarPorConversacion(1L);
    }

    @Test
    void listarMensajesSinResultadosDevuelveListaVacia() {
        when(mensajeService.listarPorConversacion(1L)).thenReturn(List.of());

        List<MensajeResponse> response = controller.listarMensajes(1L);

        assertTrue(response.isEmpty());
        verify(mensajeService).listarPorConversacion(1L);
    }

    @Test
    void registrarMensajeDevuelveCreated() {
        MensajeRegistroRequest request = new MensajeRegistroRequest();

        when(mensajeService.registrar(1L, request)).thenReturn(mensaje);

        ResponseEntity<MensajeResponse> response = controller.registrarMensaje(1L, request);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertSame(mensaje, response.getBody());
        verify(mensajeService).registrar(1L, request);
    }
}
