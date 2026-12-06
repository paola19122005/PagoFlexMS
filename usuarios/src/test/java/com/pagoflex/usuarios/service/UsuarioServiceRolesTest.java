
package com.pagoflex.usuarios.service;

import com.pagoflex.usuarios.dto.request.UsuarioRolRequest;
import com.pagoflex.usuarios.entity.Usuario;
import com.pagoflex.usuarios.exception.RolInvalidoException;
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
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceRolesTest {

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
        return usuario;
    }

    private UsuarioRolRequest request(String rol) {
        UsuarioRolRequest request = new UsuarioRolRequest();
        request.setRol(rol);
        return request;
    }

    private void prepararGuardado(Usuario usuario) {
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));
        lenient().when(usuarioRepository.save(any(Usuario.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
    }

    @Test
    void cambiarRol_usuarioInexistente_lanzaExcepcion() {
        when(usuarioRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(
                UsuarioNoEncontradoException.class,
                () -> service.cambiarRol(99L, request("AGENTE"))
        );

        verify(usuarioRepository, never()).save(any());
    }

    @Test
    void cambiarRol_rolNulo_lanzaExcepcion() {
        prepararGuardado(crearUsuario());

        assertThrows(
                RolInvalidoException.class,
                () -> service.cambiarRol(1L, request(null))
        );

        verify(usuarioRepository, never()).save(any());
    }

    @Test
    void cambiarRol_rolInvalido_lanzaExcepcion() {
        prepararGuardado(crearUsuario());

        assertThrows(
                RolInvalidoException.class,
                () -> service.cambiarRol(1L, request("ADMIN"))
        );

        verify(usuarioRepository, never()).save(any());
    }

    @Test
    void cambiarRol_ejecutivoSinEmpresaId_lanzaExcepcion() {
        prepararGuardado(crearUsuario());

        UsuarioRolRequest request = request("EJECUTIVO");

        assertThrows(
                IllegalArgumentException.class,
                () -> service.cambiarRol(1L, request)
        );

        verify(usuarioRepository, never()).save(any());
    }

    @Test
    void cambiarRol_ejecutivoConEmpresa_guardaDatos() {
        Usuario usuario = crearUsuario();
        prepararGuardado(usuario);

        UsuarioRolRequest request = request(" ejecutivo ");
        request.setEmpresaId(1001L);
        request.setEmpresa(" Altos del Maipo ");

        service.cambiarRol(1L, request);

        ArgumentCaptor<Usuario> captor = ArgumentCaptor.forClass(Usuario.class);
        verify(usuarioRepository).save(captor.capture());

        Usuario guardado = captor.getValue();

        assertEquals("EJECUTIVO", guardado.getRol());
        assertEquals(1001L, guardado.getEmpresaId());
        assertEquals("Altos del Maipo", guardado.getEmpresa());
        assertEquals("Cobranza", guardado.getArea());
        assertEquals("Ejecutivo", guardado.getCargo());
    }

    @Test
    void cambiarRol_ejecutivoConDatosVacios_aplicaValoresPorDefecto() {
        Usuario usuario = crearUsuario();
        prepararGuardado(usuario);

        UsuarioRolRequest request = request("EJECUTIVO");
        request.setEmpresaId(1001L);
        request.setEmpresa("Altos del Maipo");

        service.cambiarRol(1L, request);

        assertEquals("Cobranza", usuario.getArea());
        assertEquals("Ejecutivo", usuario.getCargo());
    }

    @Test
    void cambiarRol_agente_limpiaDatosDeEmpresa() {
        Usuario usuario = crearUsuario();
        usuario.setEmpresaId(1001L);
        usuario.setEmpresa("Altos del Maipo");
        usuario.setAgenteAsignadoId(55L);
        prepararGuardado(usuario);

        service.cambiarRol(1L, request("AGENTE"));

        assertEquals("AGENTE", usuario.getRol());
        assertNull(usuario.getEmpresaId());
        assertNull(usuario.getEmpresa());
        assertNull(usuario.getAgenteAsignadoId());
        assertEquals("Soporte", usuario.getArea());
        assertEquals("Agente de soporte", usuario.getCargo());
    }

    @Test
    void cambiarRol_usuarioSinAgenteAsignado_buscaAgenteActivo() {
        Usuario usuario = crearUsuario();
        prepararGuardado(usuario);

        Usuario agente = new Usuario();
        agente.setId(101L);

        when(usuarioRepository.findFirstByRolAndActivoTrueOrderByIdDesc("AGENTE"))
                .thenReturn(Optional.of(agente));

        service.cambiarRol(1L, request("USUARIO"));

        assertEquals("USUARIO", usuario.getRol());
        assertEquals(101L, usuario.getAgenteAsignadoId());
        verify(usuarioRepository).findFirstByRolAndActivoTrueOrderByIdDesc("AGENTE");
    }

    @Test
    void cambiarRol_usuarioSinAgenteDisponible_dejaAsignacionNula() {
        Usuario usuario = crearUsuario();
        prepararGuardado(usuario);

        when(usuarioRepository.findFirstByRolAndActivoTrueOrderByIdDesc("AGENTE"))
                .thenReturn(Optional.empty());

        service.cambiarRol(1L, request("USUARIO"));

        assertNull(usuario.getAgenteAsignadoId());
    }

    @Test
    void cambiarRol_usuarioConAgenteAsignado_conservaAsignacion() {
        Usuario usuario = crearUsuario();
        usuario.setAgenteAsignadoId(77L);
        prepararGuardado(usuario);

        service.cambiarRol(1L, request("USUARIO"));

        assertEquals(77L, usuario.getAgenteAsignadoId());
        verify(usuarioRepository, never())
                .findFirstByRolAndActivoTrueOrderByIdDesc("AGENTE");
    }
}
