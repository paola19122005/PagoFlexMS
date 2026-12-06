package com.pagoflex.agente.repository;

import com.pagoflex.agente.entity.Conversacion;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.test.context.TestPropertySource;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:conversaciones-test;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.database-platform=org.hibernate.dialect.H2Dialect",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
class ConversacionRepositoryTest {

    @Autowired
    private ConversacionRepository repository;

    @Test
    void guardarConversacionGeneraIdentificador() {
        Conversacion conversacion = crearConversacion(10L);

        Conversacion guardada = repository.save(conversacion);

        assertNotNull(guardada.getId());
        assertEquals(10L, guardada.getIdUsuario());
        assertEquals("PENDIENTE", guardada.getEstado());
    }

    @Test
    void buscarPorIdUsuarioDevuelveSusConversaciones() {
        repository.save(crearConversacion(10L));
        repository.save(crearConversacion(10L));
        repository.save(crearConversacion(20L));

        List<Conversacion> resultado = repository.findByIdUsuario(10L);

        assertEquals(2, resultado.size());
        assertTrue(resultado.stream()
                .allMatch(c -> c.getIdUsuario().equals(10L)));
    }

    @Test
    void buscarPorIdUsuarioInexistenteDevuelveListaVacia() {
        repository.save(crearConversacion(10L));

        List<Conversacion> resultado = repository.findByIdUsuario(99L);

        assertTrue(resultado.isEmpty());
    }

    @Test
    void buscarPorIdDevuelveConversacionExistente() {
        Conversacion guardada = repository.save(crearConversacion(10L));

        Optional<Conversacion> resultado =
                repository.findById(guardada.getId());

        assertTrue(resultado.isPresent());
        assertEquals(10L, resultado.get().getIdUsuario());
    }

    @Test
    void eliminarConversacionLaQuitaDelRepositorio() {
        Conversacion guardada = repository.save(crearConversacion(10L));

        repository.deleteById(guardada.getId());

        assertFalse(repository.existsById(guardada.getId()));
    }

    private Conversacion crearConversacion(Long idUsuario) {
        Conversacion conversacion = new Conversacion();
        conversacion.setIdUsuario(idUsuario);
        conversacion.setFechaCreacion("06-12-2026 10:30");
        return conversacion;
    }
}