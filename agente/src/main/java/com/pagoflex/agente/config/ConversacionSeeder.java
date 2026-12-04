package com.pagoflex.agente.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** Carga las 10 conversaciones de AppDatabase.kt con su mensaje inicial. */
@Component
public class ConversacionSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(ConversacionSeeder.class);
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd-MM-uuuu HH:mm");

    private final JdbcTemplate jdbc;

    public ConversacionSeeder(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public void run(String... args) {
        Integer total = jdbc.queryForObject("SELECT COUNT(*) FROM conversaciones", Integer.class);
        if (total != null && total > 0) {
            log.info("Tabla conversaciones con datos; no se ejecuta la carga inicial");
            return;
        }
        String ahora = LocalDateTime.now().format(FMT);

        conv(1, 1, ahora, "Realicé un pago ayer y todavía no aparece reflejado en mis compromisos.");
        conv(2, 2, ahora, "No puedo visualizar mis compromisos de pago en la aplicación.");
        conv(3, 5, ahora, "¿Cómo puedo descargar el comprobante de uno de mis pagos?");
        conv(4, 3, ahora, "Quisiera saber si mi pago fue registrado correctamente.");
        conv(5, 4, ahora, "Necesito información sobre mi cuota pendiente.");
        conv(6, 6, ahora, "Tengo dudas sobre el monto pendiente.");
        conv(7, 7, ahora, "¿Podrían revisar mi compromiso vencido?");
        conv(8, 8, ahora, "Quisiera consultar el estado de mi cuenta.");
        conv(9, 9, ahora, "Hola, necesito ayuda con mi compromiso pendiente.");
        conv(10, 901, ahora, "Hola, necesito ayuda con mi cuota de Banco del Sur.");

        log.info("Carga inicial de conversaciones completada (10 conversaciones)");
    }

    private void conv(long id, long usuario, String fecha, String mensaje) {
        jdbc.update("INSERT INTO conversaciones (id, id_usuario, fecha_creacion, estado) VALUES (?,?,?,?)",
                id, usuario, fecha, "PENDIENTE");
        jdbc.update("INSERT INTO mensajes (id_conversacion, id_remitente, rol_remitente, contenido, fecha_hora) "
                        + "VALUES (?,?,?,?,?)",
                id, usuario, "USUARIO", mensaje, fecha);
    }
}