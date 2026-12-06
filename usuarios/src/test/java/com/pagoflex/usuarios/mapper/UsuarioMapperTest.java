package com.pagoflex.usuarios.mapper;

import com.pagoflex.usuarios.dto.request.UsuarioPerfilRequest;
import com.pagoflex.usuarios.dto.request.UsuarioRegistroRequest;
import com.pagoflex.usuarios.dto.response.UsuarioResponse;
import com.pagoflex.usuarios.entity.PreguntasSeguridad;
import com.pagoflex.usuarios.entity.Usuario;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class UsuarioMapperTest {

    private UsuarioMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = new UsuarioMapper();
    }

    @Test
    void toEntity_copiaDatosYNormalizaCampos() {
        UsuarioRegistroRequest request = new UsuarioRegistroRequest();
        request.setNombre("  Ana Pérez  ");
        request.setRut(" 12.345.678-9 ");
        request.setEmail(" ANA@CORREO.CL ");
        request.setTelefono(" 123456789 ");
        request.setComuna(" Santiago ");
        request.setEmpresa(" Empresa A ");
        request.setPreguntaSeguridad(" ¿Ciudad de nacimiento? ");
        request.setRespuestaSeguridad("  MI   CIUDAD ");

        Usuario usuario = mapper.toEntity(request);

        assertEquals("Ana Pérez", usuario.getNombre());
        assertEquals("12.345.678-9", usuario.getRut());
        assertEquals("ana@correo.cl", usuario.getEmail());
        assertEquals("123456789", usuario.getTelefono());
        assertEquals("Santiago", usuario.getComuna());
        assertEquals("Empresa A", usuario.getEmpresa());
        assertEquals("¿Ciudad de nacimiento?", usuario.getPreguntaSeguridad());
        assertEquals("mi ciudad", usuario.getRespuestaSeguridad());
    }

    @Test
    void toEntity_camposOpcionalesNulos() {
        UsuarioRegistroRequest request = new UsuarioRegistroRequest();
        request.setNombre("Usuario");
        request.setEmail("usuario@correo.cl");

        Usuario usuario = mapper.toEntity(request);

        assertNull(usuario.getRut());
        assertNull(usuario.getTelefono());
        assertNull(usuario.getComuna());
        assertNull(usuario.getEmpresa());
        assertEquals(PreguntasSeguridad.PREGUNTA_DEFAULT, usuario.getPreguntaSeguridad());
        assertEquals(PreguntasSeguridad.RESPUESTA_DEFAULT, usuario.getRespuestaSeguridad());
    }

    @Test
    void toEntity_camposOpcionalesVacios() {
        UsuarioRegistroRequest request = new UsuarioRegistroRequest();
        request.setNombre("Usuario");
        request.setEmail("usuario@correo.cl");
        request.setRut(" ");
        request.setTelefono(" ");
        request.setComuna(" ");
        request.setEmpresa(" ");
        request.setPreguntaSeguridad(" ");

        Usuario usuario = mapper.toEntity(request);

        assertNull(usuario.getRut());
        assertNull(usuario.getTelefono());
        assertNull(usuario.getComuna());
        assertNull(usuario.getEmpresa());
        assertEquals(PreguntasSeguridad.PREGUNTA_DEFAULT, usuario.getPreguntaSeguridad());
    }

    @Test
    void aplicarPerfil_actualizaTodosLosCampos() {
        Usuario usuario = new Usuario();
        usuario.setNombre("Nombre anterior");
        usuario.setEmail("anterior@correo.cl");

        UsuarioPerfilRequest request = new UsuarioPerfilRequest();
        request.setNombre("  Nuevo nombre  ");
        request.setEmail(" NUEVO@CORREO.CL ");
        request.setTelefono(" 987654321 ");
        request.setPreguntaSeguridad(" Nueva pregunta ");
        request.setRespuestaSeguridad("  MI   RESPUESTA ");
        request.setComuna(" Santiago ");
        request.setAvisosDias(7);
        request.setAvisosActivos(false);
        request.setFotoUri("foto.png");

        mapper.aplicarPerfil(usuario, request);

        assertEquals("Nuevo nombre", usuario.getNombre());
        assertEquals("nuevo@correo.cl", usuario.getEmail());
        assertEquals("987654321", usuario.getTelefono());
        assertEquals("Nueva pregunta", usuario.getPreguntaSeguridad());
        assertEquals("mi respuesta", usuario.getRespuestaSeguridad());
        assertEquals("Santiago", usuario.getComuna());
        assertEquals(7, usuario.getAvisosDias());
        assertFalse(usuario.isAvisosActivos());
        assertEquals("foto.png", usuario.getFotoUri());
    }

    @Test
    void aplicarPerfil_conCamposNulos_conservaValoresAnteriores() {
        Usuario usuario = new Usuario();
        usuario.setNombre("Nombre");
        usuario.setEmail("correo@correo.cl");
        usuario.setTelefono("123");
        usuario.setComuna("Maipú");
        usuario.setFotoUri("anterior.png");
        usuario.setAvisosDias(5);
        usuario.setAvisosActivos(true);

        mapper.aplicarPerfil(usuario, new UsuarioPerfilRequest());

        assertEquals("Nombre", usuario.getNombre());
        assertEquals("correo@correo.cl", usuario.getEmail());
        assertEquals("123", usuario.getTelefono());
        assertEquals("Maipú", usuario.getComuna());
        assertEquals("anterior.png", usuario.getFotoUri());
        assertEquals(5, usuario.getAvisosDias());
        assertTrue(usuario.isAvisosActivos());
    }

    @Test
    void aplicarPerfil_conTelefonoYComunaVacios_losConvierteANull() {
        Usuario usuario = new Usuario();
        usuario.setTelefono("123");
        usuario.setComuna("Santiago");

        UsuarioPerfilRequest request = new UsuarioPerfilRequest();
        request.setTelefono(" ");
        request.setComuna(" ");

        mapper.aplicarPerfil(usuario, request);

        assertNull(usuario.getTelefono());
        assertNull(usuario.getComuna());
    }

    @Test
    void toResponse_copiaTodosLosCampos() {
        Usuario usuario = new Usuario();
        usuario.setId(10L);
        usuario.setCodigo("US-10");
        usuario.setNombre("Ana");
        usuario.setRut("12.345.678-9");
        usuario.setEmail("ana@correo.cl");
        usuario.setRol("USUARIO");
        usuario.setTelefono("123456789");
        usuario.setComuna("Santiago");
        usuario.setEmpresaId(1001L);
        usuario.setArea("Cobranza");
        usuario.setCargo("Ejecutiva");
        usuario.setActivo(true);
        usuario.setFechaIncorporacion("01-01-2026");
        usuario.setAvisosDias(3);
        usuario.setAvisosActivos(true);
        usuario.setEmpresa("Empresa A");
        usuario.setAgenteAsignadoId(101L);
        usuario.setFotoUri("foto.png");
        usuario.setPreguntaSeguridad("Pregunta");

        UsuarioResponse response = mapper.toResponse(usuario);

        assertEquals(10L, response.getId());
        assertEquals("US-10", response.getCodigo());
        assertEquals("Ana", response.getNombre());
        assertEquals("12.345.678-9", response.getRut());
        assertEquals("ana@correo.cl", response.getEmail());
        assertEquals("USUARIO", response.getRol());
        assertEquals("123456789", response.getTelefono());
        assertEquals("Santiago", response.getComuna());
        assertEquals(1001L, response.getEmpresaId());
        assertEquals("Cobranza", response.getArea());
        assertEquals("Ejecutiva", response.getCargo());
        assertTrue(response.isActivo());
        assertEquals("01-01-2026", response.getFechaIncorporacion());
        assertEquals(3, response.getAvisosDias());
        assertTrue(response.isAvisosActivos());
        assertEquals("Empresa A", response.getEmpresa());
        assertEquals(101L, response.getAgenteAsignadoId());
        assertEquals("foto.png", response.getFotoUri());
        assertEquals("Pregunta", response.getPreguntaSeguridad());
    }
}
