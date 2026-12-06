package com.pagoflex.pagos.config;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.jdbc.core.JdbcTemplate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class PagoSeederTest {

    private JdbcTemplate jdbc;
    private PagoSeeder seeder;

    @BeforeEach
    void setUp() {
        jdbc = mock(JdbcTemplate.class);
        seeder = new PagoSeeder(jdbc);
    }

    @Test
    void cuandoTablaTieneDatosNoInserta() {
        when(jdbc.queryForObject("SELECT COUNT(*) FROM pagos", Integer.class))
                .thenReturn(5);

        seeder.run();

        verify(jdbc).queryForObject("SELECT COUNT(*) FROM pagos", Integer.class);
        verify(jdbc, never()).update(anyString(), any(Object[].class));
    }

    @Test
    void cuandoTablaVaciaInserta11Pagos() {
        when(jdbc.queryForObject("SELECT COUNT(*) FROM pagos", Integer.class))
                .thenReturn(0);

        seeder.run();

        verify(jdbc, times(11)).update(anyString(), any(Object[].class));
    }

    @Test
    void cuandoCountEsNullSiembra() {
        when(jdbc.queryForObject("SELECT COUNT(*) FROM pagos", Integer.class))
                .thenReturn(null);

        seeder.run();

        verify(jdbc, times(11)).update(anyString(), any(Object[].class));
    }

    @Test
    void cuandoConsultaFallaPropagaExcepcion() {
        when(jdbc.queryForObject("SELECT COUNT(*) FROM pagos", Integer.class))
                .thenThrow(new DataAccessResourceFailureException("Error de conexión"));

        assertThrows(DataAccessResourceFailureException.class, () -> seeder.run());

        verify(jdbc, never()).update(anyString(), any(Object[].class));
    }
}