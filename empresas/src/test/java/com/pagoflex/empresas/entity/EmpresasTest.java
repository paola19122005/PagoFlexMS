
package com.pagoflex.empresas.entity;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EmpresasTest {

    @Test
    void gettersYSetters_debenAsignarTodosLosCampos() {
        Empresas empresa = new Empresas();

        empresa.setId(1L);
        empresa.setCodigo("EMP001");
        empresa.setRazonSocial("Empresa de Prueba SpA");
        empresa.setNombreFantasia("Empresa Prueba");
        empresa.setRut("76.123.456-7");
        empresa.setRubro("Tecnología");
        empresa.setEmail("contacto@empresa.cl");
        empresa.setTelefono("+56912345678");
        empresa.setRecargo(10);

        assertEquals(1L, empresa.getId());
        assertEquals("EMP001", empresa.getCodigo());
        assertEquals("Empresa de Prueba SpA", empresa.getRazonSocial());
        assertEquals("Empresa Prueba", empresa.getNombreFantasia());
        assertEquals("76.123.456-7", empresa.getRut());
        assertEquals("Tecnología", empresa.getRubro());
        assertEquals("contacto@empresa.cl", empresa.getEmail());
        assertEquals("+56912345678", empresa.getTelefono());
        assertEquals(10,0, empresa.getRecargo());
    }

    @Test
    void getters_debenRetornarNulosCuandoNoSeAsignanValores() {
        Empresas empresa = new Empresas();

        assertNull(empresa.getId());
        assertNull(empresa.getCodigo());
        assertNull(empresa.getRazonSocial());
        assertNull(empresa.getNombreFantasia());
        assertNull(empresa.getRut());
        assertNull(empresa.getRubro());
        assertNull(empresa.getEmail());
        assertNull(empresa.getTelefono());
        assertNull(empresa.getRecargo());
    }
}
