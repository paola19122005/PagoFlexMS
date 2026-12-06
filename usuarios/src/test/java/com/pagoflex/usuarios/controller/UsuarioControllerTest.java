package com.pagoflex.usuarios.controller;

import com.pagoflex.usuarios.dto.request.*;
import com.pagoflex.usuarios.dto.response.UsuarioPreguntaResponse;
import com.pagoflex.usuarios.dto.response.UsuarioResponse;
import com.pagoflex.usuarios.service.FotoPerfilService;
import com.pagoflex.usuarios.service.UsuarioService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class UsuarioControllerTest {

    private UsuarioService usuarioService;
    private FotoPerfilService fotoPerfilService;
    private UsuarioController controller;
    private UsuarioResponse response;

    @BeforeEach
    void setUp() {
        usuarioService = mock(UsuarioService.class);
        fotoPerfilService = mock(FotoPerfilService.class);
        controller = new UsuarioController(usuarioService, fotoPerfilService);
        response = new UsuarioResponse();
        response.setId(1L);
        response.setNombre("Usuario Prueba");
    }

    @Test
    void registrarDebeRetornarCreated() {
        UsuarioRegistroRequest request = new UsuarioRegistroRequest();
        when(usuarioService.registrar(request)).thenReturn(response);

        ResponseEntity<UsuarioResponse> resultado = controller.registrar(request);

        assertEquals(HttpStatus.CREATED, resultado.getStatusCode());
        assertSame(response, resultado.getBody());
        verify(usuarioService).registrar(request);
    }

    @Test
    void loginDebeRetornarUsuario() {
        UsuarioLoginRequest request = new UsuarioLoginRequest();
        when(usuarioService.login(request)).thenReturn(response);

        UsuarioResponse resultado = controller.login(request);

        assertSame(response, resultado);
        verify(usuarioService).login(request);
    }

    @Test
    void verificarRespuestaDebeDelegarConEmailYRespuesta() {
        UsuarioVerificarRespuestaRequest request = new UsuarioVerificarRespuestaRequest();
        request.setEmail("usuario@correo.cl");
        request.setRespuestaSeguridad("Respuesta");

        when(usuarioService.verificarRespuestaSeguridad("usuario@correo.cl", "Respuesta"))
                .thenReturn(response);

        UsuarioResponse resultado = controller.verificarRespuesta(request);

        assertSame(response, resultado);
        verify(usuarioService).verificarRespuestaSeguridad("usuario@correo.cl", "Respuesta");
    }

    @Test
    void listarTodosDebeRetornarUsuarios() {
        List<UsuarioResponse> usuarios = List.of(response);
        when(usuarioService.listarTodos()).thenReturn(usuarios);

        List<UsuarioResponse> resultado = controller.listarTodos();

        assertSame(usuarios, resultado);
        verify(usuarioService).listarTodos();
    }

    @Test
    void obtenerPorIdDebeDelegarIdentificador() {
        when(usuarioService.obtenerPorId(1L)).thenReturn(response);

        UsuarioResponse resultado = controller.obtenerPorId(1L);

        assertSame(response, resultado);
        verify(usuarioService).obtenerPorId(1L);
    }

    @Test
    void obtenerPorCorreoDebeDelegarEmail() {
        when(usuarioService.obtenerPorCorreo("usuario@correo.cl")).thenReturn(response);

        UsuarioResponse resultado = controller.obtenerPorCorreo("usuario@correo.cl");

        assertSame(response, resultado);
        verify(usuarioService).obtenerPorCorreo("usuario@correo.cl");
    }

    @Test
    void actualizarPerfilDebeDelegarIdYRequest() {
        UsuarioPerfilRequest request = new UsuarioPerfilRequest();
        when(usuarioService.actualizarPerfil(1L, request)).thenReturn(response);

        UsuarioResponse resultado = controller.actualizarPerfil(1L, request);

        assertSame(response, resultado);
        verify(usuarioService).actualizarPerfil(1L, request);
    }

    @Test
    void cambiarRolDebeDelegarIdYRequest() {
        UsuarioRolRequest request = new UsuarioRolRequest();
        when(usuarioService.cambiarRol(1L, request)).thenReturn(response);

        UsuarioResponse resultado = controller.cambiarRol(1L, request);

        assertSame(response, resultado);
        verify(usuarioService).cambiarRol(1L, request);
    }

    @Test
    void cambiarActivoDebeDelegarValorActivo() {
        UsuarioActivoRequest request = new UsuarioActivoRequest();
        request.setActivo(false);
        when(usuarioService.cambiarActivo(1L, false)).thenReturn(response);

        UsuarioResponse resultado = controller.cambiarActivo(1L, request);

        assertSame(response, resultado);
        verify(usuarioService).cambiarActivo(1L, false);
    }

    @Test
    void cambiarContrasenaDebeRetornarNoContent() {
        UsuarioCambioContrasenaRequest request = new UsuarioCambioContrasenaRequest();
        request.setActual("Anterior123!");
        request.setNueva("Nueva1234!");

        ResponseEntity<Void> resultado = controller.cambiarContrasena(1L, request);

        assertEquals(HttpStatus.NO_CONTENT, resultado.getStatusCode());
        assertNull(resultado.getBody());
        verify(usuarioService).cambiarContrasena(1L, "Anterior123!", "Nueva1234!");
    }

    @Test
    void obtenerPreguntaDebeDelegarEmail() {
        UsuarioPreguntaResponse pregunta = new UsuarioPreguntaResponse("¿Cuál es tu ciudad?");
        when(usuarioService.obtenerPreguntaSeguridad("usuario@correo.cl")).thenReturn(pregunta);

        UsuarioPreguntaResponse resultado = controller.obtenerPregunta("usuario@correo.cl");

        assertSame(pregunta, resultado);
        verify(usuarioService).obtenerPreguntaSeguridad("usuario@correo.cl");
    }

    @Test
    void resetContrasenaDebeRetornarNoContent() {
        UsuarioResetContrasenaRequest request = new UsuarioResetContrasenaRequest();
        request.setEmail("usuario@correo.cl");
        request.setRespuestaSeguridad("Respuesta");
        request.setNuevaPassword("Nueva1234!");

        ResponseEntity<Void> resultado = controller.resetContrasena(request);

        assertEquals(HttpStatus.NO_CONTENT, resultado.getStatusCode());
        assertNull(resultado.getBody());
        verify(usuarioService).resetContrasena(
                "usuario@correo.cl", "Respuesta", "Nueva1234!");
    }

    @Test
    void subirFotoDebeDelegarIdYArchivo() {
        MultipartFile archivo = mock(MultipartFile.class);
        when(fotoPerfilService.guardar(1L, archivo)).thenReturn(response);

        UsuarioResponse resultado = controller.subirFoto(1L, archivo);

        assertSame(response, resultado);
        verify(fotoPerfilService).guardar(1L, archivo);
    }

    @Test
    void obtenerFotoDebeRetornarOkConImagenJpeg() {
        byte[] foto = new byte[]{1, 2, 3};
        when(fotoPerfilService.obtener(1L)).thenReturn(foto);

        ResponseEntity<byte[]> resultado = controller.obtenerFoto(1L);

        assertEquals(HttpStatus.OK, resultado.getStatusCode());
        assertEquals(MediaType.IMAGE_JPEG, resultado.getHeaders().getContentType());
        assertArrayEquals(foto, resultado.getBody());
        verify(fotoPerfilService).obtener(1L);
    }

    @Test
    void obtenerFotoDebeRetornarNotFoundSiNoExiste() {
        when(fotoPerfilService.obtener(1L)).thenReturn(null);

        ResponseEntity<byte[]> resultado = controller.obtenerFoto(1L);

        assertEquals(HttpStatus.NOT_FOUND, resultado.getStatusCode());
        assertNull(resultado.getBody());
    }

    @Test
    void eliminarFotoDebeRetornarNoContent() {
        ResponseEntity<Void> resultado = controller.eliminarFoto(1L);

        assertEquals(HttpStatus.NO_CONTENT, resultado.getStatusCode());
        assertNull(resultado.getBody());
        verify(fotoPerfilService).eliminar(1L);
    }
}