package org.example.ejerciciointegrador.common;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;
import org.example.ejerciciointegrador.App;
import org.example.ejerciciointegrador.controllers.*;
import org.example.ejerciciointegrador.service.*;

import java.io.IOException;
import java.net.URL;

/**
 * Clase utilitaria para navegar entre las vistas FXML de la aplicación.
 * <p>
 * Mantiene una única referencia al {@link Stage} compartido y cambia la escena
 * mostrada en él cada vez que se solicita una nueva vista. Crea los
 * controladores mediante una factoría para inyectarles por constructor los
 * servicios que necesitan.
 * </p>
 */
public class SceneNavigator {

    /** Escenario principal de la aplicación sobre el que se muestran las escenas. */
    private static Stage stage;

    /** Nombre del FXML que se está mostrando; lo consulta la barra lateral para resaltar su sección. */
    private static String vistaActual;

    /** Servicio de ofertas compartido por los controladores. */
    private static OfertaService ofertaService;

    /** Servicio de empresas compartido por los controladores. */
    private static EmpresaService empresaService;

    /** Servicio de entrevistas compartido por los controladores. */
    private static EntrevistaService entrevistaService;

    /** Servicio de notas compartido por los controladores. */
    private static NotaService notaService;

    /** Servicio de contactos compartido por los controladores. */
    private static ContactoService contactoService;

    /** Servicio de estadísticas compartido por los controladores. */
    private static EstadisticasService estadisticasService;

    /** Servicio de importación de CSV compartido por los controladores. */
    private static CsvImportService importService;

    /**
     * Registra el escenario que se utilizará en las siguientes navegaciones.
     *
     * @param stage el {@link Stage} principal de la aplicación
     */
    public static void setStage(Stage stage) {
        SceneNavigator.stage = stage;
    }

    /**
     * Devuelve el nombre del FXML que se está cargando o mostrando.
     *
     * @return nombre del fichero FXML de la vista actual, o {@code null} si aún no hay ninguna
     */
    public static String getVistaActual() {
        return vistaActual;
    }

    /**
     * Registra los servicios que se inyectarán en los controladores.
     *
     * @param ofertaService       servicio de ofertas
     * @param empresaService      servicio de empresas
     * @param entrevistaService   servicio de entrevistas
     * @param notaService         servicio de notas
     * @param contactoService     servicio de contactos
     * @param estadisticasService servicio de estadísticas
     * @param importService       servicio de importación de CSV
     */
    public static void setServicios(OfertaService ofertaService, EmpresaService empresaService,
                                    EntrevistaService entrevistaService, NotaService notaService,
                                    ContactoService contactoService, EstadisticasService estadisticasService,
                                    CsvImportService importService) {
        SceneNavigator.ofertaService = ofertaService;
        SceneNavigator.empresaService = empresaService;
        SceneNavigator.entrevistaService = entrevistaService;
        SceneNavigator.notaService = notaService;
        SceneNavigator.contactoService = contactoService;
        SceneNavigator.estadisticasService = estadisticasService;
        SceneNavigator.importService = importService;
    }

    /**
     * Carga la vista FXML indicada y la muestra en el escenario registrado,
     * creando su controlador con las dependencias necesarias.
     * <p>
     * El fichero FXML se busca en el paquete {@code views/} de {@link App}. La
     * nueva escena conserva el tamaño de la anterior.
     * </p>
     *
     * @param fxml  nombre del fichero FXML a cargar (relativo a {@code views/})
     * @param title título de la ventana que se asignará al escenario
     * @throws RuntimeException si no se puede cargar el recurso FXML (envuelve
     *                          la {@link IOException})
     * @throws IllegalArgumentException si el controlador de la vista no está soportado
     */
    public static void navigateTo(String fxml, String title) {
        URL url = App.class.getResource("views/" + fxml);
        if (url == null) {
            throw new IllegalStateException("No se encuentra la vista " + fxml);
        }
        FXMLLoader fxmlLoader = new FXMLLoader(url);

        fxmlLoader.setControllerFactory(type -> {
            if (type == OfertasController.class) {
                return new OfertasController(ofertaService, importService, empresaService);
            } else if (type == OfertaDetailController.class) {
                return new OfertaDetailController(ofertaService, entrevistaService, notaService);
            } else if (type == OfertaFormController.class) {
                return new OfertaFormController(ofertaService, empresaService);
            } else if (type == EmpresasController.class) {
                return new EmpresasController(empresaService);
            } else if (type == EmpresaFormController.class) {
                return new EmpresaFormController(empresaService);
            } else if (type == EntrevistaFormController.class) {
                return new EntrevistaFormController(entrevistaService);
            } else if (type == ContactosController.class) {
                return new ContactosController(contactoService);
            } else if (type == ContactoFormController.class) {
                return new ContactoFormController(contactoService, empresaService);
            } else if (type == EstadisticasController.class) {
                return new EstadisticasController(estadisticasService);
            } else if (type == SidebarController.class) {
                return new SidebarController();
            }
            throw new IllegalArgumentException("Controlador no soportado: " + type.getName());
        });


        vistaActual = fxml;
        try {
            Parent root = fxmlLoader.load();
            Scene anterior = stage.getScene();
            Scene scene = (anterior == null)
                    ? new Scene(root, 1050, 680)
                    : new Scene(root, anterior.getWidth(), anterior.getHeight());
            stage.setTitle(title);
            stage.setScene(scene);
            marcarNavegacionPorTeclado(scene, root);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Añade a la raíz la clase CSS {@code teclado} mientras el usuario navega con
     * el tabulador, y la quita en cuanto pulsa el ratón.
     * <p>
     * Al mostrar una escena, JavaFX da el foco al primer control, que en las
     * pantallas con menú es siempre «Candidaturas». Con esta clase, el CSS solo
     * dibuja el borde de foco del menú cuando se usa el teclado, y no deja
     * marcado un botón que el usuario no ha elegido.
     * </p>
     *
     * @param scene escena recién mostrada
     * @param root  raíz de la escena
     */
    private static void marcarNavegacionPorTeclado(Scene scene, Parent root) {
        scene.addEventFilter(KeyEvent.KEY_PRESSED, e -> {
            if (e.getCode() == KeyCode.TAB && !root.getStyleClass().contains("teclado")) {
                root.getStyleClass().add("teclado");
            }
        });
        scene.addEventFilter(MouseEvent.MOUSE_PRESSED, e -> root.getStyleClass().remove("teclado"));
    }
}
