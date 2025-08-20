package ui.controller;

import com.mycompany.proyect.Aeropuerto;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.StringConverter;
import ui.MainApp;

import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

/**
 * Controlador para el diálogo de vuelos (añadir/editar)
 */
public class FlightDialogController implements Initializable {
    
    @FXML private ComboBox<Aeropuerto> originCombo;
    @FXML private ComboBox<Aeropuerto> destinationCombo;
    @FXML private TextField weightField;
    @FXML private VBox validationBox;
    @FXML private Label validationLabel;
    @FXML private Button cancelButton;
    @FXML private Button saveButton;
    
    private Stage dialogStage;
    private boolean confirmed = false;
    
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // Ocultar la caja de validación inicialmente
        validationBox.setVisible(false);
        validationBox.setManaged(false);
        
        setupComboBoxes();
        setupValidation();
    }
    
    private void setupComboBoxes() {
        // Configurar convertidor para mostrar códigos de aeropuertos en los ComboBox
        StringConverter<Aeropuerto> converter = new StringConverter<Aeropuerto>() {
            @Override
            public String toString(Aeropuerto airport) {
                return airport != null ? airport.getCodigo() + " - " + airport.getNombre() : "";
            }
            
            @Override
            public Aeropuerto fromString(String string) {
                // No necesario para ComboBox de solo lectura
                return null;
            }
        };
        
        originCombo.setConverter(converter);
        destinationCombo.setConverter(converter);
        
        // Cargar aeropuertos
        refreshAirports();
        
        // Evitar que se seleccione el mismo aeropuerto para origen y destino
        originCombo.setOnAction(e -> validateSameAirport());
        destinationCombo.setOnAction(e -> validateSameAirport());
    }
    
    private void refreshAirports() {
        List<Aeropuerto> airports = MainApp.getAirportService().getAllAirports();
        
        Aeropuerto selectedOrigin = originCombo.getValue();
        Aeropuerto selectedDestination = destinationCombo.getValue();
        
        originCombo.getItems().clear();
        destinationCombo.getItems().clear();
        
        originCombo.getItems().addAll(airports);
        destinationCombo.getItems().addAll(airports);
        
        // Restaurar selecciones si siguen siendo válidas
        if (selectedOrigin != null && airports.contains(selectedOrigin)) {
            originCombo.setValue(selectedOrigin);
        }
        if (selectedDestination != null && airports.contains(selectedDestination)) {
            destinationCombo.setValue(selectedDestination);
        }
    }
    
    private void setupValidation() {
        // Validación numérica para el peso
        weightField.textProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null && !newVal.matches("\\d*\\.?\\d*")) {
                weightField.setText(oldVal);
            }
        });
    }
    
    private void validateSameAirport() {
        Aeropuerto origin = originCombo.getValue();
        Aeropuerto destination = destinationCombo.getValue();
        
        if (origin != null && destination != null && origin.equals(destination)) {
            showValidationError("El aeropuerto de origen y destino no pueden ser el mismo");
        } else {
            hideValidationError();
        }
    }
    
    public void setDialogStage(Stage dialogStage) {
        this.dialogStage = dialogStage;
    }
    
    public void setOrigin(String originCode) {
        if (originCode != null) {
            Aeropuerto airport = MainApp.getAirportService().findAirport(originCode);
            if (airport != null) {
                originCombo.setValue(airport);
            }
        }
    }
    
    public void setDestination(String destinationCode) {
        if (destinationCode != null) {
            Aeropuerto airport = MainApp.getAirportService().findAirport(destinationCode);
            if (airport != null) {
                destinationCombo.setValue(airport);
            }
        }
    }
    
    public boolean isConfirmed() {
        return confirmed;
    }
    
    @FXML
    private void handleSave() {
        if (validateInput()) {
            Aeropuerto origin = originCombo.getValue();
            Aeropuerto destination = destinationCombo.getValue();
            int weight = (int) Double.parseDouble(weightField.getText().trim());
            
            String flightData = "Vuelo " + origin.getCodigo() + "-" + destination.getCodigo();
            boolean success = MainApp.getAirportService().addFlight(
                origin.getCodigo(), 
                destination.getCodigo(), 
                weight, 
                flightData
            );
            
            if (success) {
                confirmed = true;
                dialogStage.close();
            } else {
                showValidationError("Ya existe un vuelo entre estos aeropuertos o uno de los aeropuertos no existe");
            }
        }
    }
    
    @FXML
    private void handleCancel() {
        confirmed = false;
        dialogStage.close();
    }
    
    private boolean validateInput() {
        // Validar aeropuerto origen
        if (originCombo.getValue() == null) {
            showValidationError("Debe seleccionar un aeropuerto de origen");
            originCombo.requestFocus();
            return false;
        }
        
        // Validar aeropuerto destino
        if (destinationCombo.getValue() == null) {
            showValidationError("Debe seleccionar un aeropuerto de destino");
            destinationCombo.requestFocus();
            return false;
        }
        
        // Validar que no sean el mismo aeropuerto
        if (originCombo.getValue().equals(destinationCombo.getValue())) {
            showValidationError("El aeropuerto de origen y destino no pueden ser el mismo");
            destinationCombo.requestFocus();
            return false;
        }
        
        // Validar peso
        String weightText = weightField.getText().trim();
        if (weightText.isEmpty()) {
            showValidationError("El peso/distancia es obligatorio");
            weightField.requestFocus();
            return false;
        }
        
        try {
            double weight = Double.parseDouble(weightText);
            if (weight <= 0) {
                showValidationError("El peso/distancia debe ser un número positivo");
                weightField.requestFocus();
                return false;
            }
            if (weight > 50000) {
                showValidationError("El peso/distancia no puede exceder 50,000 unidades");
                weightField.requestFocus();
                return false;
            }
        } catch (NumberFormatException e) {
            showValidationError("El peso/distancia debe ser un número válido");
            weightField.requestFocus();
            return false;
        }
        
        // Si llegamos aquí, todo está válido
        hideValidationError();
        return true;
    }
    
    private void showValidationError(String message) {
        validationLabel.setText(message);
        validationBox.setVisible(true);
        validationBox.setManaged(true);
    }
    
    private void hideValidationError() {
        validationBox.setVisible(false);
        validationBox.setManaged(false);
    }
}
