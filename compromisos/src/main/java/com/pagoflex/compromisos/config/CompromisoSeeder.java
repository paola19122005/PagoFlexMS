package com.pagoflex.compromisos.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Carga los 33 compromisos de AppDatabase.kt conservando IDs y folios.
 * Usa SQL nativo porque con IDENTITY JPA ignoraria el ID indicado.
 */
@Component
public class CompromisoSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(CompromisoSeeder.class);
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd-MM-uuuu");

    private final JdbcTemplate jdbc;
    private final Map<String, Integer> estados = new HashMap<>();
    private final LocalDateTime ahora = LocalDateTime.now();

    public CompromisoSeeder(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public void run(String... args) {
        Integer total = jdbc.queryForObject("SELECT COUNT(*) FROM compromiso", Integer.class);
        if (total != null && total > 0) {
            log.info("Tabla compromiso con datos; no se ejecuta la carga inicial");
            return;
        }
        for (String nombre : List.of("PENDIENTE", "VENCIDO", "PAGADO", "EN_REVISION", "ANULADO")) {
            estados.put(nombre, idEstado(nombre));
        }
        LocalDate hoy = LocalDate.now();

        // Datos base
        c(101, "CP-2026-0101", 1, 1008, "Arriendo departamento octubre", 10, 12, 520000, f("10-10-2026"), "PENDIENTE", 0);
        c(102, "CP-2026-0102", 1, 1006, "Cuota social octubre", 10, 12, 15000, f("05-10-2026"), "VENCIDO", 2000);
        c(103, "CP-2026-0103", 1, 1005, "Aporte mensual octubre", null, null, 10000, f("15-10-2026"), "PENDIENTE", 0);
        c(104, "CP-2026-0104", 1, 1003, "Crédito de consumo", 7, 24, 86400, f("25-09-2026"), "PAGADO", 0);
        c(105, "CP-2026-0105", 1, 1003, "Crédito de consumo", 8, 24, 86400, f("25-10-2026"), "PENDIENTE", 0);
        c(106, "CP-2026-0106", 2, 1001, "Cuota pie departamento", 14, 36, 310000, f("30-09-2026"), "VENCIDO", 8500);
        c(107, "CP-2026-0107", 2, 1001, "Cuota pie departamento", 15, 36, 310000, f("30-10-2026"), "PENDIENTE", 0);
        c(108, "CP-2026-0108", 3, 1004, "Seguro de hogar octubre", 10, 12, 18900, f("01-10-2026"), "PAGADO", 0);
        c(109, "CP-2026-0109", 4, 1007, "Arancel octubre", 8, 10, 142000, f("05-10-2026"), "EN_REVISION", 0);
        c(110, "CP-2026-0110", 5, 1002, "Mensualidad octubre", 8, 10, 185000, f("10-10-2026"), "PENDIENTE", 0);
        c(111, "CP-2026-0111", 6, 1003, "Crédito de consumo", 19, 36, 54200, f("20-09-2026"), "ANULADO", 0);
        c(112, "CP-2026-0112", 7, 1006, "Cuota social octubre", 10, 12, 15000, f("05-10-2026"), "PAGADO", 0);
        c(89, "CP-2026-0089", 1, 1008, "Arriendo departamento septiembre", 9, 12, 520000, f("10-09-2026"), "PAGADO", 0);
        c(90, "CP-2026-0090", 1, 1006, "Cuota social septiembre", 9, 12, 15000, f("05-09-2026"), "PAGADO", 2000);
        c(91, "CP-2026-0091", 1, 1005, "Aporte mensual septiembre", null, null, 10000, f("15-09-2026"), "PAGADO", 0);
        c(98, "CP-2026-0098", 5, 1002, "Mensualidad septiembre", null, null, 185000, f("10-09-2026"), "PAGADO", 0);
        c(72, "CP-2026-0072", 2, 1001, "Cuota pie departamento", 13, 36, 310000, f("02-09-2026"), "PAGADO", 8500);

        // Datos extendidos
        c(120, "CP-2026-0120", 1, 1009, "Crédito de consumo", 6, 18, 98000, f("28-11-2026"), "PENDIENTE", 0);
        c(121, "CP-2026-0121", 2, 1009, "Crédito de consumo", 9, 12, 64000, f("05-12-2026"), "PENDIENTE", 0);
        c(122, "CP-2026-0122", 3, 1010, "Crédito personal", 2, 10, 125000, f("30-11-2026"), "PENDIENTE", 0);
        c(123, "CP-2026-0123", 4, 1010, "Crédito personal", 4, 8, 78000, f("20-10-2026"), "VENCIDO", 6000);
        c(124, "CP-2026-0124", 7, 1011, "Compra en cuotas", 3, 6, 45990, f("10-12-2026"), "PENDIENTE", 0);
        c(125, "CP-2026-0125", 8, 1011, "Compra en cuotas", 5, 6, 45990, f("15-10-2026"), "EN_REVISION", 0);
        c(126, "CP-2026-0126", 5, 1009, "Crédito de consumo", 2, 12, 55000, f("01-10-2026"), "PAGADO", 0);

        // Usuario de prueba (901): fechas relativas a hoy
        c(9201, "CP-2026-0201", 901, 1009, "Crédito de consumo", 4, 18, 98000, hoy.plusDays(5), "PENDIENTE", 0);
        c(9202, "CP-2026-0202", 901, 1010, "Crédito personal", 5, 12, 64000, hoy.minusDays(4), "VENCIDO", 6000);
        c(9203, "CP-2026-0203", 901, 1011, "Compra en cuotas", 2, 6, 45990, hoy.plusDays(12), "PENDIENTE", 0);
        c(9204, "CP-2026-0204", 901, 1009, "Crédito de consumo", 3, 18, 98000, hoy.minusDays(35), "PAGADO", 0);

        // Usuario demo (9): fechas relativas a hoy
        c(9000, "CP-DEMO-001", 9, 1003, "Compromiso próximo a vencer en 3 días", 1, 12, 50000, hoy.plusDays(3), "PENDIENTE", 0);
        c(9001, "CP-DEMO-002", 9, 1003, "Compromiso próximo a vencer en 7 días", 1, 12, 60000, hoy.plusDays(7), "PENDIENTE", 0);
        c(9002, "CP-DEMO-003", 9, 1003, "Compromiso pendiente a 15 días", 1, 12, 70000, hoy.plusDays(15), "PENDIENTE", 0);
        c(9003, "CP-DEMO-004", 9, 1003, "Compromiso vencido hace 2 días", 1, 12, 80000, hoy.minusDays(2), "VENCIDO", 12000);
        c(9004, "CP-DEMO-005", 9, 1003, "Compromiso pagado", 1, 12, 30000, hoy.minusDays(10), "PAGADO", 0);

        log.info("Carga inicial de compromisos completada (33 compromisos)");
    }

    private LocalDate f(String fecha) {
        return LocalDate.parse(fecha, FMT);
    }

    private int idEstado(String nombre) {
        String sql = "SELECT id_estado_compromiso FROM estado_compromiso WHERE nombre = ?";
        List<Integer> ids = jdbc.queryForList(sql, Integer.class, nombre);
        if (ids.isEmpty()) {
            jdbc.update("INSERT INTO estado_compromiso (nombre) VALUES (?)", nombre);
            ids = jdbc.queryForList(sql, Integer.class, nombre);
        }
        return ids.get(0);
    }

    private void c(int id, String folio, int usuario, int empresa, String concepto,
                   Integer cuota, Integer totalCuotas, int monto, LocalDate vence,
                   String estado, int recargo) {
        jdbc.update("INSERT INTO compromiso (id_compromiso, folio, id_usuario_final, id_empresa, concepto, "
                        + "numero_cuota, total_cuotas, monto, fecha_vencimiento, id_estado_compromiso, "
                        + "recargo_aplicado, fecha_cambio_estado, id_ejecutivo_registro, fecha_registro) "
                        + "VALUES (?,?,?,?,?,?,?,?,?,?,?,?,NULL,?)",
                id, folio, usuario, empresa, concepto, cuota, totalCuotas, monto, vence,
                estados.get(estado), recargo, ahora, ahora);
    }
}