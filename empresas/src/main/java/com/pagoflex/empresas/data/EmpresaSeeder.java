package com.pagoflex.empresas.data;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/**
 * Carga las 11 empresas de AppDatabase.kt conservando sus IDs (1001-1011).
 * Se usa SQL nativo porque con IDENTITY JPA ignoraria el ID indicado.
 */
@Component
public class EmpresaSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(EmpresaSeeder.class);
    private final JdbcTemplate jdbc;

    public EmpresaSeeder(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public void run(String... args) {
        Integer total = jdbc.queryForObject("SELECT COUNT(*) FROM empresas", Integer.class);
        if (total != null && total > 0) {
            log.info("Tabla empresas con datos; no se ejecuta la carga inicial");
            return;
        }

        ins(1001, "EC-01", "Inmobiliaria Altos del Maipo SpA", "Altos del Maipo", "76.845.213-K", "Inmobiliaria", "atencion@altosmaipo.ejemplo", "+56 2 0000 0201", 8500);
        ins(1002, "EC-02", "Corporación Educacional Bosque Nativo", "Colegio Bosque Nativo", "65.132.874-8", "Educación escolar", "pagos@bosquenativo.ejemplo", "+56 2 0000 0202", 5000);
        ins(1003, "EC-03", "Crédito Andino S.A.", "Crédito Andino", "96.571.438-3", "Crédito de consumo", "clientes@creditoandino.ejemplo", "+56 2 0000 0203", 12000);
        ins(1004, "EC-04", "Seguros Horizonte Sur S.A.", "Horizonte Sur", "96.814.205-4", "Seguros", "contacto@horizontesur.ejemplo", "+56 2 0000 0204", 3000);
        ins(1005, "EC-05", "Fundación Manos Abiertas", "Manos Abiertas", "65.247.190-0", "ONG", "socios@manosabiertas.ejemplo", "+56 2 0000 0205", 0);
        ins(1006, "EC-06", "Club Deportivo Los Halcones", "Club Los Halcones", "65.398.412-K", "Club deportivo", "tesoreria@loshalcones.ejemplo", "+56 2 0000 0206", 2000);
        ins(1007, "EC-07", "Instituto Técnico Cordillera SpA", "Instituto Cordillera", "77.214.583-7", "Educación superior", "finanzas@itcordillera.ejemplo", "+56 2 0000 0207", 6000);
        ins(1008, "EC-08", "Arriendos Plaza Oriente Ltda.", "Plaza Oriente", "76.432.871-K", "Administración de arriendos", "cobranza@plazaoriente.ejemplo", "+56 2 0000 0208", 7500);
        ins(1009, "EC-09", "Banco del Sur S.A.", "Banco del Sur", "97.123.456-7", "Banca", "clientes@bancodelsur.ejemplo", "+56 2 0000 0209", 9000);
        ins(1010, "EC-10", "Financiera Sol SpA", "Financiera Sol", "77.654.321-K", "Crédito de consumo", "contacto@financierasol.ejemplo", "+56 2 0000 0210", 6000);
        ins(1011, "EC-11", "Retail Norte S.A.", "Retail Norte", "96.876.543-2", "Retail", "pagos@retailnorte.ejemplo", "+56 2 0000 0211", 4000);

        log.info("Carga inicial de empresas completada (11 empresas)");
    }

    private void ins(long id, String codigo, String razonSocial, String nombreFantasia, String rut,
                     String rubro, String email, String telefono, int recargo) {
        jdbc.update("INSERT INTO empresas (id, codigo, razon_social, nombre_fantasia, rut, rubro, email, telefono, recargo) "
                        + "VALUES (?,?,?,?,?,?,?,?,?)",
                id, codigo, razonSocial, nombreFantasia, rut, rubro, email, telefono, recargo);
    }
}