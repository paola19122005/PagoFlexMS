package com.pagoflex.empresas.mapper;

import com.pagoflex.empresas.dto.request.EmpresasRegistroRequest;
import com.pagoflex.empresas.dto.response.EmpresasResponse;
import com.pagoflex.empresas.entity.Empresas;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EmpresasMapperTest {

    private EmpresasMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = new EmpresasMapper();
    }

    private EmpresasRegistroRequest crearRequest() {
        EmpresasRegistroRequest request = new EmpresasRegistroRequest();

        request.setCodigo("EC-01");
        request.setRazonSocial("Inmobiliaria Altos del Maipo SpA");
        request.setNombreFantasia("Altos del Maipo");
        request.setRut("76.845.213-K");
        request.setRubro("Inmobiliaria");
        request.setEmail("contacto@empresa.cl");
        request.setTelefono("+56 9 1234 5678");
        request.setRecargo(8500);

        return request;
    }

    @Test
    void toEntity_datosValidos_mapeaTodosLosCampos() {
        EmpresasRegistroRequest request = crearRequest();

        Empresas resultado = mapper.toEntity(request);

        assertNull(resultado.getId());
        assertEquals("EC-01", resultado.getCodigo());
        assertEquals("Inmobiliaria Altos del Maipo SpA", resultado.getRazonSocial());
        assertEquals("Altos del Maipo", resultado.getNombreFantasia());
        assertEquals("76.845.213-K", resultado.getRut());
        assertEquals("Inmobiliaria", resultado.getRubro());
        assertEquals("contacto@empresa.cl", resultado.getEmail());
        assertEquals("+56 9 1234 5678", resultado.getTelefono());
        assertEquals(8500, resultado.getRecargo());
    }

    @Test
    void toEntity_recargoNulo_conservaValorNulo() {
        EmpresasRegistroRequest request = crearRequest();
        request.setRecargo(null);

        Empresas resultado = mapper.toEntity(request);

        assertNull(resultado.getRecargo());
    }

    @Test
    void toEntity_requestNulo_lanzaNullPointerException() {
        assertThrows(
                NullPointerException.class,
                () -> mapper.toEntity(null)
        );
    }

    @Test
    void toResponse_datosValidos_mapeaTodosLosCampos() {
        Empresas empresa = new Empresas();

        empresa.setId(1001L);
        empresa.setCodigo("EC-01");
        empresa.setRazonSocial("Inmobiliaria Altos del Maipo SpA");
        empresa.setNombreFantasia("Altos del Maipo");
        empresa.setRut("76.845.213-K");
        empresa.setRubro("Inmobiliaria");
        empresa.setEmail("contacto@empresa.cl");
        empresa.setTelefono("+56 9 1234 5678");
        empresa.setRecargo(8500);

        EmpresasResponse resultado = mapper.toResponse(empresa);

        assertEquals(1001L, resultado.getId());
        assertEquals("EC-01", resultado.getCodigo());
        assertEquals("Inmobiliaria Altos del Maipo SpA", resultado.getRazonSocial());
        assertEquals("Altos del Maipo", resultado.getNombreFantasia());
        assertEquals("76.845.213-K", resultado.getRut());
        assertEquals("Inmobiliaria", resultado.getRubro());
        assertEquals("contacto@empresa.cl", resultado.getEmail());
        assertEquals("+56 9 1234 5678", resultado.getTelefono());
        assertEquals(8500, resultado.getRecargo());
    }

    @Test
    void toResponse_empresaNula_lanzaNullPointerException() {
        assertThrows(
                NullPointerException.class,
                () -> mapper.toResponse(null)
        );
    }

    @Test
    void actualizarEntity_datosValidos_actualizaCamposYConservaId() {
        Empresas empresa = new Empresas();
        empresa.setId(1001L);
        empresa.setCodigo("ANTERIOR");

        EmpresasRegistroRequest request = crearRequest();

        mapper.actualizarEntity(empresa, request);

        assertEquals(1001L, empresa.getId());
        assertEquals("EC-01", empresa.getCodigo());
        assertEquals("Inmobiliaria Altos del Maipo SpA", empresa.getRazonSocial());
        assertEquals("Altos del Maipo", empresa.getNombreFantasia());
        assertEquals("76.845.213-K", empresa.getRut());
        assertEquals("Inmobiliaria", empresa.getRubro());
        assertEquals("contacto@empresa.cl", empresa.getEmail());
        assertEquals("+56 9 1234 5678", empresa.getTelefono());
        assertEquals(8500, empresa.getRecargo());
    }

    @Test
    void actualizarEntity_recargoNulo_actualizaRecargo() {
        Empresas empresa = new Empresas();
        empresa.setRecargo(8500);

        EmpresasRegistroRequest request = crearRequest();
        request.setRecargo(null);

        mapper.actualizarEntity(empresa, request);

        assertNull(empresa.getRecargo());
    }

    @Test
    void actualizarEntity_requestNulo_lanzaNullPointerException() {
        Empresas empresa = new Empresas();

        assertThrows(
                NullPointerException.class,
                () -> mapper.actualizarEntity(empresa, null)
        );
    }
}