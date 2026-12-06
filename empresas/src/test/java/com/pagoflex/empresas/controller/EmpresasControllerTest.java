
package com.pagoflex.empresas.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.pagoflex.empresas.dto.request.EmpresasRegistroRequest;
import com.pagoflex.empresas.dto.response.EmpresasResponse;
import com.pagoflex.empresas.exception.EmpresaDuplicadaException;
import com.pagoflex.empresas.exception.EmpresaNoEncontradaException;
import com.pagoflex.empresas.exception.GlobalExceptionHandler;
import com.pagoflex.empresas.service.EmpresasService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(
        controllers = EmpresasController.class,
        properties = "eureka.client.enabled=false"
)
@Import(GlobalExceptionHandler.class)
class EmpresasControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private EmpresasService empresasService;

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

    private EmpresasResponse crearResponse() {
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
        return response;
    }

    @Test
    void crear_debeRetornar201YEmpresaCreada() throws Exception {
        EmpresasRegistroRequest request = crearRequestValido();
        EmpresasResponse response = crearResponse();

        when(empresasService.crear(any(EmpresasRegistroRequest.class)))
                .thenReturn(response);

        mockMvc.perform(post("/api/empresas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.codigo").value("EMP001"))
                .andExpect(jsonPath("$.razonSocial")
                        .value("Empresa de Prueba SpA"))
                .andExpect(jsonPath("$.email")
                        .value("contacto@empresa.cl"));

        verify(empresasService).crear(any(EmpresasRegistroRequest.class));
    }

    @Test
    void crear_conDatosInvalidos_debeRetornar400() throws Exception {
        String jsonInvalido = """
                {
                    "codigo": "",
                    "razonSocial": "",
                    "nombreFantasia": "",
                    "rut": "",
                    "rubro": "",
                    "email": "correo-invalido",
                    "telefono": ""
                }
                """;

        mockMvc.perform(post("/api/empresas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonInvalido))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("DATOS_INVALIDOS"))
                .andExpect(jsonPath("$.details").isArray());

        verifyNoInteractions(empresasService);
    }

    @Test
    void crear_conEmpresaDuplicada_debeRetornar409() throws Exception {
        EmpresasRegistroRequest request = crearRequestValido();

        when(empresasService.crear(any(EmpresasRegistroRequest.class)))
                .thenThrow(new EmpresaDuplicadaException(
                        "La empresa ya existe"
                ));

        mockMvc.perform(post("/api/empresas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("EMPRESA_DUPLICADA"));

        verify(empresasService).crear(any(EmpresasRegistroRequest.class));
    }

    @Test
    void listarTodos_debeRetornarListaDeEmpresas() throws Exception {
        EmpresasResponse response = crearResponse();

        when(empresasService.listarTodos())
                .thenReturn(List.of(response));

        mockMvc.perform(get("/api/empresas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].codigo").value("EMP001"));

        verify(empresasService).listarTodos();
    }

    @Test
    void listarTodos_sinEmpresas_debeRetornarListaVacia() throws Exception {
        when(empresasService.listarTodos()).thenReturn(List.of());

        mockMvc.perform(get("/api/empresas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(0));

        verify(empresasService).listarTodos();
    }

    @Test
    void obtenerPorId_debeRetornarEmpresa() throws Exception {
        when(empresasService.obtenerPorId(1L))
                .thenReturn(crearResponse());

        mockMvc.perform(get("/api/empresas/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.codigo").value("EMP001"));

        verify(empresasService).obtenerPorId(1L);
    }

    @Test
    void obtenerPorId_siNoExiste_debeRetornar404() throws Exception {
        when(empresasService.obtenerPorId(99L))
                .thenThrow(new EmpresaNoEncontradaException(
                        "Empresa no encontrada: 99"
                ));

        mockMvc.perform(get("/api/empresas/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code")
                        .value("EMPRESA_NO_ENCONTRADA"));

        verify(empresasService).obtenerPorId(99L);
    }

    @Test
    void obtenerPorCodigo_debeRetornarEmpresa() throws Exception {
        when(empresasService.obtenerPorCodigo("EMP001"))
                .thenReturn(crearResponse());

        mockMvc.perform(get("/api/empresas/codigo/EMP001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.codigo").value("EMP001"));

        verify(empresasService).obtenerPorCodigo("EMP001");
    }

    @Test
    void obtenerPorRut_debeRetornarEmpresa() throws Exception {
        when(empresasService.obtenerPorRut("76.123.456-7"))
                .thenReturn(crearResponse());

        mockMvc.perform(get("/api/empresas/rut/76.123.456-7"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rut").value("76.123.456-7"));

        verify(empresasService).obtenerPorRut("76.123.456-7");
    }

    @Test
    void actualizar_debeRetornarEmpresaActualizada() throws Exception {
        EmpresasRegistroRequest request = crearRequestValido();
        request.setRazonSocial("Nueva Razón Social");

        EmpresasResponse response = crearResponse();
        response.setRazonSocial("Nueva Razón Social");

        when(empresasService.actualizar(
                eq(1L),
                any(EmpresasRegistroRequest.class)
        )).thenReturn(response);

        mockMvc.perform(put("/api/empresas/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.razonSocial")
                        .value("Nueva Razón Social"));

        verify(empresasService).actualizar(
                eq(1L),
                any(EmpresasRegistroRequest.class)
        );
    }

    @Test
    void actualizar_conDatosInvalidos_debeRetornar400() throws Exception {
        String jsonInvalido = """
                {
                    "codigo": "",
                    "razonSocial": "",
                    "nombreFantasia": "",
                    "rut": "",
                    "rubro": "",
                    "email": "invalido",
                    "telefono": ""
                }
                """;

        mockMvc.perform(put("/api/empresas/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonInvalido))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("DATOS_INVALIDOS"));

        verifyNoInteractions(empresasService);
    }

    @Test
    void actualizar_siNoExiste_debeRetornar404() throws Exception {
        EmpresasRegistroRequest request = crearRequestValido();

        when(empresasService.actualizar(
                eq(99L),
                any(EmpresasRegistroRequest.class)
        )).thenThrow(new EmpresaNoEncontradaException(
                "Empresa no encontrada: 99"
        ));

        mockMvc.perform(put("/api/empresas/99")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code")
                        .value("EMPRESA_NO_ENCONTRADA"));

        verify(empresasService).actualizar(
                eq(99L),
                any(EmpresasRegistroRequest.class)
        );
    }

    @Test
    void eliminar_debeRetornar204() throws Exception {
        doNothing().when(empresasService).eliminar(1L);

        mockMvc.perform(delete("/api/empresas/1"))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));

        verify(empresasService).eliminar(1L);
    }

    @Test
    void eliminar_siNoExiste_debeRetornar404() throws Exception {
        doThrow(new EmpresaNoEncontradaException(
                "Empresa no encontrada: 99"
        )).when(empresasService).eliminar(99L);

        mockMvc.perform(delete("/api/empresas/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code")
                        .value("EMPRESA_NO_ENCONTRADA"));

        verify(empresasService).eliminar(99L);
    }

    @Test
    void crear_siServicioFalla_debeRetornar500() throws Exception {
        EmpresasRegistroRequest request = crearRequestValido();

        when(empresasService.crear(any(EmpresasRegistroRequest.class)))
                .thenThrow(new RuntimeException("Error de prueba"));

        mockMvc.perform(post("/api/empresas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.code").value("ERROR_INTERNO"));

        verify(empresasService).crear(any(EmpresasRegistroRequest.class));
    }
}
