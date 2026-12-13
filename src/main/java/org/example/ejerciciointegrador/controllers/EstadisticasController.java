package org.example.ejerciciointegrador.controllers;

import javafx.beans.binding.Bindings;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.LongProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleLongProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import lombok.RequiredArgsConstructor;
import org.example.ejerciciointegrador.common.Alertas;
import org.example.ejerciciointegrador.models.estadisticas.Estadisticas;
import org.example.ejerciciointegrador.models.estadisticas.OfertasPorEmpresa;
import org.example.ejerciciointegrador.models.estadisticas.OfertasPorMes;
import org.example.ejerciciointegrador.models.estadisticas.ResumenEstado;
import org.example.ejerciciointegrador.service.EstadisticasService;

import java.net.URL;
import java.util.ResourceBundle;

/**
 * Controlador del panel de estadísticas.
 * <p>
 * Muestra el total de ofertas y la tasa de éxito, dos gráficos de barras
 * (ofertas por empresa y por mes) y una tabla con el reparto por estado. Todo
 * está ligado a propiedades y listas observables que se actualizan al cargar.
 * </p>
 */
@RequiredArgsConstructor
public class EstadisticasController implements Initializable {

    /** Etiqueta con el número total de ofertas. */
    @FXML
    private Label lblTotalOfertas;

    /** Etiqueta con el porcentaje de ofertas aceptadas. */
    @FXML
    private Label lblTasaExito;

    /** Gráfico de barras de ofertas por empresa. */
    @FXML
    private BarChart<String, Number> chartEmpresas;

    /** Gráfico de barras de ofertas por mes. */
    @FXML
    private BarChart<String, Number> chartMeses;

    /** Tabla con el reparto por estado. */
    @FXML
    private TableView<ResumenEstado> tableEstados;

    /** Columna del estado. */
    @FXML
    private TableColumn<ResumenEstado, String> cEstado;

    /** Columna del número de ofertas. */
    @FXML
    private TableColumn<ResumenEstado, String> cTotal;

    /** Columna del porcentaje. */
    @FXML
    private TableColumn<ResumenEstado, String> cPorcentaje;

    /** Servicio de estadísticas. */
    private final EstadisticasService estadisticasService;

    /** Total de ofertas; la etiqueta correspondiente está ligada a esta propiedad. */
    private final LongProperty totalOfertas = new SimpleLongProperty();

    /** Tasa de éxito en porcentaje; la etiqueta correspondiente está ligada a esta propiedad. */
    private final DoubleProperty tasaExito = new SimpleDoubleProperty();

    /** Reparto por estado que muestra la tabla. */
    private final ObservableList<ResumenEstado> estados = FXCollections.observableArrayList();

    /** Serie del gráfico de ofertas por empresa. */
    private final XYChart.Series<String, Number> serieEmpresas = new XYChart.Series<>();

    /** Serie del gráfico de ofertas por mes. */
    private final XYChart.Series<String, Number> serieMeses = new XYChart.Series<>();

    /**
     * Se invoca automáticamente después de cargar el FXML.
     * <p>
     * Enlaza las etiquetas, la tabla y los gráficos con sus datos y los carga.
     * </p>
     *
     * @param location  ubicación usada para resolver rutas relativas, o {@code null}
     * @param resources recursos usados para localizar la vista, o {@code null}
     */
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        lblTotalOfertas.textProperty().bind(totalOfertas.asString());
        lblTasaExito.textProperty().bind(Bindings.format("%.1f %%", tasaExito));

        cEstado.setCellValueFactory(row -> new SimpleStringProperty(row.getValue().estado()));
        cTotal.setCellValueFactory(row -> new SimpleStringProperty(String.valueOf(row.getValue().total())));
        cPorcentaje.setCellValueFactory(row ->
                new SimpleStringProperty(String.format("%.1f %%", row.getValue().porcentaje())));
        tableEstados.setItems(estados);

        chartEmpresas.setLegendVisible(false);
        chartEmpresas.getData().add(serieEmpresas);
        chartMeses.setLegendVisible(false);
        chartMeses.getData().add(serieMeses);

        cargar();
    }

    /* Métodos auxiliares */

    /**
     * Calcula las estadísticas y actualiza las propiedades, la tabla y los gráficos.
     */
    private void cargar() {
        try {
            Estadisticas resultado = estadisticasService.calcular();
            totalOfertas.set(resultado.totalOfertas());
            tasaExito.set(resultado.tasaExito());
            estados.setAll(resultado.porEstado());
            serieEmpresas.getData().setAll(resultado.porEmpresa().stream()
                    .map(EstadisticasController::barra)
                    .toList());
            serieMeses.getData().setAll(resultado.porMes().stream()
                    .map(EstadisticasController::barra)
                    .toList());
        } catch (RuntimeException e) {
            Alertas.error("No se pudieron calcular las estadísticas: " + e.getMessage());
        }
    }

    /**
     * Convierte las ofertas de una empresa en una barra del gráfico.
     *
     * @param datos empresa y número de ofertas
     * @return la barra con el nombre de la empresa en el eje X
     */
    private static XYChart.Data<String, Number> barra(OfertasPorEmpresa datos) {
        return new XYChart.Data<>(datos.empresa(), datos.total());
    }

    /**
     * Convierte las ofertas de un mes en una barra del gráfico.
     *
     * @param datos mes y número de ofertas
     * @return la barra con el mes (MM/yyyy) en el eje X
     */
    private static XYChart.Data<String, Number> barra(OfertasPorMes datos) {
        return new XYChart.Data<>(datos.etiqueta(), datos.total());
    }
}
