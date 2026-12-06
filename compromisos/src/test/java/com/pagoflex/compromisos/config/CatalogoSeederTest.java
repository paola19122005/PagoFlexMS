
package com.pagoflex.compromisos.config;

import com.pagoflex.compromisos.entity.EstadoCompromiso;
import com.pagoflex.compromisos.entity.MotivoAnulacion;
import com.pagoflex.compromisos.repository.EstadoCompromisoRepository;
import com.pagoflex.compromisos.repository.MotivoAnulacionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CatalogoSeederTest {

    @Mock
    private EstadoCompromisoRepository estados;

    @Mock
    private MotivoAnulacionRepository motivos;

    @InjectMocks
    private CatalogoSeeder seeder;

    @Test
    void runCatalogoVacioGuardaCincoEstadosYUnMotivo() {
        when(estados.findByNombre(anyString())).thenReturn(Optional.empty());
        when(motivos.findByNombre(anyString())).thenReturn(Optional.empty());

        seeder.run();

        ArgumentCaptor<EstadoCompromiso> captorEstado =
                ArgumentCaptor.forClass(EstadoCompromiso.class);
        ArgumentCaptor<MotivoAnulacion> captorMotivo =
                ArgumentCaptor.forClass(MotivoAnulacion.class);

        verify(estados, times(5)).save(captorEstado.capture());
        verify(motivos).save(captorMotivo.capture());

        assertEquals(
                List.of("PENDIENTE", "VENCIDO", "PAGADO", "EN_REVISION", "ANULADO"),
                captorEstado.getAllValues()
                        .stream()
                        .map(EstadoCompromiso::getNombre)
                        .toList()
        );

        assertEquals("Otro", captorMotivo.getValue().getNombre());
    }

    @Test
    void runCatalogoCompletoNoGuardaNada() {
        when(estados.findByNombre(anyString()))
                .thenReturn(Optional.of(new EstadoCompromiso()));
        when(motivos.findByNombre(anyString()))
                .thenReturn(Optional.of(new MotivoAnulacion()));

        seeder.run();

        verify(estados, never()).save(any(EstadoCompromiso.class));
        verify(motivos, never()).save(any(MotivoAnulacion.class));
    }

    @Test
    void runCatalogoParcialGuardaSoloFaltantes() {
        when(estados.findByNombre("PENDIENTE"))
                .thenReturn(Optional.of(new EstadoCompromiso()));
        when(estados.findByNombre("VENCIDO"))
                .thenReturn(Optional.empty());
        when(estados.findByNombre("PAGADO"))
                .thenReturn(Optional.empty());
        when(estados.findByNombre("EN_REVISION"))
                .thenReturn(Optional.empty());
        when(estados.findByNombre("ANULADO"))
                .thenReturn(Optional.of(new EstadoCompromiso()));

        when(motivos.findByNombre("Otro"))
                .thenReturn(Optional.empty());

        seeder.run();

        ArgumentCaptor<EstadoCompromiso> captorEstado =
                ArgumentCaptor.forClass(EstadoCompromiso.class);
        ArgumentCaptor<MotivoAnulacion> captorMotivo =
                ArgumentCaptor.forClass(MotivoAnulacion.class);

        verify(estados, times(3)).save(captorEstado.capture());
        verify(motivos).save(captorMotivo.capture());

        assertEquals(
                List.of("VENCIDO", "PAGADO", "EN_REVISION"),
                captorEstado.getAllValues()
                        .stream()
                        .map(EstadoCompromiso::getNombre)
                        .toList()
        );

        assertEquals("Otro", captorMotivo.getValue().getNombre());
    }

    @Test
    void runConMotivoYaExistenteNoGuardaMotivo() {
        when(estados.findByNombre(anyString()))
                .thenReturn(Optional.of(new EstadoCompromiso()));
        when(motivos.findByNombre("Otro"))
                .thenReturn(Optional.of(new MotivoAnulacion()));

        seeder.run();

        verify(estados, never()).save(any(EstadoCompromiso.class));
        verify(motivos, never()).save(any(MotivoAnulacion.class));
    }

    @Test
    void runIgnoraLosArgumentosRecibidos() {
        when(estados.findByNombre(anyString()))
                .thenReturn(Optional.of(new EstadoCompromiso()));
        when(motivos.findByNombre(anyString()))
                .thenReturn(Optional.of(new MotivoAnulacion()));

        seeder.run("argumento1", "argumento2");

        verify(estados, never()).save(any(EstadoCompromiso.class));
        verify(motivos, never()).save(any(MotivoAnulacion.class));
    }
}
