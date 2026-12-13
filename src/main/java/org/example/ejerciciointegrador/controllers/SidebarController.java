package org.example.ejerciciointegrador.controllers;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import org.example.ejerciciointegrador.common.SceneNavigator;

import java.net.URL;
import java.util.ResourceBundle;

/**
 * Controlador de la barra lateral de navegación, compartida por todas las vistas.
 * <p>
 * Cada vista la incluye con {@code <fx:include>}. Al crearse marca como activa
 * la sección a la que pertenece la vista que se está mostrando, y sus botones
 * llevan a las cuatro secciones principales de la aplicación.
 * </p>
 */
public class SidebarController implements Initializable {

    /** Botón de la sección de candidaturas. */
    @FXML
    private Button btnCandidaturas;

    /** Botón de la sección de empresas. */
    @FXML
    private Button btnEmpresas;

    /** Botón de la sección de contactos. */
    @FXML
    private Button btnContactos;

    /** Botón de la sección de estadísticas. */
    @FXML
    private Button btnEstadisticas;

    /**
     * Se invoca automáticamente después de cargar el FXML. Resalta el botón de
     * la sección actual y lo anuncia como tal a los lectores de pantalla.
     *
     * @param location  ubicación del FXML (no se usa)
     * @param resources recursos de internacionalización (no se usan)
     */
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        Button activo = botonDeLaSeccion(SceneNavigator.getVistaActual());
        if (activo != null) {
            activo.getStyleClass().remove("nav-item");
            activo.getStyleClass().add("nav-item-active");
            activo.setAccessibleText(activo.getText() + ", sección actual");
        }
    }

    /**
     * Indica a qué botón corresponde una vista. Las pantallas de detalle y de
     * formulario pertenecen a la sección de la que cuelgan.
     *
     * @param vista nombre del fichero FXML mostrado (por ejemplo {@code empresa-form-view.fxml})
     * @return el botón de su sección, o {@code null} si no pertenece a ninguna
     */
    private Button botonDeLaSeccion(String vista) {
        if (vista == null) {
            return null;
        }
        if (vista.startsWith("oferta") || vista.startsWith("entrevista")) {
            return btnCandidaturas;
        }
        if (vista.startsWith("empresa")) {
            return btnEmpresas;
        }
        if (vista.startsWith("contacto")) {
            return btnContactos;
        }
        if (vista.startsWith("estadisticas")) {
            return btnEstadisticas;
        }
        return null;
    }

    /** Navega a la lista de candidaturas. */
    @FXML
    private void irCandidaturas() {
        SceneNavigator.navigateTo("ofertas-view.fxml", "Candidaturas");
    }

    /** Navega a la lista de empresas. */
    @FXML
    private void irEmpresas() {
        SceneNavigator.navigateTo("empresas-view.fxml", "Empresas");
    }

    /** Navega a la lista de contactos. */
    @FXML
    private void irContactos() {
        SceneNavigator.navigateTo("contactos-view.fxml", "Contactos");
    }

    /** Navega al panel de estadísticas. */
    @FXML
    private void irEstadisticas() {
        SceneNavigator.navigateTo("estadisticas-view.fxml", "Estadísticas");
    }
}
