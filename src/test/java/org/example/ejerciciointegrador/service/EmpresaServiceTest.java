package org.example.ejerciciointegrador.service;

import org.example.ejerciciointegrador.models.Empresa;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Pruebas de la validación de {@link EmpresaService}, que se hace antes de
 * abrir ninguna transacción.
 */
class EmpresaServiceTest {

    private final EmpresaService servicio = new EmpresaService(null, null);

    @Test
    void rechazaEmpresaNula() {
        assertThrows(IllegalArgumentException.class, () -> servicio.guardar(null));
    }

    @Test
    void rechazaNombreEnBlanco() {
        Empresa empresa = new Empresa();
        empresa.setNombre("  ");

        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> servicio.guardar(empresa));
        assertTrue(e.getMessage().contains("nombre"));
    }
}
