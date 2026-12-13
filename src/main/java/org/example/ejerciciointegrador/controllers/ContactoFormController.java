package org.example.ejerciciointegrador.controllers;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.util.StringConverter;
import lombok.RequiredArgsConstructor;
import org.example.ejerciciointegrador.common.Alertas;
import org.example.ejerciciointegrador.common.AppContext;
import org.example.ejerciciointegrador.common.SceneNavigator;
import org.example.ejerciciointegrador.models.Contacto;
import org.example.ejerciciointegrador.models.Empresa;
import org.example.ejerciciointegrador.service.ContactoService;
import org.example.ejerciciointegrador.service.EmpresaService;

import java.net.URL;
import java.util.ResourceBundle;

/**
 * Controlador del formulario de alta y edición de contactos.
 * <p>
 * Si en el {@link AppContext} existe un contacto, el formulario se rellena con
 * sus datos y al guardar se actualiza; en caso contrario se crea uno nuevo. La
 * empresa se elige de una lista desplegable con las empresas existentes.
 * </p>
 */
@RequiredArgsConstructor
public class ContactoFormController implements Initializable {

    /** Título del formulario. */
    @FXML
    private Label lblCabecera;

    /** Campo del nombre. */
    @FXML
    private TextField txtNombre;

    /** Campo del cargo. */
    @FXML
    private TextField txtCargo;

    /** Campo del correo electrónico. */
    @FXML
    private TextField txtEmail;

    /** Campo del teléfono. */
    @FXML
    private TextField txtTelefono;

    /** Selector de la empresa del contacto. */
    @FXML
    private ComboBox<Empresa> cmbEmpresa;

    /** Servicio de contactos. */
    private final ContactoService contactoService;

    /** Servicio de empresas. */
    private final EmpresaService empresaService;

    /** Empresas que ofrece el selector. */
    private final ObservableList<Empresa> empresas = FXCollections.observableArrayList();

    /** Contacto que se edita, o {@code null} si se está creando uno nuevo. */
    private Contacto contacto;

    /**
     * Se invoca automáticamente después de cargar el FXML.
     * <p>
     * Rellena el selector con las empresas y, si hay un contacto en el
     * {@link AppContext}, carga sus datos en el formulario.
     * </p>
     *
     * @param location  ubicación usada para resolver rutas relativas, o {@code null}
     * @param resources recursos usados para localizar la vista, o {@code null}
     */
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        cmbEmpresa.setItems(empresas);
        cmbEmpresa.setConverter(new StringConverter<>() {
            @Override
            public String toString(Empresa empresa) {
                return empresa == null ? "" : empresa.getNombre();
            }

            @Override
            public Empresa fromString(String texto) {
                return null;
            }
        });
        try {
            empresas.setAll(empresaService.listar());
        } catch (RuntimeException e) {
            Alertas.error("Error al consultar las empresas: " + e.getMessage());
        }

        contacto = (Contacto) AppContext.getInstance().get("contacto");
        if (contacto != null) {
            lblCabecera.setText("Editar contacto");
            txtNombre.setText(contacto.getNombre());
            txtCargo.setText(contacto.getCargo());
            txtEmail.setText(contacto.getEmail());
            txtTelefono.setText(contacto.getTelefono());
            // El selector trabaja con las empresas recién leídas, así que se busca por id
            empresas.stream()
                    .filter(e -> e.getId().equals(contacto.getEmpresa().getId()))
                    .findFirst()
                    .ifPresent(cmbEmpresa::setValue);
        } else {
            lblCabecera.setText("Nuevo contacto");
        }
    }

    /**
     * Guarda los datos del formulario y vuelve a la lista de contactos. Las
     * validaciones (nombre, empresa y formato del correo) las hace el servicio.
     *
     * @param actionEvent evento de acción generado al pulsar el botón guardar
     */
    @FXML
    public void save(ActionEvent actionEvent) {
        Contacto datos = new Contacto();
        if (contacto != null) {
            datos.setId(contacto.getId());
        }
        datos.setEmpresa(cmbEmpresa.getValue());
        datos.setNombre(txtNombre.getText());
        datos.setCargo(txtCargo.getText());
        datos.setEmail(txtEmail.getText());
        datos.setTelefono(txtTelefono.getText());

        try {
            contactoService.guardar(datos);
        } catch (IllegalArgumentException e) {
            Alertas.error(e.getMessage());
            return;
        } catch (RuntimeException e) {
            Alertas.error("No se pudo guardar el contacto: " + e.getMessage());
            return;
        }
        SceneNavigator.navigateTo("contactos-view.fxml", "Contactos");
    }

    /**
     * Vuelve a la lista de contactos sin guardar los cambios.
     *
     * @param actionEvent evento de acción generado al pulsar el botón volver
     */
    @FXML
    public void goBack(ActionEvent actionEvent) {
        SceneNavigator.navigateTo("contactos-view.fxml", "Contactos");
    }
}
