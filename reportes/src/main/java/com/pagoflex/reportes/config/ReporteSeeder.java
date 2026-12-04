package com.pagoflex.reportes.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/** Carga los 7 reportes de AppDatabase.kt conservando sus IDs, cada uno con su primer mensaje. */
@Component
public class ReporteSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(ReporteSeeder.class);
    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd-MM-uuuu");

    private final JdbcTemplate jdbc;

    public ReporteSeeder(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public void run(String... args) {
        Integer total = jdbc.queryForObject("SELECT COUNT(*) FROM reportes", Integer.class);
        if (total != null && total > 0) {
            log.info("Tabla reportes con datos; no se ejecuta la carga inicial");
            return;
        }

        r(5, "Otro", "CP-2026-0064", "El concepto dice \"agosto\" y es la cuota de julio.", "28-07-2026", 1);
        r(7, "No reconozco este cobro", "CP-2026-0081", "Me aparece una matrícula que ya pagué en marzo.", "02-09-2026", 5);
        r(9, "El monto no corresponde", "CP-2026-0111", "Repacté el crédito y me siguen cobrando la cuota antigua.", "18-09-2026", 6);
        r(10, "No reconozco este cobro", "CP-2026-0095", "Me llegó un cobro de un club al que no pertenezco.", "30-09-2026", 8);
        r(11, "Ya pagué por otro medio", "CP-2026-0109", "Pagué por transferencia directa al instituto el 03-10.", "03-10-2026", 4);
        r(12, "El monto no corresponde", "CP-2026-0106", "No sé por qué me cobran $318.500.", "05-10-2026", 2);
        r(13, "El monto no corresponde", "CP-2026-0202",
                "La cuota de Financiera Sol muestra un recargo que no reconozco.",
                LocalDate.now().minusDays(1).format(FECHA), 901);

        log.info("Carga inicial de reportes completada (7 reportes)");
    }

    private void r(long id, String tipo, String compromiso, String descripcion, String fecha, long usuario) {
        jdbc.update("INSERT INTO reportes (id, tipo, compromiso, descripcion, fecha, id_usuario, estado) "
                        + "VALUES (?,?,?,?,?,?,?)",
                id, tipo, compromiso, descripcion, fecha, usuario, "PENDIENTE");
        jdbc.update("INSERT INTO reporte_mensajes (id_reporte, id_remitente, rol_remitente, contenido, fecha_hora) "
                        + "VALUES (?,?,?,?,?)",
                id, usuario, "USUARIO", descripcion, fecha);
    }
}