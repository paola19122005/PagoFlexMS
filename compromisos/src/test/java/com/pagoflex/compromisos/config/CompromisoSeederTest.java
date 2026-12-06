
package com.pagoflex.compromisos.config;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CompromisoSeederTest {

    private static final String SQL_COUNT =
            "SELECT COUNT(*) FROM compromiso";

    private static final String SQL_ESTADO =
            "SELECT id_estado_compromiso FROM estado_compromiso WHERE nombre = ?";

    private static final String SQL_INSERT_ESTADO =
            "INSERT INTO estado_compromiso (nombre) VALUES (?)";

    @Mock
    private JdbcTemplate jdbc;

    @InjectMocks
    private CompromisoSeeder seeder;

    @Test
    void runCuandoYaExistenCompromisosNoInsertaNada() {
        when(jdbc.queryForObject(SQL_COUNT, Integer.class))
                .thenReturn(33);

        seeder.run();

        verify(jdbc, never())
                .queryForList(anyString(), eq(Integer.class), anyString());

        verify(jdbc, never()).update(anyString(), any(Object[].class));
    }

    @Test
    void runCuandoTablaVaciaConTodosLosEstadosInsertaLos33Compromisos() {
        when(jdbc.queryForObject(SQL_COUNT, Integer.class))
                .thenReturn(0);

        when(jdbc.queryForList(
                eq(SQL_ESTADO), eq(Integer.class), anyString()))
                .thenReturn(List.of(1));

        seeder.run();

        ArgumentCaptor<String> sql =
                ArgumentCaptor.forClass(String.class);

        verify(jdbc, times(33))
                .update(sql.capture(), any(Object[].class));

        assertTrue(sql.getAllValues().stream()
                .allMatch(s -> s.startsWith("INSERT INTO compromiso")));

        verify(jdbc, never())
                .update(eq(SQL_INSERT_ESTADO), any(Object[].class));
    }

    @Test
    void runCuentaCadaEstadoUnaVezCuandoTodosExisten() {
        when(jdbc.queryForObject(SQL_COUNT, Integer.class))
                .thenReturn(0);

        when(jdbc.queryForList(
                eq(SQL_ESTADO), eq(Integer.class), anyString()))
                .thenReturn(List.of(1));

        seeder.run();

        verify(jdbc, times(5))
                .queryForList(eq(SQL_ESTADO), eq(Integer.class), anyString());
    }

    @Test
    void runCuandoFaltaUnEstadoLoInsertaYVuelveAConsultar() {
        when(jdbc.queryForObject(SQL_COUNT, Integer.class))
                .thenReturn(0);

        when(jdbc.queryForList(
                eq(SQL_ESTADO), eq(Integer.class), eq("PENDIENTE")))
                .thenReturn(List.of(1));

        when(jdbc.queryForList(
                eq(SQL_ESTADO), eq(Integer.class), eq("VENCIDO")))
                .thenReturn(List.of())
                .thenReturn(List.of(7));

        when(jdbc.queryForList(
                eq(SQL_ESTADO), eq(Integer.class), eq("PAGADO")))
                .thenReturn(List.of(2));

        when(jdbc.queryForList(
                eq(SQL_ESTADO), eq(Integer.class), eq("EN_REVISION")))
                .thenReturn(List.of(3));

        when(jdbc.queryForList(
                eq(SQL_ESTADO), eq(Integer.class), eq("ANULADO")))
                .thenReturn(List.of(4));

        seeder.run();

        verify(jdbc).update(SQL_INSERT_ESTADO, "VENCIDO");

        verify(jdbc, times(2))
                .queryForList(eq(SQL_ESTADO), eq(Integer.class), eq("VENCIDO"));
    }

    @Test
    void runCuandoCountEsNullSiembraIgualmente() {
        when(jdbc.queryForObject(SQL_COUNT, Integer.class))
                .thenReturn(null);

        when(jdbc.queryForList(
                eq(SQL_ESTADO), eq(Integer.class), anyString()))
                .thenReturn(List.of(1));

        seeder.run();

        verify(jdbc, times(33))
                .update(anyString(), any(Object[].class));
    }

    @Test
    void runCuandoFallaLaConsultaPropagaLaExcepcion() {
        when(jdbc.queryForObject(SQL_COUNT, Integer.class))
                .thenThrow(
                        new DataAccessResourceFailureException("sin conexión"));

        assertThrows(
                DataAccessResourceFailureException.class,
                () -> seeder.run()
        );

        verify(jdbc, never())
                .queryForList(anyString(), eq(Integer.class), anyString());

        verify(jdbc, never())
                .update(anyString(), any(Object[].class));
    }
}
