package com.pagoflex.empresas.service;

import com.pagoflex.empresas.dto.request.EmpresasRegistroRequest;
import com.pagoflex.empresas.dto.response.EmpresasResponse;
import com.pagoflex.empresas.entity.Empresas;
import com.pagoflex.empresas.exception.EmpresaDuplicadaException;
import com.pagoflex.empresas.exception.EmpresaNoEncontradaException;
import com.pagoflex.empresas.mapper.EmpresasMapper;
import com.pagoflex.empresas.repository.EmpresasRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.dao.DataIntegrityViolationException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmpresasServiceTest {

    @Mock
    private EmpresasRepository empresasRepository;

    @Mock
    private EmpresasMapper empresasMapper;

    @InjectMocks
    private EmpresasService empresasService;

    private EmpresasRegistroRequest request;
    private Empresas empresa;
    private EmpresasResponse response;

    @BeforeEach
    void setUp() {
        request = new EmpresasRegistroRequest();
        request.setCodigo("EC-01");
        request.setRut("76.845.213-K");

        empresa = new Empresas();
        empresa.setId(1L);
        empresa.setCodigo("EC-01");
        empresa.setRut("76.845.213-K");

        response = new EmpresasResponse();
        response.setId(1L);
        response.setCodigo("EC-01");
        response.setRut("76.845.213-K");
    }

    // =========================
    // CREAR
    // =========================

    @Test
    void crear_datosValidos_guardaYDevuelveResponse() {
        when(empresasRepository.existsByCodigo("EC-01")).thenReturn(false);
        when(empresasRepository.existsByRut("76.845.213-K")).thenReturn(false);
        when(empresasMapper.toEntity(request)).thenReturn(empresa);
        when(empresasRepository.save(empresa)).thenReturn(empresa);
        when(empresasMapper.toResponse(empresa)).thenReturn(response);

        EmpresasResponse resultado = empresasService.crear(request);

        assertSame(response, resultado);
        verify(empresasRepository).existsByCodigo("EC-01");
        verify(empresasRepository).existsByRut("76.845.213-K");
        verify(empresasMapper).toEntity(request);
        verify(empresasRepository).save(empresa);
        verify(empresasMapper).toResponse(empresa);
    }

    @Test
    void crear_codigoDuplicado_lanzaExcepcion() {
        when(empresasRepository.existsByCodigo("EC-01")).thenReturn(true);

        EmpresaDuplicadaException exception = assertThrows(
                EmpresaDuplicadaException.class,
                () -> empresasService.crear(request)
        );

        assertEquals(
                "Ya existe una empresa con el código: EC-01",
                exception.getMessage()
        );

        verify(empresasRepository, never()).existsByRut(anyString());
        verify(empresasRepository, never()).save(any(Empresas.class));
        verifyNoInteractions(empresasMapper);
    }

    @Test
    void crear_rutDuplicado_lanzaExcepcion() {
        when(empresasRepository.existsByCodigo("EC-01")).thenReturn(false);
        when(empresasRepository.existsByRut("76.845.213-K")).thenReturn(true);

        EmpresaDuplicadaException exception = assertThrows(
                EmpresaDuplicadaException.class,
                () -> empresasService.crear(request)
        );

        assertEquals(
                "Ya existe una empresa con el RUT: 76.845.213-K",
                exception.getMessage()
        );

        verify(empresasRepository, never()).save(any(Empresas.class));
        verifyNoInteractions(empresasMapper);
    }

    @Test
    void crear_errorAlGuardar_propagaExcepcion() {
        when(empresasRepository.existsByCodigo("EC-01")).thenReturn(false);
        when(empresasRepository.existsByRut("76.845.213-K")).thenReturn(false);
        when(empresasMapper.toEntity(request)).thenReturn(empresa);
        when(empresasRepository.save(empresa))
                .thenThrow(new DataIntegrityViolationException("Error de integridad"));

        assertThrows(
                DataIntegrityViolationException.class,
                () -> empresasService.crear(request)
        );

        verify(empresasMapper, never()).toResponse(any(Empresas.class));
    }

    // =========================
    // LISTAR TODOS
    // =========================

    @Test
    void listarTodos_conEmpresas_devuelveListaMapeada() {
        Empresas segundaEmpresa = new Empresas();
        segundaEmpresa.setId(2L);

        EmpresasResponse segundaResponse = new EmpresasResponse();
        segundaResponse.setId(2L);

        when(empresasRepository.findAll())
                .thenReturn(List.of(empresa, segundaEmpresa));
        when(empresasMapper.toResponse(empresa)).thenReturn(response);
        when(empresasMapper.toResponse(segundaEmpresa)).thenReturn(segundaResponse);

        List<EmpresasResponse> resultado = empresasService.listarTodos();

        assertEquals(2, resultado.size());
        assertSame(response, resultado.get(0));
        assertSame(segundaResponse, resultado.get(1));

        verify(empresasMapper).toResponse(empresa);
        verify(empresasMapper).toResponse(segundaEmpresa);
    }

    @Test
    void listarTodos_sinEmpresas_devuelveListaVacia() {
        when(empresasRepository.findAll()).thenReturn(List.of());

        List<EmpresasResponse> resultado = empresasService.listarTodos();

        assertTrue(resultado.isEmpty());
        verifyNoInteractions(empresasMapper);
    }

    // =========================
    // OBTENER POR ID
    // =========================

    @Test
    void obtenerPorId_empresaExiste_devuelveResponse() {
        when(empresasRepository.findById(1L)).thenReturn(Optional.of(empresa));
        when(empresasMapper.toResponse(empresa)).thenReturn(response);

        EmpresasResponse resultado = empresasService.obtenerPorId(1L);

        assertSame(response, resultado);
        verify(empresasMapper).toResponse(empresa);
    }

    @Test
    void obtenerPorId_empresaNoExiste_lanzaExcepcion() {
        when(empresasRepository.findById(99L)).thenReturn(Optional.empty());

        EmpresaNoEncontradaException exception = assertThrows(
                EmpresaNoEncontradaException.class,
                () -> empresasService.obtenerPorId(99L)
        );

        assertEquals("Empresa no encontrada: 99", exception.getMessage());
        verify(empresasMapper, never()).toResponse(any(Empresas.class));
    }

    // =========================
    // OBTENER POR CÓDIGO
    // =========================

    @Test
    void obtenerPorCodigo_empresaExiste_devuelveResponse() {
        when(empresasRepository.findByCodigo("EC-01")).thenReturn(Optional.of(empresa));
        when(empresasMapper.toResponse(empresa)).thenReturn(response);

        EmpresasResponse resultado = empresasService.obtenerPorCodigo("EC-01");

        assertSame(response, resultado);
        verify(empresasMapper).toResponse(empresa);
    }

    @Test
    void obtenerPorCodigo_empresaNoExiste_lanzaExcepcion() {
        when(empresasRepository.findByCodigo("EC-99")).thenReturn(Optional.empty());

        EmpresaNoEncontradaException exception = assertThrows(
                EmpresaNoEncontradaException.class,
                () -> empresasService.obtenerPorCodigo("EC-99")
        );

        assertEquals(
                "Empresa no encontrada con código: EC-99",
                exception.getMessage()
        );
    }

    // =========================
    // OBTENER POR RUT
    // =========================

    @Test
    void obtenerPorRut_empresaExiste_devuelveResponse() {
        when(empresasRepository.findByRut("76.845.213-K")).thenReturn(Optional.of(empresa));
        when(empresasMapper.toResponse(empresa)).thenReturn(response);

        EmpresasResponse resultado = empresasService.obtenerPorRut("76.845.213-K");

        assertSame(response, resultado);
        verify(empresasMapper).toResponse(empresa);
    }

    @Test
    void obtenerPorRut_empresaNoExiste_lanzaExcepcion() {
        when(empresasRepository.findByRut("11.111.111-1")).thenReturn(Optional.empty());

        EmpresaNoEncontradaException exception = assertThrows(
                EmpresaNoEncontradaException.class,
                () -> empresasService.obtenerPorRut("11.111.111-1")
        );

        assertEquals(
                "Empresa no encontrada con RUT: 11.111.111-1",
                exception.getMessage()
        );
    }

    // =========================
    // ACTUALIZAR
    // =========================

    @Test
    void actualizar_mismaEmpresaConservaCodigoYRut_actualizaDatos() {
        when(empresasRepository.findById(1L)).thenReturn(Optional.of(empresa));
        when(empresasRepository.findByCodigo("EC-01")).thenReturn(Optional.of(empresa));
        when(empresasRepository.findByRut("76.845.213-K")).thenReturn(Optional.of(empresa));
        when(empresasRepository.save(empresa)).thenReturn(empresa);
        when(empresasMapper.toResponse(empresa)).thenReturn(response);

        EmpresasResponse resultado = empresasService.actualizar(1L, request);

        assertSame(response, resultado);
        verify(empresasMapper).actualizarEntity(empresa, request);
        verify(empresasRepository).save(empresa);
        verify(empresasMapper).toResponse(empresa);
    }

    @Test
    void actualizar_codigoYRutSinCoincidencias_actualizaDatos() {
        when(empresasRepository.findById(1L)).thenReturn(Optional.of(empresa));
        when(empresasRepository.findByCodigo("EC-01")).thenReturn(Optional.empty());
        when(empresasRepository.findByRut("76.845.213-K")).thenReturn(Optional.empty());
        when(empresasRepository.save(empresa)).thenReturn(empresa);
        when(empresasMapper.toResponse(empresa)).thenReturn(response);

        EmpresasResponse resultado = empresasService.actualizar(1L, request);

        assertSame(response, resultado);
        verify(empresasMapper).actualizarEntity(empresa, request);
        verify(empresasRepository).save(empresa);
    }

    @Test
    void actualizar_empresaNoExiste_lanzaExcepcion() {
        when(empresasRepository.findById(99L)).thenReturn(Optional.empty());

        EmpresaNoEncontradaException exception = assertThrows(
                EmpresaNoEncontradaException.class,
                () -> empresasService.actualizar(99L, request)
        );

        assertEquals("Empresa no encontrada: 99", exception.getMessage());
        verify(empresasRepository, never()).findByCodigo(anyString());
        verify(empresasRepository, never()).findByRut(anyString());
        verify(empresasRepository, never()).save(any(Empresas.class));
        verifyNoInteractions(empresasMapper);
    }

    @Test
    void actualizar_codigoDeOtraEmpresa_lanzaExcepcion() {
        Empresas otraEmpresa = new Empresas();
        otraEmpresa.setId(2L);

        when(empresasRepository.findById(1L)).thenReturn(Optional.of(empresa));
        when(empresasRepository.findByCodigo("EC-01"))
                .thenReturn(Optional.of(otraEmpresa));

        EmpresaDuplicadaException exception = assertThrows(
                EmpresaDuplicadaException.class,
                () -> empresasService.actualizar(1L, request)
        );

        assertEquals(
                "Ya existe una empresa con el código: EC-01",
                exception.getMessage()
        );

        verify(empresasRepository, never()).findByRut(anyString());
        verify(empresasRepository, never()).save(any(Empresas.class));
        verifyNoInteractions(empresasMapper);
    }

    @Test
    void actualizar_rutDeOtraEmpresa_lanzaExcepcion() {
        Empresas otraEmpresa = new Empresas();
        otraEmpresa.setId(2L);

        when(empresasRepository.findById(1L)).thenReturn(Optional.of(empresa));
        when(empresasRepository.findByCodigo("EC-01")).thenReturn(Optional.empty());
        when(empresasRepository.findByRut("76.845.213-K"))
                .thenReturn(Optional.of(otraEmpresa));

        EmpresaDuplicadaException exception = assertThrows(
                EmpresaDuplicadaException.class,
                () -> empresasService.actualizar(1L, request)
        );

        assertEquals(
                "Ya existe una empresa con el RUT: 76.845.213-K",
                exception.getMessage()
        );

        verify(empresasRepository, never()).save(any(Empresas.class));
        verify(empresasMapper, never()).actualizarEntity(any(Empresas.class),
                any(EmpresasRegistroRequest.class));
    }

    // =========================
    // ELIMINAR
    // =========================

    @Test
    void eliminar_empresaExiste_eliminaRegistro() {
        when(empresasRepository.findById(1L)).thenReturn(Optional.of(empresa));

        assertDoesNotThrow(() -> empresasService.eliminar(1L));

        verify(empresasRepository).delete(empresa);
    }

    @Test
    void eliminar_empresaNoExiste_lanzaExcepcion() {
        when(empresasRepository.findById(99L)).thenReturn(Optional.empty());

        EmpresaNoEncontradaException exception = assertThrows(
                EmpresaNoEncontradaException.class,
                () -> empresasService.eliminar(99L)
        );

        assertEquals("Empresa no encontrada: 99", exception.getMessage());
        verify(empresasRepository, never()).delete(any(Empresas.class));
    }
}