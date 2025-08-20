package ui.controller;

import com.mycompany.proyect.Aeropuerto;
import com.mycompany.proyect.Vuelo;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.FileChooser;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.util.StringConverter;
import ui.MainApp;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.function.Predicate;

/**
 * Controlador para la gestión de vuelos
 */
public class FlightsController implements Initializable {
    
    @FXML private Button addButton;
    @FXML private Button editButton;
    @FXML private Button deleteButton;
    @FXML private Button exportButton;
    @FXML private ComboBox<Aeropuerto> originFilterCombo;
    @FXML private ComboBox<Aeropuerto> destinationFilterCombo;
    @FXML private Button clearFiltersButton;
    @FXML private TableView<FlightRow> flightsTable;
    @FXML private TableColumn<FlightRow, String> originColumn;
    @FXML private TableColumn<FlightRow, String> destinationColumn;
    @FXML private TableColumn<FlightRow, String> originNameColumn;
    @FXML private TableColumn<FlightRow, String> destinationNameColumn;
    @FXML private TableColumn<FlightRow, String> distanceColumn;
    @FXML private Label statusLabel;
    @FXML private Label countLabel;
    
    private final ObservableList<FlightRow> flightData = FXCollections.observableArrayList();
    private FilteredList<FlightRow> filteredData;
    
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        setupTable();
        setupFilters();
        setupSelectionHandling();
        refreshData();
    }
    
    private void setupTable() {
        // Configurar columnas
        originColumn.setCellValueFactory(new PropertyValueFactory<>("originCode"));
        destinationColumn.setCellValueFactory(new PropertyValueFactory<>("destinationCode"));
        originNameColumn.setCellValueFactory(new PropertyValueFactory<>("originName"));
        destinationNameColumn.setCellValueFactory(new PropertyValueFactory<>("destinationName"));
        distanceColumn.setCellValueFactory(new PropertyValueFactory<>("distance"));
        
        // Configurar tabla con datos filtrados
        filteredData = new FilteredList<>(flightData, p -> true);
        flightsTable.setItems(filteredData);
        flightsTable.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);
        
        // Permitir selección de filas completas
        flightsTable.setRowFactory(tv -> {
            TableRow<FlightRow> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2 && !row.isEmpty()) {
                    handleEdit();
                }
            });
            return row;
        });
    }
    
    private void setupFilters() {
        // Configurar convertidor para ComboBox
        StringConverter<Aeropuerto> converter = new StringConverter<Aeropuerto>() {
            @Override
            public String toString(Aeropuerto airport) {
                return airport != null ? airport.getCodigo() + " - " + airport.getNombre() : "";
            }
            
            @Override
            public Aeropuerto fromString(String string) {
                return null;
            }
        };
        
        originFilterCombo.setConverter(converter);
        destinationFilterCombo.setConverter(converter);
        
        // Agregar listeners para filtros
        originFilterCombo.setOnAction(e -> applyFilters());
        destinationFilterCombo.setOnAction(e -> applyFilters());
    }
    
    private void setupSelectionHandling() {
        // Habilitar/deshabilitar botones según la selección
        flightsTable.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            boolean hasSelection = newVal != null;
            editButton.setDisable(!hasSelection);
            deleteButton.setDisable(!hasSelection);
        });
    }
    
    private void refreshData() {
        flightData.clear();
        
        for (Vuelo flight : MainApp.getAirportService().getAllFlights()) {
            flightData.add(new FlightRow(flight));
        }
        
        // Actualizar opciones de filtros
        updateFilterOptions();
        updateStatusLabels();
    }
    
    private void updateFilterOptions() {
        Aeropuerto selectedOrigin = originFilterCombo.getValue();
        Aeropuerto selectedDestination = destinationFilterCombo.getValue();
        
        originFilterCombo.getItems().clear();
        destinationFilterCombo.getItems().clear();
        
        // Agregar opción "Todos"
        originFilterCombo.getItems().add(null);
        destinationFilterCombo.getItems().add(null);
        
        // Agregar aeropuertos
        for (Aeropuerto airport : MainApp.getAirportService().getAllAirports()) {
            originFilterCombo.getItems().add(airport);
            destinationFilterCombo.getItems().add(airport);
        }
        
        // Restaurar selecciones
        if (selectedOrigin != null && originFilterCombo.getItems().contains(selectedOrigin)) {
            originFilterCombo.setValue(selectedOrigin);
        }
        if (selectedDestination != null && destinationFilterCombo.getItems().contains(selectedDestination)) {
            destinationFilterCombo.setValue(selectedDestination);
        }
    }
    
    private void applyFilters() {
        Aeropuerto originFilter = originFilterCombo.getValue();
        Aeropuerto destinationFilter = destinationFilterCombo.getValue();
        
        filteredData.setPredicate(createFilterPredicate(originFilter, destinationFilter));
        updateStatusLabels();
    }
    
    private Predicate<FlightRow> createFilterPredicate(Aeropuerto originFilter, Aeropuerto destinationFilter) {
        return flightRow -> {
            boolean matchesOrigin = originFilter == null || 
                flightRow.getFlight().getOrigen().equals(originFilter);
            boolean matchesDestination = destinationFilter == null || 
                flightRow.getFlight().getDestino().equals(destinationFilter);
            return matchesOrigin && matchesDestination;
        };
    }
    
    private void updateStatusLabels() {
        int total = flightData.size();
        int filtered = filteredData.size();
        
        if (total == filtered) {
            countLabel.setText("Total: " + total + " vuelos");
        } else {
            countLabel.setText("Mostrando: " + filtered + " de " + total + " vuelos");
        }
        
        statusLabel.setText("Datos actualizados");
    }
    
    // === MANEJADORES DE EVENTOS ===
    
    @FXML
    private void handleAdd() {
        showFlightDialog(null, null);
    }
    
    @FXML
    private void handleEdit() {
        FlightRow selected = flightsTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            Vuelo flight = selected.getFlight();
            showFlightDialog(flight.getOrigen().getCodigo(), flight.getDestino().getCodigo());
        }
    }
    
    @FXML
    private void handleDelete() {
        FlightRow selected = flightsTable.getSelectionModel().getSelectedItem();
        if (selected == null) return;
        
        Vuelo flight = selected.getFlight();
        
        // Confirmar eliminación
        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Confirmar eliminación");
        confirmation.setHeaderText("Eliminar vuelo");
        confirmation.setContentText(
            "¿Está seguro de que desea eliminar el vuelo?\n\n" +
            "Origen: " + flight.getOrigen().getCodigo() + " - " + flight.getOrigen().getNombre() + "\n" +
            "Destino: " + flight.getDestino().getCodigo() + " - " + flight.getDestino().getNombre() + "\n" +
            "Distancia/Peso: " + flight.getPeso()
        );
        
        Optional<ButtonType> result = confirmation.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            boolean success = MainApp.getAirportService().removeFlight(
                flight.getOrigen().getCodigo(), 
                flight.getDestino().getCodigo()
            );
            
            if (success) {
                refreshData();
                statusLabel.setText("Vuelo eliminado: " + flight.getOrigen().getCodigo() + 
                    " → " + flight.getDestino().getCodigo());
            } else {
                Alert error = new Alert(Alert.AlertType.ERROR);
                error.setTitle("Error");
                error.setHeaderText("No se pudo eliminar el vuelo");
                error.setContentText("Ocurrió un error al intentar eliminar el vuelo.");
                error.showAndWait();
            }
        }
    }
    
    @FXML
    private void handleExport() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Exportar vuelos a CSV");
        fileChooser.getExtensionFilters().add(
            new FileChooser.ExtensionFilter("Archivos CSV", "*.csv")
        );
        fileChooser.setInitialFileName("vuelos.csv");
        
        File file = fileChooser.showSaveDialog(addButton.getScene().getWindow());
        if (file != null) {
            boolean success = MainApp.getPersistenceService().exportFlightsToCSV(file);
            
            Alert alert = new Alert(success ? Alert.AlertType.INFORMATION : Alert.AlertType.ERROR);
            alert.setTitle(success ? "Exportación exitosa" : "Error de exportación");
            alert.setHeaderText(null);
            alert.setContentText(success ? 
                "Los vuelos se exportaron correctamente a: " + file.getName() :
                "No se pudieron exportar los datos al archivo seleccionado");
            alert.showAndWait();
            
            if (success) {
                statusLabel.setText("Datos exportados a " + file.getName());
            }
        }
    }
    
    @FXML
    private void handleClearFilters() {
        originFilterCombo.setValue(null);
        destinationFilterCombo.setValue(null);
        applyFilters();
    }
    
    // === MÉTODOS AUXILIARES ===
    
    private void showFlightDialog(String originCode, String destinationCode) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/ui/view/FlightDialog.fxml"));
            Scene scene = new Scene(loader.load());
            
            Stage dialogStage = new Stage();
            dialogStage.setTitle("Nuevo Vuelo");
            dialogStage.initModality(Modality.APPLICATION_MODAL);
            dialogStage.initOwner((Stage) addButton.getScene().getWindow());
            dialogStage.setScene(scene);
            dialogStage.setResizable(false);
            
            // Configurar el controlador del diálogo
            FlightDialogController controller = loader.getController();
            controller.setDialogStage(dialogStage);
            if (originCode != null) controller.setOrigin(originCode);
            if (destinationCode != null) controller.setDestination(destinationCode);
            
            dialogStage.showAndWait();
            
            // Si se guardó correctamente, actualizar la vista
            if (controller.isConfirmed()) {
                refreshData();
                statusLabel.setText("Vuelo añadido");
            }
            
        } catch (IOException e) {
            e.printStackTrace();
            
            Alert error = new Alert(Alert.AlertType.ERROR);
            error.setTitle("Error de aplicación");
            error.setHeaderText("No se pudo abrir el diálogo");
            error.setContentText("Ha ocurrido un error al abrir el formulario de vuelos.");
            error.showAndWait();
        }
    }
    
    // === CLASE INTERNA PARA DATOS DE TABLA ===
    
    public static class FlightRow {
        private final Vuelo flight;
        
        public FlightRow(Vuelo flight) {
            this.flight = flight;
        }
        
        public Vuelo getFlight() { return flight; }
        public String getOriginCode() { return flight.getOrigen().getCodigo(); }
        public String getDestinationCode() { return flight.getDestino().getCodigo(); }
        public String getOriginName() { return flight.getOrigen().getNombre(); }
        public String getDestinationName() { return flight.getDestino().getNombre(); }
        public String getDistance() { return String.format("%.0f", flight.getPeso()); }
    }
}
