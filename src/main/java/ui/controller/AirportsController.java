package ui.controller;

import com.mycompany.proyect.Aeropuerto;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.FileChooser;
import javafx.stage.Modality;
import javafx.stage.Stage;
import ui.MainApp;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.util.Optional;
import java.util.ResourceBundle;

/**
 * Controlador para la gestión de aeropuertos
 */
public class AirportsController implements Initializable {
    
    @FXML private Button addButton;
    @FXML private Button editButton;
    @FXML private Button deleteButton;
    @FXML private Button exportButton;
    @FXML private TableView<AirportRow> airportsTable;
    @FXML private TableColumn<AirportRow, String> codeColumn;
    @FXML private TableColumn<AirportRow, String> nameColumn;
    @FXML private TableColumn<AirportRow, String> cityColumn;
    @FXML private TableColumn<AirportRow, String> countryColumn;
    @FXML private TableColumn<AirportRow, Integer> outFlightsColumn;
    @FXML private TableColumn<AirportRow, Integer> inFlightsColumn;
    @FXML private Label statusLabel;
    @FXML private Label countLabel;
    
    private final ObservableList<AirportRow> airportData = FXCollections.observableArrayList();
    
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        setupTable();
        setupSelectionHandling();
        refreshData();
    }
    
    private void setupTable() {
        // Configurar columnas
        codeColumn.setCellValueFactory(new PropertyValueFactory<>("code"));
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        cityColumn.setCellValueFactory(new PropertyValueFactory<>("city"));
        countryColumn.setCellValueFactory(new PropertyValueFactory<>("country"));
        outFlightsColumn.setCellValueFactory(new PropertyValueFactory<>("outFlights"));
        inFlightsColumn.setCellValueFactory(new PropertyValueFactory<>("inFlights"));
        
        // Configurar tabla
        airportsTable.setItems(airportData);
        airportsTable.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);
        
        // Permitir selección de filas completas
        airportsTable.setRowFactory(tv -> {
            TableRow<AirportRow> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2 && !row.isEmpty()) {
                    handleEdit();
                }
            });
            return row;
        });
    }
    
    private void setupSelectionHandling() {
        // Habilitar/deshabilitar botones según la selección
        airportsTable.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            boolean hasSelection = newVal != null;
            editButton.setDisable(!hasSelection);
            deleteButton.setDisable(!hasSelection);
        });
    }
    
    private void refreshData() {
        airportData.clear();
        
        for (Aeropuerto airport : MainApp.getAirportService().getAllAirports()) {
            int outFlights = MainApp.getAirportService().getOutDegree(airport);
            int inFlights = MainApp.getAirportService().getInDegree(airport);
            
            airportData.add(new AirportRow(airport, outFlights, inFlights));
        }
        
        updateStatusLabels();
    }
    
    private void updateStatusLabels() {
        int count = airportData.size();
        countLabel.setText("Total: " + count + " aeropuertos");
        statusLabel.setText("Datos actualizados");
    }
    
    // === MANEJADORES DE EVENTOS ===
    
    @FXML
    private void handleAdd() {
        showAirportDialog(null);
    }
    
    @FXML
    private void handleEdit() {
        AirportRow selected = airportsTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            showAirportDialog(selected.getAirport());
        }
    }
    
    @FXML
    private void handleDelete() {
        AirportRow selected = airportsTable.getSelectionModel().getSelectedItem();
        if (selected == null) return;
        
        Aeropuerto airport = selected.getAirport();
        
        // Confirmar eliminación
        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Confirmar eliminación");
        confirmation.setHeaderText("Eliminar aeropuerto");
        confirmation.setContentText(
            "¿Está seguro de que desea eliminar el aeropuerto?\n\n" +
            "Código: " + airport.getCodigo() + "\n" +
            "Nombre: " + airport.getNombre() + "\n\n" +
            "ADVERTENCIA: Se eliminarán todos los vuelos relacionados con este aeropuerto."
        );
        
        Optional<ButtonType> result = confirmation.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            boolean success = MainApp.getAirportService().removeAirport(airport.getCodigo());
            
            if (success) {
                refreshData();
                statusLabel.setText("Aeropuerto eliminado: " + airport.getCodigo());
            } else {
                Alert error = new Alert(Alert.AlertType.ERROR);
                error.setTitle("Error");
                error.setHeaderText("No se pudo eliminar el aeropuerto");
                error.setContentText("Ocurrió un error al intentar eliminar el aeropuerto.");
                error.showAndWait();
            }
        }
    }
    
    @FXML
    private void handleExport() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Exportar aeropuertos a CSV");
        fileChooser.getExtensionFilters().add(
            new FileChooser.ExtensionFilter("Archivos CSV", "*.csv")
        );
        fileChooser.setInitialFileName("aeropuertos.csv");
        
        File file = fileChooser.showSaveDialog(addButton.getScene().getWindow());
        if (file != null) {
            boolean success = MainApp.getPersistenceService().exportAirportsToCSV(file);
            
            Alert alert = new Alert(success ? Alert.AlertType.INFORMATION : Alert.AlertType.ERROR);
            alert.setTitle(success ? "Exportación exitosa" : "Error de exportación");
            alert.setHeaderText(null);
            alert.setContentText(success ? 
                "Los aeropuertos se exportaron correctamente a: " + file.getName() :
                "No se pudieron exportar los datos al archivo seleccionado");
            alert.showAndWait();
            
            if (success) {
                statusLabel.setText("Datos exportados a " + file.getName());
            }
        }
    }
    
    // === MÉTODOS AUXILIARES ===
    
    private void showAirportDialog(Aeropuerto airport) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/ui/view/AirportDialog.fxml"));
            Scene scene = new Scene(loader.load());
            
            Stage dialogStage = new Stage();
            dialogStage.setTitle(airport == null ? "Nuevo Aeropuerto" : "Editar Aeropuerto");
            dialogStage.initModality(Modality.APPLICATION_MODAL);
            dialogStage.initOwner((Stage) addButton.getScene().getWindow());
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
                refreshData();
                statusLabel.setText(airport == null ? "Aeropuerto añadido" : "Aeropuerto actualizado");
            }
            
        } catch (IOException e) {
            e.printStackTrace();
            
            Alert error = new Alert(Alert.AlertType.ERROR);
            error.setTitle("Error de aplicación");
            error.setHeaderText("No se pudo abrir el diálogo");
            error.setContentText("Ha ocurrido un error al abrir el formulario de aeropuertos.");
            error.showAndWait();
        }
    }
    
    // === CLASE INTERNA PARA DATOS DE TABLA ===
    
    public static class AirportRow {
        private final Aeropuerto airport;
        private final int outFlights;
        private final int inFlights;
        
        public AirportRow(Aeropuerto airport, int outFlights, int inFlights) {
            this.airport = airport;
            this.outFlights = outFlights;
            this.inFlights = inFlights;
        }
        
        public Aeropuerto getAirport() { return airport; }
        public String getCode() { return airport.getCodigo(); }
        public String getName() { return airport.getNombre(); }
        public String getCity() { return airport.getCiudad(); }
        public String getCountry() { return airport.getPais(); }
        public int getOutFlights() { return outFlights; }
        public int getInFlights() { return inFlights; }
    }
}
