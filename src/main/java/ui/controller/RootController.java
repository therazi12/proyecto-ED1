package ui.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.MenuItem;
import javafx.scene.layout.StackPane;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import ui.MainApp;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

/**
 * Controlador principal de la aplicación - maneja la navegación y menús
 */
public class RootController implements Initializable {
    
    @FXML private MenuItem loadMenuItem;
    @FXML private MenuItem saveMenuItem;
    @FXML private MenuItem exitMenuItem;
    @FXML private MenuItem dashboardMenuItem;
    @FXML private MenuItem airportsMenuItem;
    @FXML private MenuItem flightsMenuItem;
    @FXML private MenuItem routeSearchMenuItem;
    @FXML private MenuItem statsMenuItem;
    @FXML private MenuItem aboutMenuItem;
    @FXML private StackPane contentPane;
    
    private MainApp mainApp;
    
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // Mostrar dashboard por defecto
        showDashboard();
    }
    
    public void setMainApp(MainApp mainApp) {
        this.mainApp = mainApp;
    }
    
    private Stage getStage() {
        return mainApp != null ? mainApp.getPrimaryStage() : null;
    }
    
    // === MANEJADORES DE MENÚ - ARCHIVO ===
    
    @FXML
    private void handleLoad() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Cargar datos de aeropuertos y vuelos");
        fileChooser.getExtensionFilters().addAll(
            new FileChooser.ExtensionFilter("Archivos CSV", "*.csv"),
            new FileChooser.ExtensionFilter("Todos los archivos", "*.*")
        );
        
        File file = fileChooser.showOpenDialog(getStage());
        if (file != null) {
            boolean success = MainApp.getPersistenceService().loadFromFile(file);
            
            Alert alert = new Alert(success ? Alert.AlertType.INFORMATION : Alert.AlertType.ERROR);
            alert.setTitle(success ? "Carga exitosa" : "Error de carga");
            alert.setHeaderText(null);
            alert.setContentText(success ? 
                "Los datos se cargaron correctamente desde: " + file.getName() :
                "No se pudieron cargar los datos desde el archivo seleccionado");
            alert.showAndWait();
            
            if (success) {
                // Actualizar todas las vistas
                refreshCurrentView();
            }
        }
    }
    
    @FXML
    private void handleSave() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Guardar datos de aeropuertos y vuelos");
        fileChooser.getExtensionFilters().add(
            new FileChooser.ExtensionFilter("Archivos CSV", "*.csv")
        );
        fileChooser.setInitialFileName("aeropuertos_vuelos.csv");
        
        File file = fileChooser.showSaveDialog(getStage());
        if (file != null) {
            boolean success = MainApp.getPersistenceService().saveToFile(file);
            
            Alert alert = new Alert(success ? Alert.AlertType.INFORMATION : Alert.AlertType.ERROR);
            alert.setTitle(success ? "Guardado exitoso" : "Error de guardado");
            alert.setHeaderText(null);
            alert.setContentText(success ? 
                "Los datos se guardaron correctamente en: " + file.getName() :
                "No se pudieron guardar los datos en el archivo seleccionado");
            alert.showAndWait();
        }
    }
    
    @FXML
    private void handleExit() {
        if (getStage() != null) {
            getStage().close();
        }
    }
    
    // === MANEJADORES DE MENÚ - VER ===
    
    @FXML
    private void showDashboard() {
        loadView("/ui/view/DashboardView.fxml");
    }
    
    @FXML
    private void showAirports() {
        loadView("/ui/view/AirportsView.fxml");
    }
    
    @FXML
    private void showFlights() {
        loadView("/ui/view/FlightsView.fxml");
    }
    
    @FXML
    private void showRouteSearch() {
        loadView("/ui/view/RouteSearchView.fxml");
    }
    
    @FXML
    private void showStats() {
        loadView("/ui/view/StatsView.fxml");
    }
    
    // === MANEJADORES DE MENÚ - AYUDA ===
    
    @FXML
    private void showAbout() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Acerca de");
        alert.setHeaderText("Sistema de Gestión de Vuelos - Aeropuertos");
        alert.setContentText(
            "Versión 1.0\n\n" +
            "Sistema desarrollado en JavaFX para la gestión de aeropuertos y vuelos.\n" +
            "Implementa algoritmos de grafos dirigidos y búsqueda de rutas óptimas con Dijkstra.\n\n" +
            "Características principales:\n" +
            "• Gestión CRUD de aeropuertos y vuelos\n" +
            "• Visualización gráfica del grafo de conexiones\n" +
            "• Búsqueda de rutas óptimas (Dijkstra)\n" +
            "• Estadísticas y análisis del sistema\n" +
            "• Persistencia de datos en archivos CSV\n\n" +
            "Desarrollado con JavaFX, siguiendo patrones MVC y buenas prácticas de arquitectura."
        );
        alert.showAndWait();
    }
    
    // === MÉTODOS AUXILIARES ===
    
    private void loadView(String fxmlPath) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Node view = loader.load();
            
            contentPane.getChildren().clear();
            contentPane.getChildren().add(view);
            
        } catch (IOException e) {
            System.err.println("Error cargando vista: " + fxmlPath);
            e.printStackTrace();
            
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error de aplicación");
            alert.setHeaderText("No se pudo cargar la vista");
            alert.setContentText("Ha ocurrido un error al cargar la vista solicitada: " + fxmlPath);
            alert.showAndWait();
        }
    }
    
    private void refreshCurrentView() {
        // Recargar la vista actual para reflejar los cambios
        if (!contentPane.getChildren().isEmpty()) {
            Node currentView = contentPane.getChildren().get(0);
            
            // Identificar la vista actual y recargarla
            String currentViewClass = currentView.getUserData() != null ? 
                currentView.getUserData().toString() : "";
            
            // Por simplicidad, recargar dashboard
            showDashboard();
        }
    }
}
