package org.example.ejerciciointegrador.service;

import lombok.RequiredArgsConstructor;
import org.example.ejerciciointegrador.models.Empresa;
import org.example.ejerciciointegrador.models.Oferta;
import org.example.ejerciciointegrador.repository.EmpresaRepository;
import org.example.ejerciciointegrador.repository.OfertaRepository;
import org.hibernate.SessionFactory;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Servicio que importa candidaturas desde un fichero CSV a la base de datos.
 * <p>
 * Formato esperado (con cabecera):
 * {@code id;titulo;empresa;estado;fechaPostulacion;enlace;notas}.
 * Por cada fila se busca la empresa por nombre (y se crea si no existe) y se
 * inserta la oferta asociada. Todo el proceso se ejecuta en una única
 * transacción: si falla algo no se guarda nada.
 * </p>
 */
@RequiredArgsConstructor
public class CsvImportService {

    /** Cabecera esperada en la primera línea del CSV. */
    private static final String CABECERA = "id;titulo;empresa;estado;fechapostulacion;enlace;notas";

    private final SessionFactory sf;
    private final EmpresaRepository empresaRepository;
    private final OfertaRepository ofertaRepository;

    /**
     * Importa el fichero CSV indicado.
     *
     * @param fichero ruta del fichero CSV
     * @return número de candidaturas nuevas añadidas (las que ya existían se omiten)
     * @throws IOException              si no se puede leer el fichero
     *                                  ({@link java.nio.file.NoSuchFileException} si no existe)
     * @throws IllegalArgumentException si el CSV está vacío, tiene la cabecera
     *                                  incorrecta o alguna línea es inválida
     * @throws RuntimeException         si falla la base de datos (se hace rollback)
     */
    public int importar(Path fichero) throws IOException {
        List<String> lineas = Files.readAllLines(fichero, StandardCharsets.UTF_8);
        if (lineas.isEmpty()) {
            throw new IllegalArgumentException("El fichero está vacío.");
        }

        String cabecera = lineas.getFirst().replace("﻿", "").trim().toLowerCase();
        if (!cabecera.equals(CABECERA)) {
            throw new IllegalArgumentException("Cabecera incorrecta. Se esperaba: id;titulo;empresa;estado;fechaPostulacion;enlace;notas");
        }

        // Se valida todo el fichero antes de abrir la transacción
        List<Oferta> ofertas = new ArrayList<>();
        for (int i = 1; i < lineas.size(); i++) {
            String linea = lineas.get(i);
            if (linea.isBlank()) {
                continue;
            }
            try {
                ofertas.add(Oferta.desdeLineaCsv(linea));
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException("Línea " + (i + 1) + ": " + e.getMessage());
            }
        }

        return guardar(ofertas);
    }

    /**
     * Guarda las ofertas (y sus empresas) en una única transacción.
     *
     * @param ofertas ofertas ya validadas, con una empresa provisional (solo nombre)
     * @return número de ofertas nuevas insertadas
     */
    private int guardar(List<Oferta> ofertas) {
        return Transaccion.ejecutar(sf, () -> {
            Map<String, Empresa> cache = new HashMap<>();
            int nuevas = 0;

            for (Oferta oferta : ofertas) {
                String nombre = oferta.getEmpresaNombre();
                String clave = nombre.toLowerCase();

                Empresa empresa = cache.get(clave);
                if (empresa == null) {
                    empresa = buscarOCrearEmpresa(nombre);
                    cache.put(clave, empresa);
                }

                if (ofertaRepository.existe(empresa.getNombre(), oferta.getTitulo(), oferta.getFechaPostulacion())) {
                    continue;
                }

                // Se sustituye la empresa provisional por la real (la de la BD)
                oferta.setEmpresa(empresa);
                ofertaRepository.save(oferta);
                nuevas++;
            }
            return nuevas;
        });
    }

    private Empresa buscarOCrearEmpresa(String nombre) {
        return empresaRepository.findByNombre(nombre).orElseGet(() -> {
            Empresa nueva = new Empresa();
            nueva.setNombre(nombre.trim());
            nueva.setFechaRegistro(LocalDate.now());
            return empresaRepository.save(nueva);
        });
    }
}
