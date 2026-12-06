
package com.pagoflex.reportes.config;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

class ReporteSeederTest {

    private JdbcTemplate jdbc;
    private ReporteSeeder seeder;

    @BeforeEach
    void setUp() {
        jdbc = mock(JdbcTemplate.class);
        seeder = new ReporteSeeder(jdbc);
    }

    @Test
    void run_conReportesExistentes_noInsertaDatos() {
        when(jdbc.queryForObject("SELECT COUNT(*) FROM reportes", Integer.class))
                .thenReturn(5);

        seeder.run();

        verify(jdbc, never()).update(anyString(), any(Object[].class));
    }

    @Test
    void run_conTablaVacia_insertaSieteReportesYSieteMensajes() {
        when(jdbc.queryForObject("SELECT COUNT(*) FROM reportes", Integer.class))
                .thenReturn(0);

        seeder.run();

        verify(jdbc, times(14)).update(anyString(), any(Object[].class));
    }

    @Test
    void run_conConteoNulo_insertaDatosIniciales() {
        when(jdbc.queryForObject("SELECT COUNT(*) FROM reportes", Integer.class))
                .thenReturn(null);

        seeder.run();

        verify(jdbc, times(14)).update(anyString(), any(Object[].class));
    }
}
