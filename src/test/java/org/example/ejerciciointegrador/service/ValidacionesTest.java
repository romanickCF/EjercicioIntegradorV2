package org.example.ejerciciointegrador.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ValidacionesTest {

    @Test
    void vacioDetectaNuloYBlanco() {
        assertTrue(Validaciones.vacio(null));
        assertTrue(Validaciones.vacio(""));
        assertTrue(Validaciones.vacio("   "));
        assertFalse(Validaciones.vacio(" a "));
    }

    @Test
    void vacioANullRecortaYConvierteElVacio() {
        assertNull(Validaciones.vacioANull(null));
        assertNull(Validaciones.vacioANull("  "));
        assertEquals("texto", Validaciones.vacioANull("  texto "));
    }
}
