package ui.controller;

import com.mycompany.proyect.Aeropuerto;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.util.StringConverter;
import ui.MainApp;
import ui.services.RouteService;

import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

/**
 * Controlador para la búsqueda de rutas óptimas
 */
public class RouteSearchController implements Initializable {
    
    @FXML private ComboBox<Aeropuerto> originCombo;
    @FXML private ComboBox<Aeropuerto> destinationCombo;
    @FXML private ComboBox<RouteService.WeightCriteria> criteriaCombo;
    @FXML private Button searchButton;
    @FXML private Button highlightButton;
    @FXML private Button clearButton;
    @FXML private Label routeStatusLabel;
    @FXML private Label routePathLabel;
    @FXML private Label routeDistanceLabel;
    @FXML private TableView<RouteStepRow> routeTable;
    @FXML private TableColumn<RouteStepRow, Integer> stepColumn;
    @FXML private TableColumn<RouteStepRow, String> airportCodeColumn;
    @FXML private TableColumn<RouteStepRow, String> airportNameColumn;
    @FXML private TableColumn<RouteStepRow, String> cityCountryColumn;
    
    private final ObservableList<RouteStepRow> routeData = FXCollections.observableArrayList();
    private RouteService.RouteResult currentResult = null;
    
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        setupComboBoxes();
        setupTable();
        setupButtons();
        refreshAirportData();
    }
    
    private void setupComboBoxes() {
        // Configurar convertidor para aeropuertos
        StringConverter<Aeropuerto> airportConverter = new StringConverter<Aeropuerto>() {
            @Override
            public String toString(Aeropuerto airport) {
                return airport != null ? airport.getCodigo() + " - " + airport.getNombre() : "";
            }
            
            @Override
            public Aeropuerto fromString(String string) {
                return null;
            }
        };
        
        originCombo.setConverter(airportConverter);
        destinationCombo.setConverter(airportConverter);
        
        // Configurar criterios de peso
        criteriaCombo.getItems().addAll(RouteService.WeightCriteria.values());
        criteriaCombo.setValue(RouteService.WeightCriteria.DISTANCE);
        
        // Configurar convertidor para criterios
        criteriaCombo.setConverter(new StringConverter<RouteService.WeightCriteria>() {
            @Override
            public String toString(RouteService.WeightCriteria criteria) {
                return criteria != null ? criteria.getDisplayName() : "";
            }
            
            @Override
            public RouteService.WeightCriteria fromString(String string) {
                return null;
            }
        });
        
        // Listeners para validación
        originCombo.setOnAction(e -> validateSelection());
        destinationCombo.setOnAction(e -> validateSelection());
    }
    
    private void setupTable() {
        // Configurar columnas
        stepColumn.setCellValueFactory(new PropertyValueFactory<>("step"));
        airportCodeColumn.setCellValueFactory(new PropertyValueFactory<>("airportCode"));
        airportNameColumn.setCellValueFactory(new PropertyValueFactory<>("airportName"));
        cityCountryColumn.setCellValueFactory(new PropertyValueFactory<>("cityCountry"));
        
        // Configurar tabla
        routeTable.setItems(routeData);
        
        // Estilo personalizado para la primera y última fila
        routeTable.setRowFactory(tv -> new TableRow<RouteStepRow>() {
            @Override
            protected void updateItem(RouteStepRow item, boolean empty) {
                super.updateItem(item, empty);
                
                if (empty || item == null) {
                    setStyle("");
                } else {
                    if (item.getStep() == 1) {
                        setStyle("-fx-background-color: #e8f5e8;"); // Verde claro para origen
                    } else if (item.getStep() == routeData.size()) {
                        setStyle("-fx-background-color: #ffe8e8;"); // Rojo claro para destino
                    } else {
                        setStyle("-fx-background-color: #f0f8ff;"); // Azul claro para escalas
                    }
                }
            }
        });
    }
    
    private void setupButtons() {
        // Inicialmente deshabilitar botones
        highlightButton.setDisable(true);
        
        // Configurar estado de botón de búsqueda
        validateSelection();
    }
    
    private void validateSelection() {
        boolean canSearch = originCombo.getValue() != null && 
                           destinationCombo.getValue() != null &&
                           !originCombo.getValue().equals(destinationCombo.getValue());
        
        searchButton.setDisable(!canSearch);
        
        if (originCombo.getValue() != null && destinationCombo.getValue() != null &&
            originCombo.getValue().equals(destinationCombo.getValue())) {
            routeStatusLabel.setText("El aeropuerto de origen y destino no pueden ser el mismo");
            routeStatusLabel.setStyle("-fx-text-fill: #c0392b;");
        }
    }
    
    private void refreshAirportData() {
        List<Aeropuerto> airports = MainApp.getAirportService().getAllAirports();
        
        Aeropuerto selectedOrigin = originCombo.getValue();
        Aeropuerto selectedDestination = destinationCombo.getValue();
        
        originCombo.getItems().clear();
        destinationCombo.getItems().clear();
        
        originCombo.getItems().addAll(airports);
        destinationCombo.getItems().addAll(airports);
        
        // Restaurar selecciones si son válidas
        if (selectedOrigin != null && airports.contains(selectedOrigin)) {
            originCombo.setValue(selectedOrigin);
        }
        if (selectedDestination != null && airports.contains(selectedDestination)) {
            destinationCombo.setValue(selectedDestination);
        }
        
        validateSelection();
    }
    
    // === MANEJADORES DE EVENTOS ===
    
    @FXML
    private void handleSearch() {
        Aeropuerto origin = originCombo.getValue();
        Aeropuerto destination = destinationCombo.getValue();
        RouteService.WeightCriteria criteria = criteriaCombo.getValue();
        
        if (origin == null || destination == null) return;
        
        // Actualizar UI
        routeStatusLabel.setText("Buscando ruta...");
        routeStatusLabel.setStyle("-fx-text-fill: #f39c12;");
        searchButton.setDisable(true);
        
        try {
            // Buscar ruta
            currentResult = MainApp.getRouteService().findShortestRoute(
                origin.getCodigo(), destination.getCodigo(), criteria
            );
            
            // Mostrar resultados
            displayResults();
            
        } catch (Exception e) {
            currentResult = null;
            routeStatusLabel.setText("Error durante la búsqueda: " + e.getMessage());
            routeStatusLabel.setStyle("-fx-text-fill: #c0392b;");
            e.printStackTrace();
        } finally {
            searchButton.setDisable(false);
        }
    }
    
    @FXML
    private void handleHighlight() {
        if (currentResult != null && currentResult.isSuccess()) {
            // Comunicar con el Dashboard para resaltar la ruta
            ui.controller.DashboardController dashboardController = MainApp.getDashboardController();
            if (dashboardController != null) {
                dashboardController.highlightRoute(currentResult.getPath());
                
                Alert info = new Alert(Alert.AlertType.INFORMATION);
                info.setTitle("Ruta resaltada");
                info.setHeaderText("Ruta resaltada en el grafo");
                info.setContentText("La ruta se ha resaltado en la vista del grafo principal.\n" +
                    "Vaya al Dashboard para visualizar la ruta completa.\n\n" +
                    "Ruta: " + currentResult.getFormattedPath());
                info.showAndWait();
            } else {
                Alert warning = new Alert(Alert.AlertType.WARNING);
                warning.setTitle("Error de comunicación");
                warning.setHeaderText("No se pudo resaltar la ruta");
                warning.setContentText("No se pudo comunicar con la vista del grafo principal.");
                warning.showAndWait();
            }
        }
    }
    
    @FXML
    private void handleClear() {
        // Limpiar resultados
        currentResult = null;
        routeData.clear();
        
        // Resetear etiquetas
        routeStatusLabel.setText("Ingrese origen y destino para buscar una ruta");
        routeStatusLabel.setStyle("-fx-text-fill: #7f8c8d;");
        routePathLabel.setText("");
        routeDistanceLabel.setText("");
        
        // Deshabilitar botón de resaltado
        highlightButton.setDisable(true);
        
        // Limpiar selecciones (opcional)
        // originCombo.setValue(null);
        // destinationCombo.setValue(null);
    }
    
    // === MÉTODOS AUXILIARES ===
    
    private void displayResults() {
        if (currentResult == null) return;
        
        if (currentResult.isSuccess()) {
            displaySuccessfulRoute();
        } else {
            displayRouteError();
        }
    }
    
    private void displaySuccessfulRoute() {
        // Actualizar etiquetas de estado
        routeStatusLabel.setText("Ruta encontrada exitosamente");
        routeStatusLabel.setStyle("-fx-text-fill: #27ae60;");
        
        routePathLabel.setText("Ruta: " + currentResult.getFormattedPath());
        
        String criteria = criteriaCombo.getValue().getDisplayName();
        routeDistanceLabel.setText(criteria + " total: " + currentResult.getTotalWeight() + " unidades");
        
        // Llenar tabla con los pasos de la ruta
        routeData.clear();
        List<Aeropuerto> path = currentResult.getPath();
        
        for (int i = 0; i < path.size(); i++) {
            Aeropuerto airport = path.get(i);
            routeData.add(new RouteStepRow(i + 1, airport));
        }
        
        // Habilitar botón de resaltado
        highlightButton.setDisable(false);
    }
    
    private void displayRouteError() {
        routeStatusLabel.setText("No se encontró ruta: " + currentResult.getMessage());
        routeStatusLabel.setStyle("-fx-text-fill: #c0392b;");
        
        routePathLabel.setText("");
        routeDistanceLabel.setText("");
        
        routeData.clear();
        highlightButton.setDisable(true);
    }
    
    // === CLASE INTERNA PARA DATOS DE TABLA ===
    
    public static class RouteStepRow {
        private final int step;
        private final Aeropuerto airport;
        
        public RouteStepRow(int step, Aeropuerto airport) {
            this.step = step;
            this.airport = airport;
        }
        
        public int getStep() { return step; }
        public String getAirportCode() { return airport.getCodigo(); }
        public String getAirportName() { return airport.getNombre(); }
        public String getCityCountry() { return airport.getCiudad() + ", " + airport.getPais(); }
    }
}
