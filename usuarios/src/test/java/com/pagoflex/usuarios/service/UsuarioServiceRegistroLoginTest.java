package com.pagoflex.usuarios.service;

import com.pagoflex.usuarios.dto.request.UsuarioLoginRequest;
import com.pagoflex.usuarios.dto.request.UsuarioRegistroRequest;
import com.pagoflex.usuarios.entity.Usuario;
import com.pagoflex.usuarios.exception.CuentaDeshabilitadaException;
import com.pagoflex.usuarios.exception.CredencialesInvalidasException;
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

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceRegistroLoginTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private PasswordHasher passwordHasher;

    private UsuarioService service;

    @BeforeEach
    void setUp() {
        service = new UsuarioService(usuarioRepository, new UsuarioMapper(), passwordHasher);
    }

    private UsuarioRegistroRequest registroValido() {
        UsuarioRegistroRequest request = new UsuarioRegistroRequest();
        request.setNombre(" Ana Perez ");
        request.setEmail(" ANA@CORREO.CL ");
        request.setPassword("Abcdef1!");
        return request;
    }

    private void prepararRegistro() {
        when(passwordHasher.validar("Abcdef1!")).thenReturn(List.of());
        when(usuarioRepository.existsByEmailIgnoreCase("ana@correo.cl")).thenReturn(false);
        when(passwordHasher.generarSalt()).thenReturn("salt123");
        when(passwordHasher.hash("Abcdef1!", "salt123")).thenReturn("hash123");
        when(usuarioRepository.findFirstByRolAndActivoTrueOrderByIdDesc("AGENTE"))
                .thenReturn(Optional.empty());
        when(usuarioRepository.save(any(Usuario.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
    }

    private UsuarioLoginRequest loginValido() {
        UsuarioLoginRequest request = new UsuarioLoginRequest();
        request.setEmail("ana@correo.cl");
        request.setPassword("Abcdef1!");
        return request;
    }

    private Usuario usuarioActivo() {
        Usuario usuario = new Usuario();
        usuario.setId(1L);
        usuario.setNombre("Ana Perez");
        usuario.setEmail("ana@correo.cl");
        usuario.setRol("USUARIO");
        usuario.setActivo(true);
        usuario.setSalt("salt123");
        usuario.setPasswordHash("hash123");
        return usuario;
    }

    @Test
    void registrar_exitoso_sinAgenteAsignado() {
        prepararRegistro();

        var response = service.registrar(registroValido());

        assertNotNull(response);

        ArgumentCaptor<Usuario> captor = ArgumentCaptor.forClass(Usuario.class);
        verify(usuarioRepository).save(captor.capture());

        Usuario guardado = captor.getValue();
        assertEquals("Ana Perez", guardado.getNombre());
        assertEquals("ana@correo.cl", guardado.getEmail());
        assertEquals("USUARIO", guardado.getRol());
        assertTrue(guardado.isActivo());
        assertEquals("salt123", guardado.getSalt());
        assertEquals("hash123", guardado.getPasswordHash());
        assertNull(guardado.getAgenteAsignadoId());
    }

    @Test
    void registrar_exitoso_conAgenteAsignado() {
        prepararRegistro();

        Usuario agente = new Usuario();
        agente.setId(101L);

        when(usuarioRepository.findFirstByRolAndActivoTrueOrderByIdDesc("AGENTE"))
                .thenReturn(Optional.of(agente));

        service.registrar(registroValido());

        ArgumentCaptor<Usuario> captor = ArgumentCaptor.forClass(Usuario.class);
        verify(usuarioRepository).save(captor.capture());

        assertEquals(101L, captor.getValue().getAgenteAsignadoId());
    }

    @Test
    void registrar_nombreNulo_lanzaExcepcion() {
        UsuarioRegistroRequest request = registroValido();
        request.setNombre(null);

        assertThrows(IllegalArgumentException.class, () -> service.registrar(request));

        verify(usuarioRepository, never()).save(any());
    }

    @Test
    void registrar_nombreCorto_lanzaExcepcion() {
        UsuarioRegistroRequest request = registroValido();
        request.setNombre("AB");

        assertThrows(IllegalArgumentException.class, () -> service.registrar(request));

        verify(usuarioRepository, never()).save(any());
    }

    @Test
    void registrar_emailNulo_lanzaExcepcion() {
        UsuarioRegistroRequest request = registroValido();
        request.setEmail(null);

        assertThrows(IllegalArgumentException.class, () -> service.registrar(request));

        verify(usuarioRepository, never()).save(any());
    }

    @Test
    void registrar_emailInvalido_lanzaExcepcion() {
        UsuarioRegistroRequest request = registroValido();
        request.setEmail("correo-invalido");

        assertThrows(IllegalArgumentException.class, () -> service.registrar(request));

        verify(usuarioRepository, never()).save(any());
    }

    @Test
    void registrar_passwordInvalida_lanzaExcepcion() {
        UsuarioRegistroRequest request = registroValido();
        when(passwordHasher.validar("Abcdef1!")).thenReturn(List.of("Contraseña inválida"));

        assertThrows(IllegalArgumentException.class, () -> service.registrar(request));

        verify(usuarioRepository, never()).save(any());
    }

    @Test
    void registrar_rutInvalido_lanzaExcepcion() {
        UsuarioRegistroRequest request = registroValido();
        request.setRut("123");

        when(passwordHasher.validar("Abcdef1!")).thenReturn(List.of());

        assertThrows(IllegalArgumentException.class, () -> service.registrar(request));

        verify(usuarioRepository, never()).save(any());
    }

    @Test
    void registrar_telefonoConCaracteresInvalidos_lanzaExcepcion() {
        UsuarioRegistroRequest request = registroValido();
        request.setTelefono("+56 9 ABC");

        when(passwordHasher.validar("Abcdef1!")).thenReturn(List.of());

        assertThrows(IllegalArgumentException.class, () -> service.registrar(request));

        verify(usuarioRepository, never()).save(any());
    }

    @Test
    void registrar_telefonoNoChileno_lanzaExcepcion() {
        UsuarioRegistroRequest request = registroValido();
        request.setTelefono("+56 8 1234 5678");

        when(passwordHasher.validar("Abcdef1!")).thenReturn(List.of());

        assertThrows(IllegalArgumentException.class, () -> service.registrar(request));

        verify(usuarioRepository, never()).save(any());
    }

    @Test
    void registrar_telefonoMovilValido_guardaUsuario() {
        UsuarioRegistroRequest request = registroValido();
        request.setTelefono("+56 9 1234 5678");
        prepararRegistro();

        assertNotNull(service.registrar(request));

        ArgumentCaptor<Usuario> captor = ArgumentCaptor.forClass(Usuario.class);
        verify(usuarioRepository).save(captor.capture());
        assertEquals("+56 9 1234 5678", captor.getValue().getTelefono());
    }

    @Test
    void registrar_telefonoFijoValido_guardaUsuario() {
        UsuarioRegistroRequest request = registroValido();
        request.setTelefono("2 2345 6789");
        prepararRegistro();

        assertNotNull(service.registrar(request));

        verify(usuarioRepository).save(any(Usuario.class));
    }

    @Test
    void registrar_emailDuplicado_lanzaExcepcion() {
        when(passwordHasher.validar("Abcdef1!")).thenReturn(List.of());
        when(usuarioRepository.existsByEmailIgnoreCase("ana@correo.cl")).thenReturn(true);

        assertThrows(EmailDuplicadoException.class,
                () -> service.registrar(registroValido()));

        verify(usuarioRepository, never()).save(any());
    }

    @Test
    void login_emailNulo_lanzaExcepcion() {
        UsuarioLoginRequest request = loginValido();
        request.setEmail(null);

        assertThrows(IllegalArgumentException.class, () -> service.login(request));
    }

    @Test
    void login_emailBlanco_lanzaExcepcion() {
        UsuarioLoginRequest request = loginValido();
        request.setEmail("   ");

        assertThrows(IllegalArgumentException.class, () -> service.login(request));
    }

    @Test
    void login_passwordNula_lanzaExcepcion() {
        UsuarioLoginRequest request = loginValido();
        request.setPassword(null);

        assertThrows(IllegalArgumentException.class, () -> service.login(request));
    }

    @Test
    void login_passwordVacia_lanzaExcepcion() {
        UsuarioLoginRequest request = loginValido();
        request.setPassword("");

        assertThrows(IllegalArgumentException.class, () -> service.login(request));
    }

    @Test
    void login_usuarioNoEncontrado_lanzaExcepcion() {
        when(usuarioRepository.buscarPorIdentificador("ana@correo.cl"))
                .thenReturn(Optional.empty());

        assertThrows(UsuarioNoEncontradoException.class,
                () -> service.login(loginValido()));
    }

    @Test
    void login_cuentaDeshabilitada_lanzaExcepcion() {
        Usuario usuario = usuarioActivo();
        usuario.setActivo(false);

        when(usuarioRepository.buscarPorIdentificador("ana@correo.cl"))
                .thenReturn(Optional.of(usuario));

        assertThrows(CuentaDeshabilitadaException.class,
                () -> service.login(loginValido()));

        verify(passwordHasher, never()).verificar(any(), any(), any());
    }

    @Test
    void login_passwordIncorrecta_lanzaExcepcion() {
        when(usuarioRepository.buscarPorIdentificador("ana@correo.cl"))
                .thenReturn(Optional.of(usuarioActivo()));
        when(passwordHasher.verificar("Abcdef1!", "salt123", "hash123"))
                .thenReturn(false);

        assertThrows(CredencialesInvalidasException.class,
                () -> service.login(loginValido()));
    }

    @Test
    void login_exitoso_devuelveUsuario() {
        when(usuarioRepository.buscarPorIdentificador("ana@correo.cl"))
                .thenReturn(Optional.of(usuarioActivo()));
        when(passwordHasher.verificar("Abcdef1!", "salt123", "hash123"))
                .thenReturn(true);

        var response = service.login(loginValido());

        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals("ana@correo.cl", response.getEmail());
    }
}