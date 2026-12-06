package com.pagoflex.usuarios.service;

import com.pagoflex.usuarios.dto.request.UsuarioPerfilRequest;
import com.pagoflex.usuarios.entity.Usuario;
import com.pagoflex.usuarios.exception.EmailDuplicadoException;
import com.pagoflex.usuarios.exception.UsuarioNoEncontradoException;
import com.pagoflex.usuarios.mapper.UsuarioMapper;
import com.pagoflex.usuarios.repository.UsuarioRepository;
import com.pagoflex.usuarios.security.PasswordHasher;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UsuarioServicePerfilTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private PasswordHasher passwordHasher;

    private UsuarioService service;

    @BeforeEach
    void setUp() {
        service = new UsuarioService(usuarioRepository, new UsuarioMapper(), passwordHasher);
    }

    private Usuario crearUsuario() {
        Usuario usuario = new Usuario();
        usuario.setId(1L);
        usuario.setNombre("Ana Perez");
        usuario.setEmail("ana@correo.cl");
        usuario.setRol("USUARIO");
        usuario.setActivo(true);
        usuario.setTelefono("912345678");
        usuario.setComuna("Renca");
        usuario.setPreguntaSeguridad("¿Nombre de tu mascota?");
        usuario.setRespuestaSeguridad("firulais");
        return usuario;
    }

    private UsuarioPerfilRequest perfilValido() {
        UsuarioPerfilRequest request = new UsuarioPerfilRequest();
        request.setNombre("Ana Maria Perez");
        request.setEmail("ana@correo.cl");
        request.setTelefono("912345678");
        request.setComuna("Huechuraba");
        request.setPreguntaSeguridad("¿Nombre de tu mascota?");
        request.setRespuestaSeguridad("Firulais");
        request.setAvisosDias(5);
        request.setAvisosActivos(true);
        request.setFotoUri("foto.png");
        return request;
    }

    @Test
    void actualizarPerfil_usuarioInexistente_lanzaExcepcion() {
        when(usuarioRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(
                UsuarioNoEncontradoException.class,
                () -> service.actualizarPerfil(99L, perfilValido())
        );

        verify(usuarioRepository, never()).save(any());
    }

    @Test
    void actualizarPerfil_actualizacionCompleta_guardaCambios() {
        Usuario usuario = crearUsuario();

        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));
        when(usuarioRepository.save(any(Usuario.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        UsuarioPerfilRequest request = perfilValido();

        var resultado = service.actualizarPerfil(1L, request);

        assertNotNull(resultado);

        ArgumentCaptor<Usuario> captor = ArgumentCaptor.forClass(Usuario.class);
        verify(usuarioRepository).save(captor.capture());

        Usuario guardado = captor.getValue();

        assertEquals("Ana Maria Perez", guardado.getNombre());
        assertEquals("ana@correo.cl", guardado.getEmail());
        assertEquals("Huechuraba", guardado.getComuna());
        assertEquals(5, guardado.getAvisosDias());
        assertEquals("foto.png", guardado.getFotoUri());
    }

    @Test
    void actualizarPerfil_nombreInvalido_lanzaExcepcion() {
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(crearUsuario()));

        UsuarioPerfilRequest request = new UsuarioPerfilRequest();
        request.setNombre("AB");

        assertThrows(
                IllegalArgumentException.class,
                () -> service.actualizarPerfil(1L, request)
        );

        verify(usuarioRepository, never()).save(any());
    }

    @Test
    void actualizarPerfil_emailInvalido_lanzaExcepcion() {
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(crearUsuario()));

        UsuarioPerfilRequest request = new UsuarioPerfilRequest();
        request.setEmail("correo-invalido");

        assertThrows(
                IllegalArgumentException.class,
                () -> service.actualizarPerfil(1L, request)
        );

        verify(usuarioRepository, never()).save(any());
    }

    @Test
    void actualizarPerfil_emailDuplicado_lanzaExcepcion() {
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(crearUsuario()));
        when(usuarioRepository.existsByEmailIgnoreCase("otro@correo.cl")).thenReturn(true);

        UsuarioPerfilRequest request = new UsuarioPerfilRequest();
        request.setEmail("otro@correo.cl");

        assertThrows(
                EmailDuplicadoException.class,
                () -> service.actualizarPerfil(1L, request)
        );

        verify(usuarioRepository, never()).save(any());
    }

    @Test
    void actualizarPerfil_correoSinCambios_noConsultaDuplicados() {
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(crearUsuario()));
        when(usuarioRepository.save(any(Usuario.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        UsuarioPerfilRequest request = new UsuarioPerfilRequest();
        request.setEmail("ana@correo.cl");

        var resultado = service.actualizarPerfil(1L, request);

        assertNotNull(resultado);
        verify(usuarioRepository, never()).existsByEmailIgnoreCase(anyString());
        verify(usuarioRepository).save(any(Usuario.class));
    }

    @Test
    void actualizarPerfil_actualizacionParcial_conservaDatosNoInformados() {
        Usuario usuario = crearUsuario();

        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));
        when(usuarioRepository.save(any(Usuario.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        UsuarioPerfilRequest request = new UsuarioPerfilRequest();
        request.setComuna("Conchali");

        service.actualizarPerfil(1L, request);

        ArgumentCaptor<Usuario> captor = ArgumentCaptor.forClass(Usuario.class);
        verify(usuarioRepository).save(captor.capture());

        Usuario guardado = captor.getValue();

        assertEquals("Ana Perez", guardado.getNombre());
        assertEquals("ana@correo.cl", guardado.getEmail());
        assertEquals("Conchali", guardado.getComuna());
        assertEquals("912345678", guardado.getTelefono());
    }

    @Test
    void actualizarPerfil_preguntaSeguridadVacia_lanzaExcepcion() {
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(crearUsuario()));

        UsuarioPerfilRequest request = new UsuarioPerfilRequest();
        request.setPreguntaSeguridad("   ");

        assertThrows(
                IllegalArgumentException.class,
                () -> service.actualizarPerfil(1L, request)
        );

        verify(usuarioRepository, never()).save(any());
    }

    @Test
    void actualizarPerfil_respuestaSeguridadVacia_lanzaExcepcion() {
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(crearUsuario()));

        UsuarioPerfilRequest request = new UsuarioPerfilRequest();
        request.setRespuestaSeguridad("   ");

        assertThrows(
                IllegalArgumentException.class,
                () -> service.actualizarPerfil(1L, request)
        );

        verify(usuarioRepository, never()).save(any());
    }
}