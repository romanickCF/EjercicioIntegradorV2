package org.example.ejerciciointegrador.service;

import lombok.RequiredArgsConstructor;
import org.example.ejerciciointegrador.models.Contacto;
import org.example.ejerciciointegrador.models.Empresa;
import org.example.ejerciciointegrador.repository.ContactoRepository;
import org.example.ejerciciointegrador.repository.EmpresaRepository;
import org.hibernate.SessionFactory;

import java.util.List;
import java.util.Objects;
import java.util.regex.Pattern;

/**
 * Servicio de negocio de {@link Contacto}: CRUD de las personas de contacto de una empresa.
 */
@RequiredArgsConstructor
public class ContactoService {

    /** Comprobación sencilla de formato de email (algo@dominio.ext). */
    private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    private final SessionFactory sf;
    private final ContactoRepository contactoRepository;
    private final EmpresaRepository empresaRepository;

    /**
     * Lista todos los contactos, ordenados por empresa y nombre.
     *
     * @return lista de contactos con su empresa cargada
     */
    public List<Contacto> listar() {
        return Transaccion.ejecutar(sf, contactoRepository::findAll);
    }

    /**
     * Lista los contactos de una empresa.
     *
     * @param idEmpresa identificador de la empresa
     * @return contactos de esa empresa
     */
    public List<Contacto> listarPorEmpresa(Long idEmpresa) {
        return Transaccion.ejecutar(sf, () -> contactoRepository.findByEmpresa(idEmpresa));
    }

    /**
     * Crea o actualiza un contacto. Su empresa debe existir ya en la BD.
     *
     * @param contacto datos del contacto
     * @return el contacto guardado
     * @throws IllegalArgumentException si falta el nombre o la empresa, o el email no es válido
     */
    public Contacto guardar(Contacto contacto) {
        if (contacto == null || Validaciones.vacio(contacto.getNombre())) {
            throw new IllegalArgumentException("El nombre del contacto es obligatorio.");
        }
        if (contacto.getEmpresa() == null || contacto.getEmpresa().getId() == null) {
            throw new IllegalArgumentException("Debes seleccionar una empresa.");
        }
        if (!Validaciones.vacio(contacto.getEmail()) && !EMAIL.matcher(contacto.getEmail().trim()).matches()) {
            throw new IllegalArgumentException("El email no tiene un formato válido.");
        }

        return Transaccion.ejecutar(sf, () -> {
            Empresa empresa = empresaRepository.findById(contacto.getEmpresa().getId())
                    .orElseThrow(() -> new IllegalArgumentException("La empresa seleccionada no existe."));

            Contacto destino = (contacto.getId() == null)
                    ? new Contacto()
                    : contactoRepository.findById(contacto.getId())
                            .orElseThrow(() -> new IllegalArgumentException("El contacto ya no existe."));

            Empresa anterior = destino.getEmpresa();
            if (anterior == null || !anterior.getId().equals(empresa.getId())) {
                if (anterior != null) {
                    anterior.getContactos().removeIf(c -> Objects.equals(c.getId(), destino.getId()));
                }
                empresa.addContacto(destino);
            }
            destino.setNombre(contacto.getNombre().trim());
            destino.setCargo(Validaciones.vacioANull(contacto.getCargo()));
            destino.setEmail(Validaciones.vacioANull(contacto.getEmail()));
            destino.setTelefono(Validaciones.vacioANull(contacto.getTelefono()));
            return contactoRepository.save(destino);
        });
    }

    /**
     * Elimina un contacto: lo quita de la lista de su empresa y lo borra.
     *
     * @param id identificador del contacto
     * @throws IllegalArgumentException si no existe
     */
    public void eliminar(Long id) {
        Transaccion.ejecutarSinResultado(sf, () -> {
            Contacto contacto = contactoRepository.findById(id)
                    .orElseThrow(() -> new IllegalArgumentException("El contacto no existe."));
            contacto.getEmpresa().getContactos()
                    .removeIf(c -> Objects.equals(c.getId(), contacto.getId()));
            contactoRepository.delete(contacto);
        });
    }
}
