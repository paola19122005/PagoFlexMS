
package com.pagoflex.empresas.dto.request;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EmpresasRegistroRequestTest {

    private static ValidatorFactory factory;
    private static Validator validator;

    @BeforeAll
    static void setUp() {
        factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @AfterAll
    static void tearDown() {
        factory.close();
    }

    private EmpresasRegistroRequest crearRequestValido() {
        EmpresasRegistroRequest request = new EmpresasRegistroRequest();
        request.setCodigo("EMP001");
        request.setRazonSocial("Empresa de Prueba SpA");
        request.setNombreFantasia("Empresa Prueba");
        request.setRut("76.123.456-7");
        request.setRubro("Tecnología");
        request.setEmail("contacto@empresa.cl");
        request.setTelefono("+56912345678");
        request.setRecargo(10);
        return request;
    }

    @Test
    void validarRequestCompleto_debeSerValido() {
        EmpresasRegistroRequest request = crearRequestValido();

        assertTrue(validator.validate(request).isEmpty());
    }

    @Test
    void validarCodigoVacio_debeGenerarError() {
        EmpresasRegistroRequest request = crearRequestValido();
        request.setCodigo("");

        assertFalse(validator.validate(request).isEmpty());
    }

    @Test
    void validarRazonSocialVacia_debeGenerarError() {
        EmpresasRegistroRequest request = crearRequestValido();
        request.setRazonSocial(" ");

        assertFalse(validator.validate(request).isEmpty());
    }

    @Test
    void validarNombreFantasiaVacio_debeGenerarError() {
        EmpresasRegistroRequest request = crearRequestValido();
        request.setNombreFantasia("");

        assertFalse(validator.validate(request).isEmpty());
    }

    @Test
    void validarRutVacio_debeGenerarError() {
        EmpresasRegistroRequest request = crearRequestValido();
        request.setRut("");

        assertFalse(validator.validate(request).isEmpty());
    }

    @Test
    void validarRubroVacio_debeGenerarError() {
        EmpresasRegistroRequest request = crearRequestValido();
        request.setRubro("");

        assertFalse(validator.validate(request).isEmpty());
    }

    @Test
    void validarEmailInvalido_debeGenerarError() {
        EmpresasRegistroRequest request = crearRequestValido();
        request.setEmail("correo-invalido");

        assertFalse(validator.validate(request).isEmpty());
    }

    @Test
    void validarTelefonoVacio_debeGenerarError() {
        EmpresasRegistroRequest request = crearRequestValido();
        request.setTelefono("");

        assertFalse(validator.validate(request).isEmpty());
    }

    @Test
    void validarRecargoNegativo_debeGenerarError() {
        EmpresasRegistroRequest request = crearRequestValido();
        request.setRecargo(-10);

        assertFalse(validator.validate(request).isEmpty());
    }

    @Test
    void validarRecargoCero_debeSerValido() {
        EmpresasRegistroRequest request = crearRequestValido();
        request.setRecargo(00);

        assertTrue(validator.validate(request).isEmpty());
    }

    @Test
    void validarRecargoNulo_debeSerValido() {
        EmpresasRegistroRequest request = crearRequestValido();
        request.setRecargo(null);

        assertTrue(validator.validate(request).isEmpty());
    }

    @Test
    void validarCodigoQueSuperaLongitudMaxima_debeGenerarError() {
        EmpresasRegistroRequest request = crearRequestValido();
        request.setCodigo("A".repeat(51));

        assertFalse(validator.validate(request).isEmpty());
    }

    @Test
    void validarEmailQueSuperaLongitudMaxima_debeGenerarError() {
        EmpresasRegistroRequest request = crearRequestValido();
        request.setEmail("a".repeat(90) + "@empresa.cl");

        assertFalse(validator.validate(request).isEmpty());
    }
}
