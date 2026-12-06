
package com.pagoflex.empresas.seeder;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;

import com.pagoflex.empresas.data.EmpresaSeeder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class EmpresaSeederTest {

    private JdbcTemplate jdbcTemplate;
    private EmpresaSeeder seeder;

    @BeforeEach
    void setUp() {
        jdbcTemplate = mock(JdbcTemplate.class);
        seeder = new EmpresaSeeder(jdbcTemplate);
    }

    @Test
    void run_siYaExistenEmpresas_noDebeInsertarDatos() {
        when(jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM empresas",
                Integer.class
        )).thenReturn(5);

        assertDoesNotThrow(() -> seeder.run());

        verify(jdbcTemplate, never()).update(anyString(), any(Object[].class));
    }

    @Test
    void run_siNoExistenEmpresas_debeInsertarDatosIniciales() {
        when(jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM empresas",
                Integer.class
        )).thenReturn(0);

        assertDoesNotThrow(() -> seeder.run());

        verify(jdbcTemplate, times(11))
                .update(anyString(), any(Object[].class));
    }

    @Test
    void run_siCantidadEsNula_debeInsertarDatosIniciales() {
        when(jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM empresas",
                Integer.class
        )).thenReturn(null);

        assertDoesNotThrow(() -> seeder.run());

        verify(jdbcTemplate, times(11))
                .update(anyString(), any(Object[].class));
    }

    @Test
    void run_siConsultaFalla_debePropagarExcepcion() {
        when(jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM empresas",
                Integer.class
        )).thenThrow(new RuntimeException("Error de base de datos"));

        assertThrows(RuntimeException.class, () -> seeder.run());
    }
}
