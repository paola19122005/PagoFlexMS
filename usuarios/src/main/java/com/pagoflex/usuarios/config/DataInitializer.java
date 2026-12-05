package com.pagoflex.usuarios.config;

import com.pagoflex.usuarios.entity.PreguntasSeguridad;
import com.pagoflex.usuarios.security.PasswordHasher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/**
 * Carga los 27 usuarios de AppDatabase.kt conservando sus IDs
 * (1-9, 101-105, 201-210, 901-903). Contraseña de todos: PagoFlex123!
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);
    private static final String PASSWORD_DEFAULT = "PagoFlex123!";

    private final JdbcTemplate jdbc;
    private final PasswordHasher passwordHasher;
    private String salt;
    private String hash;

    public DataInitializer(JdbcTemplate jdbc, PasswordHasher passwordHasher) {
        this.jdbc = jdbc;
        this.passwordHasher = passwordHasher;
    }

    @Override
    public void run(String... args) {
        Integer total = jdbc.queryForObject("SELECT COUNT(*) FROM usuarios", Integer.class);
        if (total != null && total > 0) {
            log.info("Tabla usuarios con datos; no se ejecuta la carga inicial");
            return;
        }
        salt = passwordHasher.generarSalt();
        hash = passwordHasher.hash(PASSWORD_DEFAULT, salt);

        // Usuarios finales (agenteAsignadoId segun Room)
        usuario(1, "UF-01", "Camila Andrea Rojas Peña", "15.834.207-3", "crojas@correo.ejemplo", "+56 9 5555 0101", "Maipú", "14-03-2023", 3, true, 101L);
        usuario(2, "UF-02", "Luis Alberto Muñoz Tapia", "12.476.318-5", "lmunoz@correo.ejemplo", "+56 9 5555 0102", "Puente Alto", "02-11-2023", 1, true, 101L);
        usuario(3, "UF-03", "Rosa Elena Contreras Díaz", "6.893.541-5", "rcontreras@correo.ejemplo", "+56 9 5555 0103", "San Miguel", "20-06-2024", 5, true, 102L);
        usuario(4, "UF-04", "Matías Ignacio Soto Vergara", "21.045.873-5", "msoto@correo.ejemplo", "+56 9 5555 0104", "La Florida", "07-03-2025", 3, false, 102L);
        usuario(5, "UF-05", "Fernanda Paz Godoy Lagos", "17.562.904-1", "fgodoy@correo.ejemplo", "+56 9 5555 0105", "Ñuñoa", "15-01-2024", 3, true, 103L);
        usuario(6, "UF-06", "Héctor Manuel Pizarro Campos", "10.318.265-4", "hpizarro@correo.ejemplo", "+56 9 5555 0106", "Quilicura", "28-08-2023", 3, true, 103L);
        usuario(7, "UF-07", "Javiera Constanza Reyes Molina", "19.287.430-0", "jreyes@correo.ejemplo", "+56 9 5555 0107", "San Bernardo", "03-05-2025", 1, true, 104L);
        usuario(8, "UF-08", "Benjamín Esteban Araya Fuentes", "18.704.396-4", "baraya@correo.ejemplo", "+56 9 5555 0108", "Estación Central", "11-09-2026", 3, true, 104L);
        usuario(9, "UF-09", "Valentina Isabel Herrera Soto", "20.123.456-7", "valentina.herrera@correo.ejemplo", "+56 9 5555 0190", "Santiago", "10-01-2026", 3, true, 105L);

        // Agentes (103 esta deshabilitado en Room)
        agente(101, "AG-01", "Andrés Felipe Lagos Meza", "16.248.317-K", "alagos@pagoflex.ejemplo", "+56 9 5555 0201", "Santiago", "Soporte", "Agente de soporte", true, "12-01-2023");
        agente(102, "AG-02", "Daniela Sofía Ortiz Bravo", "18.352.091-1", "dortiz@pagoflex.ejemplo", "+56 9 5555 0202", "Maipú", "Soporte", "Agente de soporte", true, "05-04-2023");
        agente(103, "AG-03", "Ricardo José Salinas Cáceres", "13.907.264-2", "rsalinas@pagoflex.ejemplo", "+56 9 5555 0203", "Puente Alto", "Soporte", "Agente de soporte", false, "18-08-2023");
        agente(104, "AG-04", "Valentina Ignacia Paredes Silva", "17.781.435-0", "vparedes@pagoflex.ejemplo", "+56 9 5555 0204", "Ñuñoa", "Comercial", "Agente comercial", true, "22-01-2024");
        agente(105, "AG-05", "Tomás Alejandro Vidal Rojas", "19.564.028-9", "tvidal@pagoflex.ejemplo", "+56 9 5555 0205", "La Florida", "Comercial", "Agente comercial", true, "09-06-2024");

        // Ejecutivos
        ejecutivo(201, "EJ-01", "Paula Andrea Saavedra Núñez", "14.629.853-2", "psaavedra@altosmaipo.ejemplo", "+56 9 0000 0401", "San José de Maipo", 1001, "Cobranza", "Ejecutiva de cobranza", "10-03-2023", "Altos del Maipo");
        ejecutivo(202, "EJ-02", "Marco Antonio Fuentes Riquelme", "11.853.720-3", "mfuentes@bosquenativo.ejemplo", "+56 9 0000 0402", "Providencia", 1002, "Finanzas", "Encargado de finanzas", "15-05-2023", "Bosque Nativo");
        ejecutivo(203, "EJ-03", "Claudia Beatriz Henríquez Soto", "15.370.946-7", "chenriquez@creditoandino.ejemplo", "+56 9 0000 0403", "Las Condes", 1003, "Cobranza", "Jefa de cobranza", "20-07-2023", "Crédito Andino");
        ejecutivo(204, "EJ-04", "Felipe Ignacio Morales Tapia", "17.095.482-3", "fmorales@creditoandino.ejemplo", "+56 9 0000 0404", "Vitacura", 1003, "Cobranza", "Ejecutivo de cobranza", "12-09-2023", "Crédito Andino");
        ejecutivo(205, "EJ-05", "Gloria Inés Carrasco Vega", "9.846.217-1", "gcarrasco@loshalcones.ejemplo", "+56 9 0000 0405", "La Reina", 1006, "Finanzas", "Tesorera", "03-02-2024", "Los Halcones");
        ejecutivo(206, "EJ-06", "Sebastián Andrés Núñez Olivares", "18.930.571-0", "snunez@itcordillera.ejemplo", "+56 9 0000 0406", "Peñalolén", 1007, "Finanzas", "Analista de finanzas", "18-04-2024", "IT Cordillera");
        ejecutivo(207, "EJ-07", "Mónica Patricia Leiva Castro", "12.584.396-4", "mleiva@plazaoriente.ejemplo", "+56 9 0000 0407", "La Florida", 1008, "Cobranza", "Administradora de cobranza", "25-06-2024", "Plaza Oriente");
        ejecutivo(208, "EJ-08", "Javiera Paz Fuentealba Ruiz", "16.904.285-3", "jfuentealba@bancodelsur.ejemplo", "+56 9 6000 0208", "Las Condes", 1009, "Cobranza", "Ejecutiva de cobranza", "08-01-2024", "Banco del Sur");
        ejecutivo(209, "EJ-09", "Rodrigo Andrés Salas Mena", "14.287.650-1", "rsalas@financierasol.ejemplo", "+56 9 6000 0209", "Santiago", 1010, "Finanzas", "Analista de crédito", "19-03-2024", "Financiera Sol");
        ejecutivo(210, "EJ-10", "Carolina Andrea Poblete Rivas", "18.650.294-6", "cpoblete@retailnorte.ejemplo", "+56 9 6000 0210", "Maipú", 1011, "Cobranza", "Encargada de cobranza", "02-06-2024", "Retail Norte");

        // Cuentas de prueba
        insertar(901, "TEST-USUARIO", "Usuario Prueba", "11.111.111-1", "usuario.prueba@pagoflex.cl", "USUARIO",
                "+56 9 6000 0001", "Santiago", null, null, null, true, "01-01-2024", 3, true, null, 903L);
        ejecutivo(902, "TEST-EJECUTIVO", "Ejecutivo Prueba", "12.222.222-2", "ejecutivo.prueba@pagoflex.cl", "+56 9 6000 0002", "Las Condes", 1009, "Cobranza", "Ejecutivo de cobranza", "01-01-2024", "Banco del Sur");
        agente(903, "TEST-AGENTE", "Agente Prueba", "13.333.333-3", "agente.prueba@pagoflex.cl", "+56 9 6000 0003", "Providencia", "Soporte", "Agente de soporte", true, "01-01-2024");

        log.info("Carga inicial de usuarios completada (27 cuentas)");
    }

    private void usuario(long id, String codigo, String nombre, String rut, String email, String tel,
                         String comuna, String fecha, int avisosDias, boolean avisosActivos, Long agenteId) {
        insertar(id, codigo, nombre, rut, email, "USUARIO", tel, comuna, null, null, null,
                true, fecha, avisosDias, avisosActivos, null, agenteId);
    }

    private void agente(long id, String codigo, String nombre, String rut, String email, String tel,
                        String comuna, String area, String cargo, boolean activo, String fecha) {
        insertar(id, codigo, nombre, rut, email, "AGENTE", tel, comuna, null, area, cargo,
                activo, fecha, 3, true, null, null);
    }

    private void ejecutivo(long id, String codigo, String nombre, String rut, String email, String tel,
                           String comuna, long empresaId, String area, String cargo, String fecha, String empresa) {
        insertar(id, codigo, nombre, rut, email, "EJECUTIVO", tel, comuna, empresaId, area, cargo,
                true, fecha, 3, true, empresa, null);
    }

    private void insertar(long id, String codigo, String nombre, String rut, String email, String rol,
                          String telefono, String comuna, Long empresaId, String area, String cargo,
                          boolean activo, String fecha, int avisosDias, boolean avisosActivos,
                          String empresa, Long agenteAsignadoId) {
        jdbc.update("INSERT INTO usuarios (id, codigo, nombre, rut, email, password_hash, salt, rol, telefono, comuna, "
                        + "empresa_id, area, cargo, activo, fecha_incorporacion, avisos_dias, avisos_activos, empresa, "
                        + "agente_asignado_id, foto_uri, pregunta_seguridad, respuesta_seguridad) "
                        + "VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,NULL,?,?)",
                id, codigo, nombre, rut, email, hash, salt, rol, telefono, comuna,
                empresaId, area, cargo, activo, fecha, avisosDias, avisosActivos, empresa,
                agenteAsignadoId, PreguntasSeguridad.PREGUNTA_.DEFAULT, PreguntasSeguridad.RESPUESTA_DEFAULT);
    }
}