
package com.pagoflex.empresas.dto.response;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EmpresasResponseTest {

    @Test
    void gettersYSetters_debenAsignarTodosLosCampos() {
        EmpresasResponse response = new EmpresasResponse();

        response.setId(1L);
        response.setCodigo("EMP001");
        response.setRazonSocial("Empresa de Prueba SpA");
        response.setNombreFantasia("Empresa Prueba");
        response.setRut("76.123.456-7");
        response.setRubro("Tecnología");
        response.setEmail("contacto@empresa.cl");
        response.setTelefono("+56912345678");
        response.setRecargo(10);

        assertEquals(1L, response.getId());
        assertEquals("EMP001", response.getCodigo());
        assertEquals("Empresa de Prueba SpA", response.getRazonSocial());
        assertEquals("Empresa Prueba", response.getNombreFantasia());
        assertEquals("76.123.456-7", response.getRut());
        assertEquals("Tecnología", response.getRubro());
        assertEquals("contacto@empresa.cl", response.getEmail());
        assertEquals("+56912345678", response.getTelefono());
        assertEquals(10,0, response.getRecargo());
    }

    @Test
    void getters_debenAceptarCamposNulos() {
        EmpresasResponse response = new EmpresasResponse();

        assertNull(response.getId());
        assertNull(response.getCodigo());
        assertNull(response.getRazonSocial());
        assertNull(response.getNombreFantasia());
        assertNull(response.getRut());
        assertNull(response.getRubro());
        assertNull(response.getEmail());
        assertNull(response.getTelefono());
        assertNull(response.getRecargo());
    }
}
