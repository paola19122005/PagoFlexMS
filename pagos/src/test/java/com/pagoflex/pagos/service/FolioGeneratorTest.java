
package com.pagoflex.pagos.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class FolioGeneratorTest {

    private FolioGenerator generator;

    @BeforeEach
    void setUp() {
        generator = new FolioGenerator();
    }

    @Test
    void generarFolioUnicoTienePrefijoYFormato() {
        String folio = generator.generarFolioUnico();

        assertNotNull(folio);
        assertTrue(folio.matches("PF-[A-Z0-9]+-[A-Z0-9]{4}"));
    }

    @Test
    void generarNumeroComprobanteTienePrefijoYFormato() {
        String numero = generator.generarNumeroComprobante();

        assertNotNull(numero);
        assertTrue(numero.matches("CPR-[A-Z0-9]+-[A-Z0-9]{4}"));
    }

    @Test
    void generaValoresNoNulosEnInvocacionesConsecutivas() {
        String folio1 = generator.generarFolioUnico();
        String folio2 = generator.generarFolioUnico();

        assertNotNull(folio1);
        assertNotNull(folio2);
        assertFalse(folio1.isBlank());
        assertFalse(folio2.isBlank());
    }

    @Test
    void generarFolioUnicoNoUsaPrefijoDeComprobante() {
        String folio = generator.generarFolioUnico();

        assertTrue(folio.startsWith("PF-"));
        assertFalse(folio.startsWith("CPR-"));
    }

    @Test
    void generarNumeroComprobanteNoUsaPrefijoDePago() {
        String numero = generator.generarNumeroComprobante();

        assertTrue(numero.startsWith("CPR-"));
        assertFalse(numero.startsWith("PF-"));
    }
}
