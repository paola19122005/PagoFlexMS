package com.pagoflex.compromisos.config;

import com.pagoflex.compromisos.entity.EstadoCompromiso;
import com.pagoflex.compromisos.entity.MotivoAnulacion;
import com.pagoflex.compromisos.repository.EstadoCompromisoRepository;
import com.pagoflex.compromisos.repository.MotivoAnulacionRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class CatalogoSeeder implements CommandLineRunner {

    private final EstadoCompromisoRepository estados;
    private final MotivoAnulacionRepository motivos;

    public CatalogoSeeder(EstadoCompromisoRepository estados, MotivoAnulacionRepository motivos) {
        this.estados = estados;
        this.motivos = motivos;
    }

    @Override
    public void run(String... args) {
        // Mismos nombres que el enum EstadoCompromiso de Android.
        for (String nombre : List.of("PENDIENTE", "VENCIDO", "PAGADO", "EN_REVISION", "ANULADO")) {
            if (estados.findByNombre(nombre).isEmpty()) {
                EstadoCompromiso e = new EstadoCompromiso();
                e.setNombre(nombre);
                estados.save(e);
            }
        }
        // "Otro" es obligatorio: CompromisoAnulacionService lo usa como respaldo.
        for (String nombre : List.of("Otro")) {
            if (motivos.findByNombre(nombre).isEmpty()) {
                MotivoAnulacion m = new MotivoAnulacion();
                m.setNombre(nombre);
                motivos.save(m);
            }
        }
    }
}