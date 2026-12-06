package com.pagoflex.usuarios.service;

import com.pagoflex.usuarios.entity.Usuario;
import com.pagoflex.usuarios.exception.UsuarioNoEncontradoException;
import com.pagoflex.usuarios.mapper.UsuarioMapper;
import com.pagoflex.usuarios.repository.UsuarioRepository;
import com.pagoflex.usuarios.security.PasswordHasher;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceConsultasTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private PasswordHasher passwordHasher;

    private UsuarioService service;

    @BeforeEach
    void setUp() {
        service = new UsuarioService(usuarioRepository, new UsuarioMapper(), passwordHasher);
    }

    private Usuario crearUsuario(Long id, String nombre, String email) {
        Usuario usuario = new Usuario();
        usuario.setId(id);
        usuario.setNombre(nombre);
        usuario.setEmail(email);
        usuario.setRol("USUARIO");
        usuario.setActivo(true);
        return usuario;
    }

    @Test
    void listarTodos_conUsuarios_devuelveListaCompleta() {
        Usuario primero = crearUsuario(1L, "Ana Perez", "ana@correo.cl");
        Usuario segundo = crearUsuario(2L, "Juan Soto", "juan@correo.cl");

        when(usuarioRepository.findAll()).thenReturn(List.of(primero, segundo));

        var resultado = service.listarTodos();

        assertEquals(2, resultado.size());
        assertEquals("Ana Perez", resultado.get(0).getNombre());
        assertEquals("Juan Soto", resultado.get(1).getNombre());
        verify(usuarioRepository).findAll();
    }

    @Test
    void listarTodos_sinUsuarios_devuelveListaVacia() {
        when(usuarioRepository.findAll()).thenReturn(List.of());

        var resultado = service.listarTodos();

        assertNotNull(resultado);
        assertTrue(resultado.isEmpty());
        verify(usuarioRepository).findAll();
    }

    @Test
    void obtenerPorId_usuarioExistente_devuelveUsuario() {
        Usuario usuario = crearUsuario(10L, "Ana Perez", "ana@correo.cl");

        when(usuarioRepository.findById(10L)).thenReturn(Optional.of(usuario));

        var resultado = service.obtenerPorId(10L);

        assertNotNull(resultado);
        assertEquals(10L, resultado.getId());
        assertEquals("Ana Perez", resultado.getNombre());
        assertEquals("ana@correo.cl", resultado.getEmail());
        verify(usuarioRepository).findById(10L);
    }

    @Test
    void obtenerPorId_usuarioInexistente_lanzaExcepcion() {
        when(usuarioRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(
                UsuarioNoEncontradoException.class,
                () -> service.obtenerPorId(99L)
        );

        verify(usuarioRepository).findById(99L);
    }

    @Test
    void obtenerPorCorreo_usuarioExistente_devuelveUsuario() {
        Usuario usuario = crearUsuario(5L, "Ana Perez", "ana@correo.cl");

        when(usuarioRepository.buscarPorIdentificador("ana@correo.cl"))
                .thenReturn(Optional.of(usuario));

        var resultado = service.obtenerPorCorreo("ana@correo.cl");

        assertNotNull(resultado);
        assertEquals(5L, resultado.getId());
        assertEquals("ana@correo.cl", resultado.getEmail());
        verify(usuarioRepository).buscarPorIdentificador("ana@correo.cl");
    }

    @Test
    void obtenerPorCorreo_correoConEspacios_normalizaIdentificador() {
        Usuario usuario = crearUsuario(5L, "Ana Perez", "ana@correo.cl");

        when(usuarioRepository.buscarPorIdentificador("ana@correo.cl"))
                .thenReturn(Optional.of(usuario));

        var resultado = service.obtenerPorCorreo("  ana@correo.cl  ");

        assertNotNull(resultado);
        assertEquals("ana@correo.cl", resultado.getEmail());
        verify(usuarioRepository).buscarPorIdentificador("ana@correo.cl");
    }

    @Test
    void obtenerPorCorreo_usuarioInexistente_lanzaExcepcion() {
        when(usuarioRepository.buscarPorIdentificador("nadie@correo.cl"))
                .thenReturn(Optional.empty());

        assertThrows(
                UsuarioNoEncontradoException.class,
                () -> service.obtenerPorCorreo("nadie@correo.cl")
        );
    }

    @Test
    void obtenerPorCorreo_correoNulo_lanzaExcepcion() {
        when(usuarioRepository.buscarPorIdentificador(""))
                .thenReturn(Optional.empty());

        assertThrows(
                UsuarioNoEncontradoException.class,
                () -> service.obtenerPorCorreo(null)
        );
    }
}