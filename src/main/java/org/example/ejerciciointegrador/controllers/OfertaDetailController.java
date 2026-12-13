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
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextInputDialog;
import javafx.scene.control.TitledPane;
import lombok.RequiredArgsConstructor;
import org.example.ejerciciointegrador.common.Alertas;
import org.example.ejerciciointegrador.common.AppContext;
import org.example.ejerciciointegrador.common.SceneNavigator;
import org.example.ejerciciointegrador.models.Empresa;
import org.example.ejerciciointegrador.models.Entrevista;
import org.example.ejerciciointegrador.models.Nota;
import org.example.ejerciciointegrador.models.Oferta;
import org.example.ejerciciointegrador.service.EntrevistaService;
import org.example.ejerciciointegrador.service.NotaService;
import org.example.ejerciciointegrador.service.OfertaService;

import java.net.URL;
import java.util.Comparator;
import java.util.ResourceBundle;

/**
 * Controlador de la pantalla de detalle de una oferta.
 * <p>
 * Muestra toda la información de la candidatura, los datos de su empresa y,
 * dentro de paneles expandibles, la lista de entrevistas y la de notas, cada
 * una con sus acciones de alta, edición y borrado (HU-11).
 * </p>
 */
@RequiredArgsConstructor
public class OfertaDetailController implements Initializable {

    /** Título de la oferta. */
    @FXML
    private Label lblTitulo;

    /** Estado de la candidatura. */
    @FXML
    private Label lblEstado;

    /** Fecha de postulación. */
    @FXML
    private Label lblFecha;

    /** Salario de la oferta. */
    @FXML
    private Label lblSalario;

    /** Enlace a la oferta. */
    @FXML
    private Label lblEnlace;

    /** Descripción de la oferta. */
    @FXML
    private Label lblDescripcion;

    /** Nombre de la empresa. */
    @FXML
    private Label lblEmpresa;

    /** Sector de la empresa. */
    @FXML
    private Label lblSector;

    /** Web de la empresa. */
    @FXML
    private Label lblWeb;

    /** Fecha de registro de la empresa. */
    @FXML
    private Label lblRegistro;

    /** Panel expandible con las entrevistas. */
    @FXML
    private TitledPane paneEntrevistas;

    /** Tabla de entrevistas de la oferta. */
    @FXML
    private TableView<Entrevista> tableEntrevistas;

    /** Columna de la fecha y hora. */
    @FXML
    private TableColumn<Entrevista, String> cEFecha;

    /** Columna del tipo de entrevista. */
    @FXML
    private TableColumn<Entrevista, String> cETipo;

    /** Columna del resultado. */
    @FXML
    private TableColumn<Entrevista, String> cEResultado;

    /** Columna de las notas. */
    @FXML
    private TableColumn<Entrevista, String> cENotas;

    /** Panel expandible con las notas. */
    @FXML
    private TitledPane paneNotas;

    /** Lista de notas de la oferta, la más reciente primero. */
    @FXML
    private ListView<Nota> listNotas;

    /** Área de texto para escribir una nota nueva. */
    @FXML
    private TextArea txtNota;

    /** Botón que guarda la nota escrita. */
    @FXML
    private Button btnAnadirNota;

    /** Botón que edita la nota seleccionada. */
    @FXML
    private Button btnEditarNota;

    /** Botón que borra la nota seleccionada. */
    @FXML
    private Button btnBorrarNota;

    /** Servicio de ofertas. */
    private final OfertaService ofertaService;

    /** Servicio de entrevistas. */
    private final EntrevistaService entrevistaService;

    /** Servicio de notas. */
    private final NotaService notaService;

    /** Entrevistas que muestra la tabla; la tabla y el título del panel están ligados a esta lista. */
    private final ObservableList<Entrevista> entrevistas = FXCollections.observableArrayList();

    /** Notas que muestra la lista; la lista y el título del panel están ligados a esta lista. */
    private final ObservableList<Nota> notas = FXCollections.observableArrayList();

    /** Oferta que se está mostrando. */
    private Oferta oferta;

    /**
     * Se invoca automáticamente después de cargar el FXML.
     * <p>
     * Recupera la oferta seleccionada del {@link AppContext}, la vuelve a leer
     * de la base de datos para tener los datos actualizados y rellena la
     * pantalla.
     * </p>
     *
     * @param location  ubicación usada para resolver rutas relativas, o {@code null}
     * @param resources recursos usados para localizar la vista, o {@code null}
     */
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        cEFecha.setCellValueFactory(row -> new SimpleStringProperty(row.getValue().getFechaTexto()));
        cETipo.setCellValueFactory(row -> new SimpleStringProperty(row.getValue().getTipo()));
        cEResultado.setCellValueFactory(row -> new SimpleStringProperty(row.getValue().getResultado()));
        cENotas.setCellValueFactory(row -> new SimpleStringProperty(texto(row.getValue().getNotas())));

        tableEntrevistas.setItems(entrevistas);
        paneEntrevistas.textProperty().bind(Bindings.size(entrevistas).asString("Entrevistas (%d)"));

        listNotas.setItems(notas);
        listNotas.setCellFactory(lista -> new ListCell<>() {
            @Override
            protected void updateItem(Nota nota, boolean vacia) {
                super.updateItem(nota, vacia);
                setText(vacia || nota == null ? null : nota.getFechaTexto() + " — " + nota.getTexto());
                setWrapText(true);
            }
        });
        paneNotas.textProperty().bind(Bindings.size(notas).asString("Notas (%d)"));
        btnEditarNota.disableProperty().bind(listNotas.getSelectionModel().selectedItemProperty().isNull());
        btnBorrarNota.disableProperty().bind(listNotas.getSelectionModel().selectedItemProperty().isNull());
        btnAnadirNota.disableProperty().bind(txtNota.textProperty().isEmpty());

        Oferta seleccionada = (Oferta) AppContext.getInstance().get("oferta");
        oferta = (seleccionada == null) ? null : ofertaService.obtenerConDetalle(seleccionada.getId()).orElse(null);
        if (oferta == null) {
            Alertas.error("La candidatura ya no existe.");
            SceneNavigator.navigateTo("ofertas-view.fxml", "Candidaturas");
            return;
        }

        lblTitulo.setText(oferta.getTitulo());
        lblEstado.setText(oferta.getEstado());
        lblFecha.setText(oferta.getFechaTexto());
        lblSalario.setText(oferta.getSalarioTexto());
        lblEnlace.setText(texto(oferta.getEnlace()));
        lblDescripcion.setText(texto(oferta.getDescripcion()));

        Empresa empresa = oferta.getEmpresa();
        lblEmpresa.setText(empresa.getNombre());
        lblSector.setText(texto(empresa.getSector()));
        lblWeb.setText(texto(empresa.getWeb()));
        lblRegistro.setText(empresa.getFechaTexto());

        mostrarEntrevistas();
        mostrarNotas();
    }

    /**
     * Vuelve al listado de candidaturas.
     *
     * @param actionEvent evento de acción generado al pulsar el botón volver
     */
    @FXML
    public void goBack(ActionEvent actionEvent) {
        SceneNavigator.navigateTo("ofertas-view.fxml", "Candidaturas");
    }

    /**
     * Abre el formulario para editar la oferta mostrada.
     *
     * @param actionEvent evento de acción generado al pulsar el botón editar
     */
    @FXML
    public void editarOferta(ActionEvent actionEvent) {
        AppContext.getInstance().put("oferta", oferta);
        AppContext.getInstance().put("origen", "oferta-detail-view.fxml");
        SceneNavigator.navigateTo("oferta-form-view.fxml", "Editar candidatura");
    }

    /**
     * Borra la oferta mostrada tras pedir confirmación y vuelve al listado.
     *
     * @param actionEvent evento de acción generado al pulsar el botón borrar
     */
    @FXML
    public void borrarOferta(ActionEvent actionEvent) {
        if (Alertas.confirmar("¿Borrar la candidatura \"" + oferta.getTitulo()
                + "\" con sus notas y entrevistas?")) {
            try {
                ofertaService.eliminar(oferta.getId());
                SceneNavigator.navigateTo("ofertas-view.fxml", "Candidaturas");
            } catch (RuntimeException e) {
                Alertas.error("No se pudo borrar la candidatura: " + e.getMessage());
            }
        }
    }

    /**
     * Abre el formulario para añadir una entrevista a esta oferta.
     *
     * @param actionEvent evento de acción generado al pulsar el botón añadir
     */
    @FXML
    public void nuevaEntrevista(ActionEvent actionEvent) {
        AppContext.getInstance().put("oferta", oferta);
        AppContext.getInstance().remove("entrevista");
        SceneNavigator.navigateTo("entrevista-form-view.fxml", "Nueva entrevista");
    }

    /**
     * Abre el formulario para editar la entrevista seleccionada.
     *
     * @param actionEvent evento de acción generado al pulsar el botón editar
     */
    @FXML
    public void editarEntrevista(ActionEvent actionEvent) {
        Entrevista entrevista = entrevistaSeleccionada();
        if (entrevista != null) {
            AppContext.getInstance().put("oferta", oferta);
            AppContext.getInstance().put("entrevista", entrevista);
            SceneNavigator.navigateTo("entrevista-form-view.fxml", "Editar entrevista");
        }
    }

    /**
     * Borra la entrevista seleccionada tras pedir confirmación.
     *
     * @param actionEvent evento de acción generado al pulsar el botón borrar
     */
    @FXML
    public void borrarEntrevista(ActionEvent actionEvent) {
        Entrevista entrevista = entrevistaSeleccionada();
        if (entrevista != null && Alertas.confirmar("¿Borrar la entrevista del "
                + entrevista.getFechaTexto() + "?")) {
            try {
                entrevistaService.eliminar(entrevista.getId());
                recargarOferta();
            } catch (RuntimeException e) {
                Alertas.error("No se pudo borrar la entrevista: " + e.getMessage());
            }
        }
    }

    /**
     * Guarda como nota nueva el texto escrito en el área de notas.
     *
     * @param actionEvent evento de acción generado al pulsar el botón añadir nota
     */
    @FXML
    public void anadirNota(ActionEvent actionEvent) {
        try {
            notaService.crear(oferta.getId(), txtNota.getText());
            txtNota.clear();
            recargarOferta();
        } catch (IllegalArgumentException e) {
            Alertas.error(e.getMessage());
        } catch (RuntimeException e) {
            Alertas.error("No se pudo guardar la nota: " + e.getMessage());
        }
    }

    /**
     * Pide en un diálogo el nuevo texto de la nota seleccionada y lo guarda.
     *
     * @param actionEvent evento de acción generado al pulsar el botón editar nota
     */
    @FXML
    public void editarNota(ActionEvent actionEvent) {
        Nota nota = listNotas.getSelectionModel().getSelectedItem();
        if (nota == null) {
            return;
        }
        TextInputDialog dialogo = new TextInputDialog(nota.getTexto());
        dialogo.setTitle("Editar nota");
        dialogo.setHeaderText(null);
        dialogo.setContentText("Texto de la nota:");
        dialogo.showAndWait().ifPresent(texto -> {
            try {
                notaService.editar(nota.getId(), texto);
                recargarOferta();
            } catch (IllegalArgumentException e) {
                Alertas.error(e.getMessage());
            } catch (RuntimeException e) {
                Alertas.error("No se pudo editar la nota: " + e.getMessage());
            }
        });
    }

    /**
     * Borra la nota seleccionada tras pedir confirmación.
     *
     * @param actionEvent evento de acción generado al pulsar el botón borrar nota
     */
    @FXML
    public void borrarNota(ActionEvent actionEvent) {
        Nota nota = listNotas.getSelectionModel().getSelectedItem();
        if (nota != null && Alertas.confirmar("¿Borrar la nota del " + nota.getFechaTexto() + "?")) {
            try {
                notaService.eliminar(nota.getId());
                recargarOferta();
            } catch (RuntimeException e) {
                Alertas.error("No se pudo borrar la nota: " + e.getMessage());
            }
        }
    }

    /* Métodos auxiliares */

    /**
     * Rellena la tabla con las entrevistas de la oferta, de la más antigua a la
     * más reciente. El título del panel se actualiza solo (está ligado a la lista).
     */
    private void mostrarEntrevistas() {
        entrevistas.setAll(oferta.getEntrevistas().stream()
                .sorted(Comparator.comparing(Entrevista::getFecha))
                .toList());
    }

    /**
     * Rellena la lista con las notas de la oferta, la más reciente primero. El
     * título del panel se actualiza solo (está ligado a la lista).
     */
    private void mostrarNotas() {
        notas.setAll(oferta.getNotas().stream()
                .sorted(Comparator.comparing(Nota::getFechaCreacion).reversed())
                .toList());
    }

    /**
     * Relee la oferta con su detalle y refresca las entrevistas y las notas, para
     * mostrar los cambios hechos por los servicios.
     */
    private void recargarOferta() {
        oferta = ofertaService.obtenerConDetalle(oferta.getId()).orElse(oferta);
        mostrarEntrevistas();
        mostrarNotas();
    }

    /**
     * Devuelve la entrevista seleccionada o avisa si no hay ninguna.
     *
     * @return la entrevista seleccionada, o {@code null} si no hay selección
     */
    private Entrevista entrevistaSeleccionada() {
        Entrevista entrevista = tableEntrevistas.getSelectionModel().getSelectedItem();
        if (entrevista == null) {
            Alertas.info("Selecciona primero una entrevista de la tabla.");
        }
        return entrevista;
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
