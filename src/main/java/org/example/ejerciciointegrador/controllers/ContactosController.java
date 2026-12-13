package org.example.ejerciciointegrador.controllers;

import javafx.beans.binding.Bindings;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import lombok.RequiredArgsConstructor;
import org.example.ejerciciointegrador.common.Alertas;
import org.example.ejerciciointegrador.common.AppContext;
import org.example.ejerciciointegrador.common.SceneNavigator;
import org.example.ejerciciointegrador.models.Contacto;
import org.example.ejerciciointegrador.service.ContactoService;

import java.net.URL;
import java.util.ResourceBundle;

/**
 * Controlador de la pantalla de contactos.
 * <p>
 * Muestra los contactos de todas las empresas en una tabla y permite crear,
 * editar y borrar.
 * </p>
 */
@RequiredArgsConstructor
public class ContactosController implements Initializable {

    /** Tabla con el listado de contactos. */
    @FXML
    private TableView<Contacto> table;

    /** Columna del identificador. */
    @FXML
    private TableColumn<Contacto, String> cId;

    /** Columna del nombre. */
    @FXML
    private TableColumn<Contacto, String> cNombre;

    /** Columna del cargo. */
    @FXML
    private TableColumn<Contacto, String> cCargo;

    /** Columna de la empresa. */
    @FXML
    private TableColumn<Contacto, String> cEmpresa;

    /** Columna del correo electrónico. */
    @FXML
    private TableColumn<Contacto, String> cEmail;

    /** Columna del teléfono. */
    @FXML
    private TableColumn<Contacto, String> cTelefono;

    /** Etiqueta con el número de contactos. */
    @FXML
    private Label lblTotal;

    /** Botón de editar el contacto seleccionado. */
    @FXML
    private Button btnEditar;

    /** Botón de borrar el contacto seleccionado. */
    @FXML
    private Button btnBorrar;

    /** Servicio de contactos. */
    private final ContactoService contactoService;

    /** Contactos que muestra la tabla; la tabla y el contador están ligados a esta lista. */
    private final ObservableList<Contacto> contactos = FXCollections.observableArrayList();

    /**
     * Se invoca automáticamente después de cargar el FXML.
     * <p>
     * Configura las columnas, enlaza el contador y los botones con la tabla y
     * carga todos los contactos.
     * </p>
     *
     * @param location  ubicación usada para resolver rutas relativas, o {@code null}
     * @param resources recursos usados para localizar la vista, o {@code null}
     */
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        cId.setCellValueFactory(row -> new SimpleStringProperty(String.valueOf(row.getValue().getId())));
        cNombre.setCellValueFactory(row -> new SimpleStringProperty(row.getValue().getNombre()));
        cCargo.setCellValueFactory(row -> new SimpleStringProperty(texto(row.getValue().getCargo())));
        cEmpresa.setCellValueFactory(row -> new SimpleStringProperty(row.getValue().getEmpresa().getNombre()));
        cEmail.setCellValueFactory(row -> new SimpleStringProperty(texto(row.getValue().getEmail())));
        cTelefono.setCellValueFactory(row -> new SimpleStringProperty(texto(row.getValue().getTelefono())));
        table.setItems(contactos);
        lblTotal.textProperty().bind(Bindings.size(contactos).asString("%d contactos"));
        btnEditar.disableProperty().bind(table.getSelectionModel().selectedItemProperty().isNull());
        btnBorrar.disableProperty().bind(table.getSelectionModel().selectedItemProperty().isNull());
        cargar();
    }

    /**
     * Abre el formulario para crear un contacto nuevo.
     *
     * @param actionEvent evento de acción generado al pulsar el botón nuevo
     */
    @FXML
    public void nuevo(ActionEvent actionEvent) {
        AppContext.getInstance().remove("contacto");
        SceneNavigator.navigateTo("contactos-form-view.fxml", "Nuevo contacto");
    }

    /**
     * Abre el formulario para editar el contacto seleccionado.
     *
     * @param actionEvent evento de acción generado al pulsar el botón editar
     */
    @FXML
    public void editar(ActionEvent actionEvent) {
        AppContext.getInstance().put("contacto", table.getSelectionModel().getSelectedItem());
        SceneNavigator.navigateTo("contactos-form-view.fxml", "Editar contacto");
    }

    /**
     * Borra el contacto seleccionado tras pedir confirmación.
     *
     * @param actionEvent evento de acción generado al pulsar el botón borrar
     */
    @FXML
    public void borrar(ActionEvent actionEvent) {
        Contacto contacto = table.getSelectionModel().getSelectedItem();
        if (Alertas.confirmar("¿Borrar el contacto \"" + contacto.getNombre() + "\" de "
                + contacto.getEmpresa().getNombre() + "?")) {
            try {
                contactoService.eliminar(contacto.getId());
                cargar();
            } catch (RuntimeException e) {
                Alertas.error("No se pudo borrar el contacto: " + e.getMessage());
            }
        }
    }

    /* Métodos auxiliares */

    /**
     * Consulta todos los contactos y rellena la tabla.
     */
    private void cargar() {
        try {
            contactos.setAll(contactoService.listar());
        } catch (RuntimeException e) {
            Alertas.error("Error al consultar la base de datos: " + e.getMessage());
        }
    }

    /**
     * Devuelve "--" si el texto es nulo o está en blanco.
     *
     * @param valor texto a mostrar
     * @return el texto, o "--" si no hay contenido
     */
    private static String texto(String valor) {
        return (valor == null || valor.isBlank()) ? "--" : valor;
    }
}
