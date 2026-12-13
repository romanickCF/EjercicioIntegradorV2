package org.example.ejerciciointegrador.service;

import org.example.ejerciciointegrador.models.Empresa;
import org.example.ejerciciointegrador.models.Oferta;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Pruebas de las validaciones de {@link OfertaService}. Se ejecutan antes de
 * abrir ninguna transacción, así que no hace falta base de datos.
 */
class OfertaServiceTest {

    private final OfertaService servicio = new OfertaService(null, null, null);

    /** Oferta correcta; cada test rompe solo el campo que quiere probar. */
    private static Oferta valida() {
        Empresa empresa = new Empresa();
        empresa.setId(1L);
        Oferta oferta = new Oferta();
        oferta.setTitulo("Desarrollador Java");
        oferta.setEmpresa(empresa);
        oferta.setEstado("pendiente");
        oferta.setFechaPostulacion(LocalDate.of(2026, 10, 26));
        return oferta;
    }

    private String mensajeAlGuardar(Oferta oferta) {
        return assertThrows(IllegalArgumentException.class, () -> servicio.guardar(oferta)).getMessage();
    }

    @Test
    void rechazaOfertaNula() {
        assertTrue(mensajeAlGuardar(null).contains("obligatoria"));
    }

    @Test
    void rechazaTituloEnBlanco() {
        Oferta oferta = valida();
        oferta.setTitulo("   ");
        assertTrue(mensajeAlGuardar(oferta).contains("título"));
    }

    @Test
    void rechazaEmpresaSinSeleccionar() {
        Oferta oferta = valida();
        oferta.setEmpresa(null);
        assertTrue(mensajeAlGuardar(oferta).contains("empresa"));
    }

    @Test
    void rechazaEmpresaSinId() {
        Oferta oferta = valida();
        oferta.setEmpresa(new Empresa());
        assertTrue(mensajeAlGuardar(oferta).contains("empresa"));
    }

    @Test
    void rechazaEstadoNoValido() {
        Oferta oferta = valida();
        oferta.setEstado("contratado");
        assertTrue(mensajeAlGuardar(oferta).contains("estado"));
    }

    @Test
    void rechazaFechaNula() {
        Oferta oferta = valida();
        oferta.setFechaPostulacion(null);
        assertTrue(mensajeAlGuardar(oferta).contains("fecha"));
    }

    @Test
    void rechazaSalarioNegativo() {
        Oferta oferta = valida();
        oferta.setSalario(new BigDecimal("-1"));
        assertTrue(mensajeAlGuardar(oferta).contains("salario"));
    }
}
