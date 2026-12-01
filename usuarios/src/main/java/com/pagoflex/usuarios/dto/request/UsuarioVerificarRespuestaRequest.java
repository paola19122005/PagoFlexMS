package com.pagoflex.usuarios.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Verifica la respuesta de seguridad (POST /api/usuarios/verificar-respuesta).
 * El campo email acepta correo o codigo de usuario.
 */
public class UsuarioVerificarRespuestaRequest {

    @NotBlank
    @Size(max = 150)
    private String email;

    @NotBlank
    @Size(max = 120)
    private String respuestaSeguridad;

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getRespuestaSeguridad() { return respuestaSeguridad; }
    public void setRespuestaSeguridad(String respuestaSeguridad) { this.respuestaSeguridad = respuestaSeguridad; }
}