package org.example.ejerciciointegrador;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.stage.Stage;
import org.example.ejerciciointegrador.common.Alertas;
import org.example.ejerciciointegrador.common.SceneNavigator;
import org.example.ejerciciointegrador.repository.*;
import org.example.ejerciciointegrador.service.*;
import org.hibernate.SessionFactory;

/**
 * Clase principal de la aplicación JavaFX.
 * <p>
 * Obtiene el {@code SessionFactory} de Hibernate, construye los repositorios y
 * los servicios, los registra en el {@link SceneNavigator} para inyectarlos en
 * los controladores y muestra la pantalla de candidaturas.
 * </p>
 */
public class App extends Application {

    /** Fábrica de sesiones de Hibernate; se cierra al salir de la aplicación. */
    private SessionFactory sessionFactory;

    /**
     * Punto de entrada de JavaFX. Se ejecuta automáticamente al arrancar la
     * aplicación.
     *
     * @param stage escenario principal que proporciona JavaFX y sobre el que se
     *              mostrarán las distintas vistas
     */
    @Override
    public void start(Stage stage) {
        try {
            sessionFactory = SessionFactoryProvider.getSessionFactory();
        } catch (RuntimeException | ExceptionInInitializerError e) {
            // Si el SessionFactory no se puede construir, el static de SessionFactoryProvider
            // falla con un Error (no una RuntimeException): se captura aquí también.
            Throwable causa = (e.getCause() != null) ? e.getCause() : e;
            Alertas.error("No se pudo conectar con la base de datos.\n"
                    + "Revisa hibernate.cfg.xml y que MySQL esté en marcha.\n\n" + causa.getMessage());
            Platform.exit();
            return;
        }

        EmpresaRepository empresaRepo = new EmpresaRepository(sessionFactory);
        OfertaRepository ofertaRepo = new OfertaRepository(sessionFactory);
        EntrevistaRepository entrevistaRepo = new EntrevistaRepository(sessionFactory);
        NotaRepository notaRepo = new NotaRepository(sessionFactory);
        ContactoRepository contactoRepo = new ContactoRepository(sessionFactory);
        EstadisticasRepository estadisticasRepo = new EstadisticasRepository(sessionFactory);

        EmpresaService empresaService = new EmpresaService(sessionFactory, empresaRepo);
        OfertaService ofertaService = new OfertaService(sessionFactory, ofertaRepo, empresaRepo);
        EntrevistaService entrevistaService = new EntrevistaService(sessionFactory, entrevistaRepo, ofertaRepo);
        NotaService notaService = new NotaService(sessionFactory, notaRepo, ofertaRepo);
        ContactoService contactoService = new ContactoService(sessionFactory, contactoRepo, empresaRepo);
        EstadisticasService estadisticasService = new EstadisticasService(sessionFactory, estadisticasRepo);
        CsvImportService importService = new CsvImportService(sessionFactory, empresaRepo, ofertaRepo);

        SceneNavigator.setStage(stage);
        SceneNavigator.setServicios(ofertaService, empresaService, entrevistaService,
                notaService, contactoService, estadisticasService, importService);
        SceneNavigator.navigateTo("ofertas-view.fxml", "Candidaturas");
        stage.setMinWidth(900);
        stage.setMinHeight(600);
        stage.show();
    }

    /**
     * Cierra el {@code SessionFactory} al salir de la aplicación.
     */
    @Override
    public void stop() {
        if (sessionFactory != null && sessionFactory.isOpen()) {
            sessionFactory.close();
        }
    }
}
