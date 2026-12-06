
package com.pagoflex.usuarios.service;

import com.pagoflex.usuarios.entity.Usuario;
import com.pagoflex.usuarios.exception.CredencialesInvalidasException;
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

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceEstadoContrasenaTest {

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
        usuario.setSalt("salt123");
        usuario.setPasswordHash("hash123");
        usuario.setPreguntaSeguridad("¿Nombre de tu mascota?");
        usuario.setRespuestaSeguridad("firulais");
        return usuario;
    }

    private void prepararUsuario(Usuario usuario) {
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));
        lenient().when(usuarioRepository.save(any(Usuario.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
    }

    @Test
    void cambiarActivo_usuarioInexistente_lanzaExcepcion() {
        when(usuarioRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(
                UsuarioNoEncontradoException.class,
                () -> service.cambiarActivo(99L, true)
        );

        verify(usuarioRepository, never()).save(any());
    }

    @Test
    void cambiarActivo_activarUsuario_guardaEstadoActivo() {
        Usuario usuario = crearUsuario();
        usuario.setActivo(false);
        prepararUsuario(usuario);

        service.cambiarActivo(1L, true);

        verify(usuarioRepository).save(usuario);
    }

    @Test
    void cambiarActivo_desactivarUsuario_guardaEstadoInactivo() {
        Usuario usuario = crearUsuario();
        prepararUsuario(usuario);

        service.cambiarActivo(1L, false);

        verify(usuarioRepository).save(usuario);
    }

    @Test
    void cambiarContrasena_usuarioInexistente_lanzaExcepcion() {
        when(usuarioRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(
                UsuarioNoEncontradoException.class,
                () -> service.cambiarContrasena(99L, "Actual123!", "Nueva123!")
        );

        verify(usuarioRepository, never()).save(any());
    }

    @Test
    void cambiarContrasena_actualIncorrecta_lanzaExcepcion() {
        Usuario usuario = crearUsuario();
        prepararUsuario(usuario);

        when(passwordHasher.verificar("Incorrecta123!", "salt123", "hash123"))
                .thenReturn(false);

        assertThrows(
                CredencialesInvalidasException.class,
                () -> service.cambiarContrasena(1L, "Incorrecta123!", "Nueva123!")
        );

        verify(usuarioRepository, never()).save(any());
    }

    @Test
    void cambiarContrasena_nuevaContrasenaInvalida_lanzaExcepcion() {
        Usuario usuario = crearUsuario();
        prepararUsuario(usuario);

        when(passwordHasher.verificar("Actual123!", "salt123", "hash123"))
                .thenReturn(true);
        when(passwordHasher.validar("123")).thenReturn(List.of("Contraseña inválida"));

        assertThrows(
                IllegalArgumentException.class,
                () -> service.cambiarContrasena(1L, "Actual123!", "123")
        );

        verify(usuarioRepository, never()).save(any());
    }

    @Test
    void cambiarContrasena_exitoso_actualizaHash() {
        Usuario usuario = crearUsuario();
        prepararUsuario(usuario);

        when(passwordHasher.verificar("Actual123!", "salt123", "hash123"))
                .thenReturn(true);
        when(passwordHasher.validar("Nueva123!")).thenReturn(List.of());
        when(passwordHasher.generarSalt()).thenReturn("nuevoSalt");
        when(passwordHasher.hash("Nueva123!", "nuevoSalt")).thenReturn("nuevoHash");

        service.cambiarContrasena(1L, "Actual123!", "Nueva123!");

        ArgumentCaptor<Usuario> captor = ArgumentCaptor.forClass(Usuario.class);
        verify(usuarioRepository).save(captor.capture());

        assertEquals("nuevoSalt", captor.getValue().getSalt());
        assertEquals("nuevoHash", captor.getValue().getPasswordHash());
    }

    @Test
    void obtenerPreguntaSeguridad_usuarioInexistente_lanzaExcepcion() {
        when(usuarioRepository.buscarPorIdentificador("nadie@correo.cl"))
                .thenReturn(Optional.empty());

        assertThrows(
                UsuarioNoEncontradoException.class,
                () -> service.obtenerPreguntaSeguridad("nadie@correo.cl")
        );
    }

    @Test
    void obtenerPreguntaSeguridad_usuarioExistente_devuelvePregunta() {
        Usuario usuario = crearUsuario();

        when(usuarioRepository.buscarPorIdentificador("ana@correo.cl"))
                .thenReturn(Optional.of(usuario));

        var resultado = service.obtenerPreguntaSeguridad("ana@correo.cl");

        assertNotNull(resultado);
    }

    @Test
    void verificarRespuestaSeguridad_usuarioInexistente_lanzaExcepcion() {
        when(usuarioRepository.buscarPorIdentificador("nadie@correo.cl"))
                .thenReturn(Optional.empty());

        assertThrows(
                UsuarioNoEncontradoException.class,
                () -> service.verificarRespuestaSeguridad("nadie@correo.cl", "firulais")
        );
    }

    @Test
    void verificarRespuestaSeguridad_respuestaIncorrecta_lanzaExcepcion() {
        Usuario usuario = crearUsuario();

        when(usuarioRepository.buscarPorIdentificador("ana@correo.cl"))
                .thenReturn(Optional.of(usuario));

        assertThrows(
                CredencialesInvalidasException.class,
                () -> service.verificarRespuestaSeguridad("ana@correo.cl", "otro")
        );
    }

    @Test
    void verificarRespuestaSeguridad_respuestaCorrectaIgnoraMayusculasYEspacios() {
        Usuario usuario = crearUsuario();

        when(usuarioRepository.buscarPorIdentificador("ana@correo.cl"))
                .thenReturn(Optional.of(usuario));

        var resultado = service.verificarRespuestaSeguridad(
                "ana@correo.cl",
                "  FIRULAIS  "
        );

        assertNotNull(resultado);
    }

    @Test
    void resetContrasena_usuarioInexistente_lanzaExcepcion() {
        when(usuarioRepository.buscarPorIdentificador("nadie@correo.cl"))
                .thenReturn(Optional.empty());

        assertThrows(
                UsuarioNoEncontradoException.class,
                () -> service.resetContrasena("nadie@correo.cl", "firulais", "Nueva123!")
        );

        verify(usuarioRepository, never()).save(any());
    }

    @Test
    void resetContrasena_respuestaIncorrecta_lanzaExcepcion() {
        Usuario usuario = crearUsuario();

        when(usuarioRepository.buscarPorIdentificador("ana@correo.cl"))
                .thenReturn(Optional.of(usuario));

        assertThrows(
                CredencialesInvalidasException.class,
                () -> service.resetContrasena("ana@correo.cl", "incorrecta", "Nueva123!")
        );

        verify(usuarioRepository, never()).save(any());
    }

    @Test
    void resetContrasena_nuevaContrasenaInvalida_lanzaExcepcion() {
        Usuario usuario = crearUsuario();

        when(usuarioRepository.buscarPorIdentificador("ana@correo.cl"))
                .thenReturn(Optional.of(usuario));
        when(passwordHasher.validar("123")).thenReturn(List.of("Contraseña inválida"));

        assertThrows(
                IllegalArgumentException.class,
                () -> service.resetContrasena("ana@correo.cl", "firulais", "123")
        );

        verify(usuarioRepository, never()).save(any());
    }

    @Test
    void resetContrasena_exitoso_actualizaCredenciales() {
        Usuario usuario = crearUsuario();

        when(usuarioRepository.buscarPorIdentificador("ana@correo.cl"))
                .thenReturn(Optional.of(usuario));
        when(passwordHasher.validar("Nueva123!")).thenReturn(List.of());
        when(passwordHasher.generarSalt()).thenReturn("resetSalt");
        when(passwordHasher.hash("Nueva123!", "resetSalt")).thenReturn("resetHash");
        when(usuarioRepository.save(any(Usuario.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        service.resetContrasena("ana@correo.cl", "FIRULAIS", "Nueva123!");

        ArgumentCaptor<Usuario> captor = ArgumentCaptor.forClass(Usuario.class);
        verify(usuarioRepository).save(captor.capture());

        assertEquals("resetSalt", captor.getValue().getSalt());
        assertEquals("resetHash", captor.getValue().getPasswordHash());
    }
}
