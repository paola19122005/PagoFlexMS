
package com.pagoflex.pagos.service;

import com.pagoflex.pagos.dto.response.UsuarioRemotoResponse;
import com.pagoflex.pagos.exception.ComunicacionServicioException;
import com.pagoflex.pagos.exception.UsuarioNoEncontradoException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class UsuarioIntegrationServiceTest {

    private RestTemplate restTemplate;
    private UsuarioIntegrationService service;

    @BeforeEach
    void setUp() {
        restTemplate = mock(RestTemplate.class);
        service = new UsuarioIntegrationService(
                restTemplate,
                "http://usuarios"
        );
    }

    @Test
    void obtenerUsuarioOk() {
        UsuarioRemotoResponse usuario = mock(UsuarioRemotoResponse.class);

        when(restTemplate.getForObject(
                "http://usuarios/api/usuarios/{id}",
                UsuarioRemotoResponse.class,
                10L
        )).thenReturn(usuario);

        UsuarioRemotoResponse resultado = service.obtenerUsuario(10L);

        assertSame(usuario, resultado);
        verify(restTemplate).getForObject(
                "http://usuarios/api/usuarios/{id}",
                UsuarioRemotoResponse.class,
                10L
        );
    }

    @Test
    void obtenerUsuarioNullLanzaUsuarioNoEncontradoException() {
        when(restTemplate.getForObject(
                anyString(),
                eq(UsuarioRemotoResponse.class),
                eq(10L)
        )).thenReturn(null);

        assertThrows(
                UsuarioNoEncontradoException.class,
                () -> service.obtenerUsuario(10L)
        );
    }

    @Test
    void obtenerUsuario404LanzaUsuarioNoEncontradoException() {
        when(restTemplate.getForObject(
                anyString(),
                eq(UsuarioRemotoResponse.class),
                eq(10L)
        )).thenThrow(
                new HttpClientErrorException(HttpStatus.NOT_FOUND)
        );

        assertThrows(
                UsuarioNoEncontradoException.class,
                () -> service.obtenerUsuario(10L)
        );
    }

    @Test
    void obtenerUsuario500LanzaComunicacionServicioException() {
        when(restTemplate.getForObject(
                anyString(),
                eq(UsuarioRemotoResponse.class),
                eq(10L)
        )).thenThrow(
                new HttpServerErrorException(HttpStatus.INTERNAL_SERVER_ERROR)
        );

        assertThrows(
                ComunicacionServicioException.class,
                () -> service.obtenerUsuario(10L)
        );
    }

    @Test
    void obtenerUsuarioRestClientErrorLanzaComunicacionServicioException() {
        when(restTemplate.getForObject(
                anyString(),
                eq(UsuarioRemotoResponse.class),
                eq(10L)
        )).thenThrow(
                new ResourceAccessException("Error de conexión")
        );

        assertThrows(
                ComunicacionServicioException.class,
                () -> service.obtenerUsuario(10L)
        );
    }

    @Test
    void normalizaBaseUrlConBarraFinal() {
        UsuarioIntegrationService serviceConBarra =
                new UsuarioIntegrationService(
                        restTemplate,
                        "http://usuarios/"
                );

        UsuarioRemotoResponse usuario = mock(UsuarioRemotoResponse.class);

        when(restTemplate.getForObject(
                "http://usuarios/api/usuarios/{id}",
                UsuarioRemotoResponse.class,
                5L
        )).thenReturn(usuario);

        UsuarioRemotoResponse resultado =
                serviceConBarra.obtenerUsuario(5L);

        assertSame(usuario, resultado);
    }
}
