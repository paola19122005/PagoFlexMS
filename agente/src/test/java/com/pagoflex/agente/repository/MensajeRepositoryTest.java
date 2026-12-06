package com.pagoflex.agente.repository;

import com.pagoflex.agente.entity.Mensaje;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.test.context.TestPropertySource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:mensajes-test;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.database-platform=org.hibernate.dialect.H2Dialect",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
class MensajeRepositoryTest {

    @Autowired
    private MensajeRepository repository;

    @Test
    void guardarMensajeGeneraIdentificador() {
        Mensaje mensaje = crearMensaje(1L, "USUARIO");

        Mensaje guardado = repository.save(mensaje);

        assertNotNull(guardado.getId());
        assertEquals(1L, guardado.getIdConversacion());
        assertEquals("USUARIO", guardado.getRolRemitente());
    }

    @Test
    void buscarPorConversacionDevuelveMensajesOrdenadosPorId() {
        Mensaje primero = repository.save(crearMensaje(1L, "USUARIO"));
        Mensaje segundo = repository.save(crearMensaje(1L, "AGENTE"));
        repository.save(crearMensaje(2L, "USUARIO"));

        List<Mensaje> resultado =
                repository.findByIdConversacionOrderByIdAsc(1L);

        assertEquals(2, resultado.size());
        assertEquals(primero.getId(), resultado.get(0).getId());
        assertEquals(segundo.getId(), resultado.get(1).getId());
    }

    @Test
    void buscarPorConversacionInexistenteDevuelveListaVacia() {
        List<Mensaje> resultado =
                repository.findByIdConversacionOrderByIdAsc(99L);

        assertTrue(resultado.isEmpty());
    }

    @Test
    void existePorConversacionYRolDevuelveTrueCuandoCoincide() {
        repository.save(crearMensaje(1L, "SISTEMA"));

        assertTrue(repository.existsByIdConversacionAndRolRemitente(
                1L, "SISTEMA"));
    }

    @Test
    void existePorConversacionYRolDevuelveFalseCuandoNoCoincide() {
        repository.save(crearMensaje(1L, "USUARIO"));

        assertFalse(repository.existsByIdConversacionAndRolRemitente(
                1L, "SISTEMA"));
    }

    @Test
    void existePorConversacionInexistenteDevuelveFalse() {
        assertFalse(repository.existsByIdConversacionAndRolRemitente(
                99L, "SISTEMA"));
    }

    private Mensaje crearMensaje(Long idConversacion, String rol) {
        Mensaje mensaje = new Mensaje();
        mensaje.setIdConversacion(idConversacion);
        mensaje.setIdRemitente(10L);
        mensaje.setRolRemitente(rol);
        mensaje.setContenido("Mensaje de prueba");
        mensaje.setFechaHora("06-12-2026 10:30");
        return mensaje;
    }
}