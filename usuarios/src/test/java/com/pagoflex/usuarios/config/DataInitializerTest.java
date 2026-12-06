package com.pagoflex.usuarios.config;

import com.pagoflex.usuarios.security.PasswordHasher;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

class DataInitializerTest {

    private JdbcTemplate jdbc;
    private PasswordHasher passwordHasher;
    private DataInitializer initializer;

    @BeforeEach
    void setUp() {
        jdbc = mock(JdbcTemplate.class);
        passwordHasher = mock(PasswordHasher.class);
        initializer = new DataInitializer(jdbc, passwordHasher);
    }

    @Test
    void runDebeInsertar27UsuariosCuandoLaTablaEstaVacia() {
        when(jdbc.queryForObject("SELECT COUNT(*) FROM usuarios", Integer.class))
                .thenReturn(0);
        when(passwordHasher.generarSalt()).thenReturn("salt-test");
        when(passwordHasher.hash("PagoFlex123!", "salt-test")).thenReturn("hash-test");

        initializer.run();

        verify(passwordHasher).generarSalt();
        verify(passwordHasher).hash("PagoFlex123!", "salt-test");
        verify(jdbc, times(27)).update(anyString(), any(Object[].class));
    }

    @Test
    void runNoDebeInsertarUsuariosCuandoLaTablaTieneDatos() {
        when(jdbc.queryForObject("SELECT COUNT(*) FROM usuarios", Integer.class))
                .thenReturn(5);

        initializer.run();

        verify(jdbc).queryForObject("SELECT COUNT(*) FROM usuarios", Integer.class);
        verifyNoInteractions(passwordHasher);
        verify(jdbc, never()).update(anyString(), any(Object[].class));
    }

    @Test
    void runDebeInsertarUsuariosCuandoElConteoEsCero() {
        when(jdbc.queryForObject("SELECT COUNT(*) FROM usuarios", Integer.class))
                .thenReturn(0);
        when(passwordHasher.generarSalt()).thenReturn("salt-test");
        when(passwordHasher.hash("PagoFlex123!", "salt-test")).thenReturn("hash-test");

        initializer.run();

        verify(jdbc, times(27)).update(anyString(), any(Object[].class));
    }

    @Test
    void runDebeInsertarUsuariosCuandoElConteoEsNull() {
        when(jdbc.queryForObject("SELECT COUNT(*) FROM usuarios", Integer.class))
                .thenReturn(null);
        when(passwordHasher.generarSalt()).thenReturn("salt-test");
        when(passwordHasher.hash("PagoFlex123!", "salt-test")).thenReturn("hash-test");

        initializer.run();

        verify(passwordHasher).generarSalt();
        verify(passwordHasher).hash("PagoFlex123!", "salt-test");
        verify(jdbc, times(27)).update(anyString(), any(Object[].class));
    }
}