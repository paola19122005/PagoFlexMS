package com.pagoflex.compromisos.repository;

import com.pagoflex.compromisos.entity.Compromiso;
import com.pagoflex.compromisos.entity.EstadoCompromiso;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface CompromisoRepository extends JpaRepository<Compromiso, Integer> {
    @EntityGraph(attributePaths = {"estado", "anulacion", "anulacion.motivo"})
    Optional<Compromiso> findByFolio(String folio);

    @EntityGraph(attributePaths = {"estado", "anulacion", "anulacion.motivo"})
    List<Compromiso> findByIdUsuarioFinal(Integer idUsuarioFinal);

    @EntityGraph(attributePaths = {"estado", "anulacion", "anulacion.motivo"})
    List<Compromiso> findByIdEmpresa(Integer idEmpresa);

    @EntityGraph(attributePaths = {"estado", "anulacion", "anulacion.motivo"})
    List<Compromiso> findByIdUsuarioFinalAndIdEmpresa(Integer idUsuarioFinal, Integer idEmpresa);

    @EntityGraph(attributePaths = {"estado", "anulacion", "anulacion.motivo"})
    List<Compromiso> findByEstado(EstadoCompromiso estado);

    List<Compromiso> findByEstadoAndFechaVencimientoBefore(EstadoCompromiso estado, LocalDate fecha);

    boolean existsByFolio(String folio);

    Optional<Compromiso> findBySistemaOrigenAndIdInstanciaOrigenAndIdCompromisoOrigen(
            String sistemaOrigen,
            String idInstanciaOrigen,
            Long idCompromisoOrigen
    );

    boolean existsByIdUsuarioFinalAndIdEmpresaAndConceptoAndNumeroCuota(
            Integer idUsuarioFinal,
            Integer idEmpresa,
            String concepto,
            Short numeroCuota
    );
    
    @Override
    @EntityGraph(attributePaths = {"estado", "anulacion", "anulacion.motivo"})
    List<Compromiso> findAll();

    @Override
    @EntityGraph(attributePaths = {"estado", "anulacion", "anulacion.motivo"})
    Optional<Compromiso> findById(Integer id);
}
