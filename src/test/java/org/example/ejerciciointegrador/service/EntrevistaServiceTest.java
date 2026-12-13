package org.example.ejerciciointegrador.service;

import org.example.ejerciciointegrador.models.Entrevista;
import org.example.ejerciciointegrador.models.Oferta;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Pruebas de las validaciones de {@link EntrevistaService}, que se hacen antes
 * de abrir ninguna transacción.
 */
class EntrevistaServiceTest {

    private final EntrevistaService servicio = new EntrevistaService(null, null, null);

    @Test
    void rechazaEntrevistaNula() {
        assertThrows(IllegalArgumentException.class, () -> servicio.guardar(null));
    }

    @Test
    void rechazaEntrevistaSinFecha() {
        Entrevista entrevista = new Entrevista();
        Oferta oferta = new Oferta();
        oferta.setId(1L);
        entrevista.setOferta(oferta);

        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> servicio.guardar(entrevista));
        assertTrue(e.getMessage().contains("fecha"));
    }

    @Test
    void rechazaEntrevistaSinOferta() {
        Entrevista entrevista = new Entrevista();
        entrevista.setFecha(LocalDateTime.of(2026, 11, 3, 10, 30));

        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> servicio.guardar(entrevista));
        assertTrue(e.getMessage().contains("oferta"));
    }
}
