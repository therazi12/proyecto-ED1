package ui;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import ui.services.AirportService;
import ui.services.PersistenceService;
import ui.services.RouteService;
import ui.services.StatsService;

/**
 * Aplicación principal JavaFX para el sistema de gestión de vuelos
 */
public class MainApp extends Application {
    
    // Servicios compartidos
    private static AirportService airportService;
    private static RouteService routeService;
    private static StatsService statsService;
    private static PersistenceService persistenceService;
    
    // Referencia al controlador principal del Dashboard
    private static ui.controller.DashboardController dashboardController;
    
    private Stage primaryStage;
    
    @Override
    public void start(Stage stage) throws Exception {
        this.primaryStage = stage;
        
        // Inicializar servicios
        initializeServices();
        
        // Cargar la vista principal
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/ui/view/RootLayout.fxml"));
        Scene scene = new Scene(loader.load(), 1200, 800);
        
        // Aplicar estilos
        scene.getStylesheets().add(getClass().getResource("/ui/styles.css").toExternalForm());
        
        // Configurar ventana principal
        stage.setTitle("Sistema de Gestión de Vuelos - Aeropuertos");
        stage.setScene(scene);
        stage.setMinWidth(800);
        stage.setMinHeight(600);
        stage.show();
        
        // Pasar el stage al controlador principal
        ui.controller.RootController controller = loader.getController();
        controller.setMainApp(this);
    }
    
    private void initializeServices() {
        airportService = new AirportService();
        routeService = new RouteService(airportService);
        statsService = new StatsService(airportService);
        persistenceService = new PersistenceService(airportService);
    }
    
    public Stage getPrimaryStage() {
        return primaryStage;
    }
    
    // Getters para servicios (acceso estático para controladores)
    public static AirportService getAirportService() {
        return airportService;
    }
    
    public static RouteService getRouteService() {
        return routeService;
    }
    
    public static StatsService getStatsService() {
        return statsService;
    }
    
    public static PersistenceService getPersistenceService() {
        return persistenceService;
    }
    
    public static ui.controller.DashboardController getDashboardController() {
        return dashboardController;
    }
    
    public static void setDashboardController(ui.controller.DashboardController controller) {
        dashboardController = controller;
    }
    
    public static void main(String[] args) {
        launch(args);
    }
}
