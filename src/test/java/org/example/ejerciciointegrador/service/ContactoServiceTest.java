package org.example.ejerciciointegrador.service;

import org.example.ejerciciointegrador.models.Contacto;
import org.example.ejerciciointegrador.models.Empresa;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Pruebas de las validaciones de {@link ContactoService}, que se hacen antes
 * de abrir ninguna transacción.
 */
class ContactoServiceTest {

    private final ContactoService servicio = new ContactoService(null, null, null);

    /** Contacto correcto; cada test rompe solo el campo que quiere probar. */
    private static Contacto valido() {
        Empresa empresa = new Empresa();
        empresa.setId(1L);
        Contacto contacto = new Contacto();
        contacto.setNombre("Ana Pérez");
        contacto.setEmpresa(empresa);
        return contacto;
    }

    private String mensajeAlGuardar(Contacto contacto) {
        return assertThrows(IllegalArgumentException.class, () -> servicio.guardar(contacto)).getMessage();
    }

    @Test
    void rechazaContactoNulo() {
        assertTrue(mensajeAlGuardar(null).contains("nombre"));
    }

    @Test
    void rechazaNombreEnBlanco() {
        Contacto contacto = valido();
        contacto.setNombre(" ");
        assertTrue(mensajeAlGuardar(contacto).contains("nombre"));
    }

    @Test
    void rechazaContactoSinEmpresa() {
        Contacto contacto = valido();
        contacto.setEmpresa(null);
        assertTrue(mensajeAlGuardar(contacto).contains("empresa"));
    }

    @Test
    void rechazaEmailSinFormatoValido() {
        Contacto contacto = valido();
        contacto.setEmail("ana@sinpunto");
        assertTrue(mensajeAlGuardar(contacto).contains("email"));
    }
}
