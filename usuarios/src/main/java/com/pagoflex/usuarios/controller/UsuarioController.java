package com.pagoflex.usuarios.controller;

import com.pagoflex.usuarios.dto.request.UsuarioActivoRequest;
import com.pagoflex.usuarios.dto.request.UsuarioCambioContrasenaRequest;
import com.pagoflex.usuarios.dto.request.UsuarioLoginRequest;
import com.pagoflex.usuarios.dto.request.UsuarioResetContrasenaRequest;
import com.pagoflex.usuarios.dto.request.UsuarioPerfilRequest;
import com.pagoflex.usuarios.dto.request.UsuarioRegistroRequest;
import com.pagoflex.usuarios.dto.request.UsuarioRolRequest;
import com.pagoflex.usuarios.dto.response.UsuarioResponse;
import com.pagoflex.usuarios.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.pagoflex.usuarios.dto.response.UsuarioPreguntaResponse;
import org.springframework.web.bind.annotation.RequestParam;
import com.pagoflex.usuarios.dto.request.UsuarioVerificarRespuestaRequest;
import com.pagoflex.usuarios.service.FotoPerfilService;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/usuarios")
@CrossOrigin(origins = "*")
public class UsuarioController {

        private final UsuarioService usuarioService;
    private final FotoPerfilService fotoPerfilService;

    public UsuarioController(UsuarioService usuarioService, FotoPerfilService fotoPerfilService) {
        this.usuarioService = usuarioService;
        this.fotoPerfilService = fotoPerfilService;
    }

    @PostMapping
    public ResponseEntity<UsuarioResponse> registrar(@Valid @RequestBody UsuarioRegistroRequest request) {
        UsuarioResponse response = usuarioService.registrar(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/login")
    public UsuarioResponse login(@Valid @RequestBody UsuarioLoginRequest request) {
        return usuarioService.login(request);
    }

     @PostMapping("/verificar-respuesta")
    public UsuarioResponse verificarRespuesta(@Valid @RequestBody UsuarioVerificarRespuestaRequest request) {
        return usuarioService.verificarRespuestaSeguridad(request.getEmail(), request.getRespuestaSeguridad());
    }

    @GetMapping
    public List<UsuarioResponse> listarTodos() {
        return usuarioService.listarTodos();
    }

    @GetMapping("/{id}")
    public UsuarioResponse obtenerPorId(@PathVariable Long id) {
        return usuarioService.obtenerPorId(id);
    }

    @GetMapping("/correo/{email}")
    public UsuarioResponse obtenerPorCorreo(@PathVariable String email) {
        return usuarioService.obtenerPorCorreo(email);
    }

    @PutMapping("/{id}/perfil")
    public UsuarioResponse actualizarPerfil(@PathVariable Long id,
                                            @Valid @RequestBody UsuarioPerfilRequest request) {
        return usuarioService.actualizarPerfil(id, request);
    }

    @PutMapping("/{id}/rol")
    public UsuarioResponse cambiarRol(@PathVariable Long id,
                                      @Valid @RequestBody UsuarioRolRequest request) {
        return usuarioService.cambiarRol(id, request);
    }

    @PatchMapping("/{id}/activo")
    public UsuarioResponse cambiarActivo(@PathVariable Long id,
                                         @Valid @RequestBody UsuarioActivoRequest request) {
        return usuarioService.cambiarActivo(id, request.getActivo());
    }

    @PutMapping("/{id}/contrasena")
    public ResponseEntity<Void> cambiarContrasena(@PathVariable Long id,
                                                  @Valid @RequestBody UsuarioCambioContrasenaRequest request) {
        usuarioService.cambiarContrasena(id, request.getActual(), request.getNueva());
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/pregunta")
    public UsuarioPreguntaResponse obtenerPregunta(@RequestParam String email) {
        return usuarioService.obtenerPreguntaSeguridad(email);
    }

    @PutMapping("/reset-contrasena")
    public ResponseEntity<Void> resetContrasena(@Valid @RequestBody UsuarioResetContrasenaRequest request) {
        usuarioService.resetContrasena(
                request.getEmail(),
                request.getRespuestaSeguridad(),
                request.getNuevaPassword());
        return ResponseEntity.noContent().build();
    }
        @PutMapping(value = "/{id}/foto", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public UsuarioResponse subirFoto(@PathVariable Long id,
                                     @RequestParam(value = "archivo", required = false) MultipartFile archivo) {
        return fotoPerfilService.guardar(id, archivo);
    }

    @GetMapping("/{id}/foto")
    public ResponseEntity<byte[]> obtenerFoto(@PathVariable Long id) {
        byte[] foto = fotoPerfilService.obtener(id);
        if (foto == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok()
                .contentType(MediaType.IMAGE_JPEG)
                .cacheControl(CacheControl.noCache())
                .body(foto);
    }

    @DeleteMapping("/{id}/foto")
    public ResponseEntity<Void> eliminarFoto(@PathVariable Long id) {
        fotoPerfilService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
