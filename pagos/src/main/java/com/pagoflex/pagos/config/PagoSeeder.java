package com.pagoflex.pagos.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/**
 * Carga los 11 pagos de AppDatabase.kt conservando sus IDs.
 * Usuario y empresa se toman del compromiso pagado.
 */
@Component
public class PagoSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(PagoSeeder.class);
    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd-MM-uuuu");
    private static final DateTimeFormatter FECHA_HORA = DateTimeFormatter.ofPattern("dd-MM-uuuu HH:mm");
    private static final String METODO = "Pago simulado";

    private final JdbcTemplate jdbc;

    public PagoSeeder(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public void run(String... args) {
        Integer total = jdbc.queryForObject("SELECT COUNT(*) FROM pagos", Integer.class);
        if (total != null && total > 0) {
            log.info("Tabla pagos con datos; no se ejecuta la carga inicial");
            return;
        }
        LocalDate hoy = LocalDate.now();

        // id, comprobante, usuario, compromiso, empresa, fecha y hora, monto, cuota, vencimiento, canal
        p(398, "CPR-000398", 1, 89, 1008, dt("09-09-2026 13:05"), 520000, 9, d("10-09-2026"), "Portal de pagos");
        p(402, "CPR-000402", 1, 90, 1006, dt("07-09-2026 18:40"), 17000, 9, d("05-09-2026"), "Portal de pagos");
        p(405, "CPR-000405", 1, 91, 1005, dt("15-09-2026 08:22"), 10000, null, d("15-09-2026"), "Agente conversacional");
        p(451, "CPR-000451", 1, 104, 1003, dt("24-09-2026 10:42"), 86400, 7, d("25-09-2026"), "Portal de pagos");
        p(452, "CPR-000452", 3, 108, 1004, dt("30-09-2026 19:05"), 18900, 10, d("01-10-2026"), "Agente conversacional");
        p(453, "CPR-000453", 7, 112, 1006, dt("04-10-2026 08:15"), 15000, 10, d("05-10-2026"), "App");
        p(447, "CPR-000447", 5, 98, 1002, dt("10-09-2026 22:31"), 185000, null, d("10-09-2026"), "Portal de pagos");
        p(377, "CPR-000377", 2, 72, 1001, dt("02-09-2026 21:14"), 318500, 13, d("02-09-2026"), "Agente conversacional");
        p(9202, "CPR-009202", 5, 126, 1009, dt("28-09-2026 12:00"), 55000, 2, d("01-10-2026"), "Portal de pagos");
        p(9201, "CPR-009201", 901, 9204, 1009, hoy.minusDays(35).atTime(10, 30), 98000, 3, hoy.minusDays(35), "App");
        p(9001, "CPR-DEMO-001", 9, 9004, 1003, hoy.minusDays(10).atTime(LocalTime.of(10, 0)), 30000, 1, hoy.minusDays(10), "App");

        log.info("Carga inicial de pagos completada (11 pagos)");
    }

    private LocalDate d(String fecha) {
        return LocalDate.parse(fecha, FECHA);
    }

    private LocalDateTime dt(String fechaHora) {
        return LocalDateTime.parse(fechaHora, FECHA_HORA);
    }

    private void p(long id, String comprobante, long usuario, long compromiso, long empresa,
                   LocalDateTime fechaPago, int monto, Integer cuota, LocalDate vencimiento, String canal) {
        String folioUnico = "PF-SEED-" + comprobante.replace("CPR-", "");
        jdbc.update("INSERT INTO pagos (id, folio_unico, numero_comprobante, id_usuario, id_compromiso, id_empresa, "
                        + "monto_pagado, cuota_pagada, metodo_pago, fecha_pago, fecha_vencimiento_cuota, canal, foto_uri) "
                        + "VALUES (?,?,?,?,?,?,?,?,?,?,?,?,NULL)",
                id, folioUnico, comprobante, usuario, compromiso, empresa,
                monto, cuota, METODO, fechaPago, vencimiento, canal);
    }
}