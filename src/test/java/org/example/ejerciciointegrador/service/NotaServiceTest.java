package org.example.ejerciciointegrador.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Pruebas de las validaciones de {@link NotaService}, que se hacen antes de
 * abrir ninguna transacción.
 */
class NotaServiceTest {

    private final NotaService servicio = new NotaService(null, null, null);

    @Test
    void crearRechazaTextoNulo() {
        assertThrows(IllegalArgumentException.class, () -> servicio.crear(1L, null));
    }

    @Test
    void crearRechazaTextoEnBlanco() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> servicio.crear(1L, "   "));
        assertTrue(e.getMessage().contains("vacío"));
    }

    @Test
    void editarRechazaTextoEnBlanco() {
        assertThrows(IllegalArgumentException.class, () -> servicio.editar(1L, ""));
    }
}
