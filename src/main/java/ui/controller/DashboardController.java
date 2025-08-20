package ui.controller;

import com.mycompany.proyect.Aeropuerto;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import ui.MainApp;
import ui.components.GraphCanvas;
import ui.services.RouteService;

import java.io.IOException;
import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

/**
 * Controlador para la vista Dashboard - vista principal con el grafo
 */
public class DashboardController implements Initializable {
    
    @FXML private ComboBox<RouteService.WeightCriteria> weightCriteriaCombo;
    @FXML private Button recalculateButton;
    @FXML private Button centerButton;
    @FXML private ScrollPane graphScrollPane;
    @FXML private StackPane graphContainer;
    @FXML private VBox summaryBox;
    @FXML private Label airportCountLabel;
    @FXML private Label flightCountLabel;
    @FXML private Button refreshButton;
    @FXML private Button clearHighlightButton;
    @FXML private Button addAirportButton;
    @FXML private Button addFlightButton;
    @FXML private Button searchRouteButton;
    
    private GraphCanvas graphCanvas;
    
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // Registrar este controlador en MainApp para comunicación entre vistas
        MainApp.setDashboardController(this);
        
        setupWeightCriteriaCombo();
        setupGraphCanvas();
        updateSummary();
    }
    
    private void setupWeightCriteriaCombo() {
        weightCriteriaCombo.getItems().addAll(RouteService.WeightCriteria.values());
        weightCriteriaCombo.setValue(RouteService.WeightCriteria.DISTANCE);
    }
    
    private void setupGraphCanvas() {
        graphCanvas = new GraphCanvas(800, 600);
        graphContainer.getChildren().add(graphCanvas);
        
        // Hacer que el canvas se redimensione con el contenedor
        graphCanvas.widthProperty().bind(graphContainer.widthProperty());
        graphCanvas.heightProperty().bind(graphContainer.heightProperty());
        
        // Cargar el grafo inicial
        refreshGraph();
    }
    
    private void refreshGraph() {
        if (graphCanvas != null) {
            graphCanvas.setGraph(MainApp.getAirportService().getGraph());
        }
    }
    
    private void updateSummary() {
        int airportCount = MainApp.getAirportService().getAllAirports().size();
        int flightCount = MainApp.getAirportService().getAllFlights().size();
        
        airportCountLabel.setText("Aeropuertos: " + airportCount);
        flightCountLabel.setText("Vuelos: " + flightCount);
    }
    
    // === MANEJADORES DE EVENTOS ===
    
    @FXML
    private void handleRecalculate() {
        refreshGraph();
        updateSummary();
    }
    
    @FXML
    private void handleCenter() {
        // Centrar en PKX (Beijing Daxing) si existe
        Aeropuerto pkx = MainApp.getAirportService().findAirport("PKX");
        if (pkx != null) {
            // Por ahora solo refrescamos el grafo
            // En una implementación más avanzada, se centraría la vista en PKX
            refreshGraph();
        }
    }
    
    @FXML
    private void handleRefresh() {
        refreshGraph();
        updateSummary();
    }
    
    @FXML
    private void handleClearHighlight() {
        if (graphCanvas != null) {
            graphCanvas.clearHighlight();
        }
    }
    
    @FXML
    private void handleAddAirport() {
        showAirportDialog(null);
    }
    
    @FXML
    private void handleAddFlight() {
        showFlightDialog(null, null);
    }
    
    @FXML
    private void handleSearchRoute() {
        // Navegar a la vista de búsqueda de rutas
        showRouteSearchDialog();
    }
    
    // === MÉTODOS AUXILIARES ===
    
    private void showAirportDialog(Aeropuerto airport) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/ui/view/AirportDialog.fxml"));
            Scene scene = new Scene(loader.load());
            
            Stage dialogStage = new Stage();
            dialogStage.setTitle(airport == null ? "Nuevo Aeropuerto" : "Editar Aeropuerto");
            dialogStage.initModality(Modality.APPLICATION_MODAL);
            dialogStage.initOwner(MainApp.getAirportService() != null ? 
                ((Stage) addAirportButton.getScene().getWindow()) : null);
            dialogStage.setScene(scene);
            dialogStage.setResizable(false);
            
            // Configurar el controlador del diálogo
            AirportDialogController controller = loader.getController();
            controller.setDialogStage(dialogStage);
            if (airport != null) {
                controller.setAirport(airport);
            }
            
            dialogStage.showAndWait();
            
            // Si se guardó correctamente, actualizar la vista
            if (controller.isConfirmed()) {
                refreshGraph();
                updateSummary();
            }
            
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    private void showFlightDialog(String origen, String destino) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/ui/view/FlightDialog.fxml"));
            Scene scene = new Scene(loader.load());
            
            Stage dialogStage = new Stage();
            dialogStage.setTitle("Nuevo Vuelo");
            dialogStage.initModality(Modality.APPLICATION_MODAL);
            dialogStage.initOwner((Stage) addFlightButton.getScene().getWindow());
            dialogStage.setScene(scene);
            dialogStage.setResizable(false);
            
            // Configurar el controlador del diálogo
            FlightDialogController controller = loader.getController();
            controller.setDialogStage(dialogStage);
            if (origen != null) controller.setOrigin(origen);
            if (destino != null) controller.setDestination(destino);
            
            dialogStage.showAndWait();
            
            // Si se guardó correctamente, actualizar la vista
            if (controller.isConfirmed()) {
                refreshGraph();
                updateSummary();
            }
            
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    private void showRouteSearchDialog() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/ui/view/RouteSearchView.fxml"));
            Scene scene = new Scene(loader.load());
            
            Stage dialogStage = new Stage();
            dialogStage.setTitle("Búsqueda de Rutas Óptimas");
            dialogStage.initModality(Modality.APPLICATION_MODAL);
            dialogStage.initOwner((Stage) searchRouteButton.getScene().getWindow());
            dialogStage.setScene(scene);
            dialogStage.setResizable(true);
            dialogStage.setMinWidth(800);
            dialogStage.setMinHeight(600);
            
            dialogStage.showAndWait();
            
        } catch (IOException e) {
            e.printStackTrace();
            javafx.scene.control.Alert alert = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.ERROR);
            alert.setTitle("Error");
            alert.setHeaderText("No se pudo abrir la búsqueda de rutas");
            alert.setContentText("Ha ocurrido un error al cargar la interfaz de búsqueda de rutas.");
            alert.showAndWait();
        }
    }
    
    /**
     * Método público para resaltar una ruta desde otros controladores
     */
    public void highlightRoute(List<Aeropuerto> path) {
        if (graphCanvas != null) {
            graphCanvas.highlightPath(path);
        }
    }
}
