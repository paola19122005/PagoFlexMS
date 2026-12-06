
package com.pagoflex.agente.config;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.List;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ConversacionSeederTest {

    @Mock
    private JdbcTemplate jdbc;

    private ConversacionSeeder seeder;

    private static final String SQL_CONVERSACIONES =
            "INSERT INTO conversaciones (id, id_usuario, fecha_creacion, estado) VALUES (?,?,?,?)";

    private static final String SQL_MENSAJES =
            "INSERT INTO mensajes (id_conversacion, id_remitente, rol_remitente, contenido, fecha_hora) "
                    + "VALUES (?,?,?,?,?)";

    @BeforeEach
    void setUp() {
        seeder = new ConversacionSeeder(jdbc);
    }

    @Test
    void runCuandoTablaVaciaInsertaDiezConversacionesYDiezMensajes() {
        when(jdbc.queryForObject(anyString(), eq(Integer.class))).thenReturn(0);

        seeder.run();

        ArgumentCaptor<String> sqlCaptor = ArgumentCaptor.forClass(String.class);

        verify(jdbc, times(20)).update(
                sqlCaptor.capture(),
                any(Object[].class)
        );

        List<String> consultas = sqlCaptor.getAllValues();

        assertEquals(10, consultas.stream()
                .filter(SQL_CONVERSACIONES::equals)
                .count());

        assertEquals(10, consultas.stream()
                .filter(SQL_MENSAJES::equals)
                .count());
    }

    @Test
    void runCuandoTablaTieneDatosNoInserta() {
        when(jdbc.queryForObject(anyString(), eq(Integer.class))).thenReturn(5);

        seeder.run();

        verify(jdbc, never()).update(anyString(), any(Object[].class));
    }

    @Test
    void runCuandoCountEsNullRealizaLaCargaInicial() {
        when(jdbc.queryForObject(anyString(), eq(Integer.class))).thenReturn(null);

        seeder.run();

        verify(jdbc, times(20)).update(
                anyString(),
                any(Object[].class)
        );
    }

    @Test
    void runCuandoConsultaFallaPropagaExcepcion() {
        when(jdbc.queryForObject(anyString(), eq(Integer.class)))
                .thenThrow(new DataAccessResourceFailureException("Error de conexión"));

        assertThrows(
                DataAccessResourceFailureException.class,
                () -> seeder.run()
        );

        verify(jdbc, never()).update(anyString(), any(Object[].class));
    }

    @Test
    void runCuandoInsercionFallaPropagaExcepcion() {
        when(jdbc.queryForObject(anyString(), eq(Integer.class))).thenReturn(0);

        when(jdbc.update(eq(SQL_CONVERSACIONES), any(Object[].class)))
                .thenThrow(new DataAccessResourceFailureException("Error al insertar"));

        assertThrows(
                DataAccessResourceFailureException.class,
                () -> seeder.run()
        );

        verify(jdbc, times(1)).update(
                eq(SQL_CONVERSACIONES),
                any(Object[].class)
        );
    }

    @Test
    void runUtilizaFormatoDeFechaCorrecto() {
        when(jdbc.queryForObject(anyString(), eq(Integer.class))).thenReturn(0);

        ArgumentCaptor<String> sqlCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<Object[]> argumentosCaptor = ArgumentCaptor.forClass(Object[].class);

        seeder.run();

        verify(jdbc, times(20)).update(
                sqlCaptor.capture(),
                argumentosCaptor.capture()
        );

        List<String> consultas = sqlCaptor.getAllValues();
        List<Object[]> argumentos = argumentosCaptor.getAllValues();

        Pattern formatoFecha = Pattern.compile("\\d{2}-\\d{2}-\\d{4} \\d{2}:\\d{2}");

        String primeraFechaConversacion = null;

        for (int i = 0; i < consultas.size(); i++) {
            Object[] valores = argumentos.get(i);

            if (SQL_CONVERSACIONES.equals(consultas.get(i))) {
                String fecha = (String) valores[2];

                assertTrue(formatoFecha.matcher(fecha).matches());
                primeraFechaConversacion = fecha;
            }

            if (SQL_MENSAJES.equals(consultas.get(i))) {
                String fechaMensaje = (String) valores[4];

                assertTrue(formatoFecha.matcher(fechaMensaje).matches());
            }
        }

        assertNotNull(primeraFechaConversacion);
    }

    @Test
    void runUtilizaLosUsuariosEsperados() {
        when(jdbc.queryForObject(anyString(), eq(Integer.class))).thenReturn(0);

        ArgumentCaptor<String> sqlCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<Object[]> argumentosCaptor = ArgumentCaptor.forClass(Object[].class);

        seeder.run();

        verify(jdbc, times(20)).update(
                sqlCaptor.capture(),
                argumentosCaptor.capture()
        );

        long[] usuariosEsperados = {1, 2, 5, 3, 4, 6, 7, 8, 9, 901};

        int indiceConversacion = 0;

        for (int i = 0; i < sqlCaptor.getAllValues().size(); i++) {
            if (SQL_CONVERSACIONES.equals(sqlCaptor.getAllValues().get(i))) {
                Object[] valores = argumentosCaptor.getAllValues().get(i);

                assertEquals((long) indiceConversacion + 1, ((Number) valores[0]).longValue());
                assertEquals(usuariosEsperados[indiceConversacion],
                        ((Number) valores[1]).longValue());
                assertEquals("PENDIENTE", valores[3]);

                indiceConversacion++;
            }
        }

        assertEquals(10, indiceConversacion);
    }

    @Test
    void runIgnoraLosArgumentosRecibidos() {
        when(jdbc.queryForObject(anyString(), eq(Integer.class))).thenReturn(1);

        seeder.run("argumento1", "argumento2");

        verify(jdbc, never()).update(anyString(), any(Object[].class));
    }
}
