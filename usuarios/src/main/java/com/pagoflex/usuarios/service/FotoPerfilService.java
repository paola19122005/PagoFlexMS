package com.pagoflex.usuarios.service;

import com.pagoflex.usuarios.dto.response.UsuarioResponse;
import com.pagoflex.usuarios.entity.Usuario;
import com.pagoflex.usuarios.exception.UsuarioNoEncontradoException;
import com.pagoflex.usuarios.mapper.UsuarioMapper;
import com.pagoflex.usuarios.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Guarda la foto de perfil de cada usuario como {id}.jpg y deja en
 * Usuario.fotoUri una ruta relativa con version (api/usuarios/{id}/foto?v=...),
 * que sirve para saber que hay foto y para renovar la cache de los clientes.
 */
@Service
public class FotoPerfilService {

    private static final long TAMANO_MAXIMO = 5L * 1024 * 1024;

    private final UsuarioRepository usuarioRepository;
    private final UsuarioMapper usuarioMapper;
    private final Path directorio;

    public FotoPerfilService(UsuarioRepository usuarioRepository,
                             UsuarioMapper usuarioMapper,
                             @Value("${pagoflex.fotos.directorio:uploads/fotos}") String directorio) {
        this.usuarioRepository = usuarioRepository;
        this.usuarioMapper = usuarioMapper;
        this.directorio = Paths.get(directorio).toAbsolutePath().normalize();
    }

    @Transactional
    public UsuarioResponse guardar(Long id, MultipartFile archivo) {
        Usuario usuario = buscar(id);

        if (archivo == null || archivo.isEmpty()) {
            throw new IllegalArgumentException("Debes enviar una imagen");
        }
        if (archivo.getSize() > TAMANO_MAXIMO) {
            throw new IllegalArgumentException("La imagen no puede superar 5 MB");
        }

        try {
            byte[] bytes = archivo.getBytes();
            if (!esJpeg(bytes)) {
                throw new IllegalArgumentException("La imagen debe estar en formato JPEG");
            }
            Files.createDirectories(directorio);
            Files.write(archivoDe(id), bytes);
        } catch (IOException ex) {
            throw new UncheckedIOException("No se pudo guardar la imagen", ex);
        }

        usuario.setFotoUri("api/usuarios/" + id + "/foto?v=" + System.currentTimeMillis());
        return usuarioMapper.toResponse(usuarioRepository.save(usuario));
    }

    /** Devuelve los bytes de la foto, o null si el usuario no tiene. */
    @Transactional(readOnly = true)
    public byte[] obtener(Long id) {
        buscar(id);
        Path ruta = archivoDe(id);
        if (!Files.exists(ruta)) {
            return null;
        }
        try {
            return Files.readAllBytes(ruta);
        } catch (IOException ex) {
            throw new UncheckedIOException("No se pudo leer la imagen", ex);
        }
    }

    @Transactional
    public void eliminar(Long id) {
        Usuario usuario = buscar(id);
        try {
            Files.deleteIfExists(archivoDe(id));
        } catch (IOException ex) {
            throw new UncheckedIOException("No se pudo eliminar la imagen", ex);
        }
        usuario.setFotoUri(null);
        usuarioRepository.save(usuario);
    }

    private Usuario buscar(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new UsuarioNoEncontradoException("Usuario no encontrado: " + id));
    }

    /** El nombre depende solo del id numerico: no hay forma de salirse de la carpeta. */
    private Path archivoDe(Long id) {
        return directorio.resolve(id + ".jpg");
    }

    /** Un JPEG siempre empieza con los bytes FF D8 FF. */
    private boolean esJpeg(byte[] bytes) {
        return bytes.length > 3
                && (bytes[0] & 0xFF) == 0xFF
                && (bytes[1] & 0xFF) == 0xD8
                && (bytes[2] & 0xFF) == 0xFF;
    }
}