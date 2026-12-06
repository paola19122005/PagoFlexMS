
package com.pagoflex.usuarios.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Base64;

import static org.junit.jupiter.api.Assertions.*;

class PasswordHasherTest {

    private PasswordHasher passwordHasher;

    @BeforeEach
    void setUp() {
        passwordHasher = new PasswordHasher();
    }

    @Test
    void generarSalt_devuelveSaltBase64De16Bytes() {
        String salt = passwordHasher.generarSalt();

        assertNotNull(salt);
        assertEquals(16, Base64.getDecoder().decode(salt).length);
    }

    @Test
    void generarSalt_generaValoresDiferentes() {
        String salt1 = passwordHasher.generarSalt();
        String salt2 = passwordHasher.generarSalt();

        assertNotEquals(salt1, salt2);
    }

    @Test
    void hash_contrasenaYSaltGeneraHash() {
        String salt = passwordHasher.generarSalt();

        String hash = passwordHasher.hash("Password1!", salt);

        assertNotNull(hash);
        assertFalse(hash.isBlank());
    }

    @Test
    void hash_mismaContrasenaYMismoSaltGeneraMismoHash() {
        String salt = passwordHasher.generarSalt();

        String hash1 = passwordHasher.hash("Password1!", salt);
        String hash2 = passwordHasher.hash("Password1!", salt);

        assertEquals(hash1, hash2);
    }

    @Test
    void hash_mismaContrasenaYSaltDiferenteGeneraHashDiferente() {
        String salt1 = passwordHasher.generarSalt();
        String salt2 = passwordHasher.generarSalt();

        String hash1 = passwordHasher.hash("Password1!", salt1);
        String hash2 = passwordHasher.hash("Password1!", salt2);

        assertNotEquals(hash1, hash2);
    }

    @Test
    void verificar_contrasenaCorrectaDevuelveTrue() {
        String salt = passwordHasher.generarSalt();
        String hash = passwordHasher.hash("Password1!", salt);

        assertTrue(passwordHasher.verificar("Password1!", salt, hash));
    }

    @Test
    void verificar_contrasenaIncorrectaDevuelveFalse() {
        String salt = passwordHasher.generarSalt();
        String hash = passwordHasher.hash("Password1!", salt);

        assertFalse(passwordHasher.verificar("Password2!", salt, hash));
    }

    @Test
    void verificar_passwordNulaDevuelveFalse() {
        assertFalse(passwordHasher.verificar(null, "salt", "hash"));
    }

    @Test
    void verificar_saltNuloDevuelveFalse() {
        assertFalse(passwordHasher.verificar("Password1!", null, "hash"));
    }

    @Test
    void verificar_hashNuloDevuelveFalse() {
        assertFalse(passwordHasher.verificar("Password1!", "salt", null));
    }

    @Test
    void validar_contrasenaValidaDevuelveListaVacia() {
        assertTrue(passwordHasher.validar("Password1!").isEmpty());
    }

    @Test
    void validar_contrasenaNulaDevuelveCincoErrores() {
        assertEquals(5, passwordHasher.validar(null).size());
    }

    @Test
    void validar_contrasenaCortaDetectaLongitud() {
        assertTrue(passwordHasher.validar("Ab1!").contains("Debe tener al menos 8 caracteres"));
    }

    @Test
    void validar_sinMayusculaDetectaError() {
        assertTrue(passwordHasher.validar("password1!").contains("Debe incluir al menos una letra mayúscula"));
    }

    @Test
    void validar_sinMinusculaDetectaError() {
        assertTrue(passwordHasher.validar("PASSWORD1!").contains("Debe incluir al menos una letra minúscula"));
    }

    @Test
    void validar_sinNumeroDetectaError() {
        assertTrue(passwordHasher.validar("Password!").contains("Debe incluir al menos un número"));
    }

    @Test
    void validar_sinCaracterEspecialDetectaError() {
        assertTrue(passwordHasher.validar("Password123").contains("Debe incluir al menos un carácter especial"));
    }
}
