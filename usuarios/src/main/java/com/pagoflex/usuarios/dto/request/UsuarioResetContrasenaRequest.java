package com.pagoflex.usuarios.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Restablece la contraseña (PUT /api/usuarios/reset-contrasena).
 * Exige la respuesta a la pregunta de seguridad del usuario.
 */
public class UsuarioResetContrasenaRequest {

    @NotBlank
    @Size(max = 150)
    private String email;

    @NotBlank
    @Size(max = 120)
    private String respuestaSeguridad;

    @NotBlank
    @Size(min = 8, max = 100)
    private String nuevaPassword;

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getRespuestaSeguridad() { return respuestaSeguridad; }
    public void setRespuestaSeguridad(String respuestaSeguridad) { this.respuestaSeguridad = respuestaSeguridad; }

    public String getNuevaPassword() { return nuevaPassword; }
    public void setNuevaPassword(String nuevaPassword) { this.nuevaPassword = nuevaPassword; }
}