package com.pagoflex.usuarios.dto.response;

/**
 * Respuesta de GET /api/usuarios/pregunta. Expone solo la pregunta de
 * seguridad, nunca la respuesta.
 */
public class UsuarioPreguntaResponse {

    private String pregunta;

    public UsuarioPreguntaResponse() {
    }

    public UsuarioPreguntaResponse(String pregunta) {
        this.pregunta = pregunta;
    }

    public String getPregunta() {
        return pregunta;
    }

    public void setPregunta(String pregunta) {
        this.pregunta = pregunta;
    }
}