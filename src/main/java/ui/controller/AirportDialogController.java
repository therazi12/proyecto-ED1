package ui.controller;

import com.mycompany.proyect.Aeropuerto;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import ui.MainApp;

import java.net.URL;
import java.util.ResourceBundle;

/**
 * Controlador para el diálogo de aeropuertos (añadir/editar)
 */
public class AirportDialogController implements Initializable {
    
    @FXML private TextField codeField;
    @FXML private TextField nameField;
    @FXML private TextField cityField;
    @FXML private TextField countryField;
    @FXML private VBox validationBox;
    @FXML private Label validationLabel;
    @FXML private Button cancelButton;
    @FXML private Button saveButton;
    
    private Stage dialogStage;
    private Aeropuerto airport;
    private boolean confirmed = false;
    private boolean isEditing = false;
    
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // Ocultar la caja de validación inicialmente
        validationBox.setVisible(false);
        validationBox.setManaged(false);
        
        // Configurar validaciones en tiempo real
        setupValidation();
    }
    
    private void setupValidation() {
        // Convertir código a mayúsculas automáticamente
        codeField.textProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null && !newVal.equals(newVal.toUpperCase())) {
                codeField.setText(newVal.toUpperCase());
            }
        });
        
        // Limitar el código a 3-4 caracteres
        codeField.textProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null && newVal.length() > 4) {
                codeField.setText(newVal.substring(0, 4));
            }
        });
    }
    
    public void setDialogStage(Stage dialogStage) {
        this.dialogStage = dialogStage;
    }
    
    public void setAirport(Aeropuerto airport) {
        this.airport = airport;
        this.isEditing = true;
        
        // Llenar los campos con los datos existentes
        if (airport != null) {
            codeField.setText(airport.getCodigo());
            nameField.setText(airport.getNombre());
            cityField.setText(airport.getCiudad());
            countryField.setText(airport.getPais());
            
            // Deshabilitar el campo código al editar
            codeField.setDisable(true);
        }
    }
    
    public boolean isConfirmed() {
        return confirmed;
    }
    
    @FXML
    private void handleSave() {
        if (validateInput()) {
            String code = codeField.getText().trim().toUpperCase();
            String name = nameField.getText().trim();
            String city = cityField.getText().trim();
            String country = countryField.getText().trim();
            
            if (isEditing) {
                // Actualizar aeropuerto existente
                airport.setNombre(name);
                airport.setCiudad(city);
                airport.setPais(country);
                confirmed = true;
                dialogStage.close();
            } else {
                // Crear nuevo aeropuerto
                boolean success = MainApp.getAirportService().addAirport(code, name, city, country);
                
                if (success) {
                    confirmed = true;
                    dialogStage.close();
                } else {
                    showValidationError("Ya existe un aeropuerto con el código: " + code);
                }
            }
        }
    }
    
    @FXML
    private void handleCancel() {
        confirmed = false;
        dialogStage.close();
    }
    
    private boolean validateInput() {
        String code = codeField.getText().trim();
        String name = nameField.getText().trim();
        String city = cityField.getText().trim();
        String country = countryField.getText().trim();
        
        // Validar campos obligatorios
        if (code.isEmpty()) {
            showValidationError("El código IATA es obligatorio");
            codeField.requestFocus();
            return false;
        }
        
        if (name.isEmpty()) {
            showValidationError("El nombre del aeropuerto es obligatorio");
            nameField.requestFocus();
            return false;
        }
        
        if (city.isEmpty()) {
            showValidationError("La ciudad es obligatoria");
            cityField.requestFocus();
            return false;
        }
        
        if (country.isEmpty()) {
            showValidationError("El país es obligatorio");
            countryField.requestFocus();
            return false;
        }
        
        // Validar formato del código
        if (code.length() < 3 || code.length() > 4) {
            showValidationError("El código IATA debe tener 3 o 4 caracteres");
            codeField.requestFocus();
            return false;
        }
        
        if (!code.matches("[A-Z]{3,4}")) {
            showValidationError("El código IATA solo puede contener letras mayúsculas");
            codeField.requestFocus();
            return false;
        }
        
        // Validar longitud de campos
        if (name.length() > 100) {
            showValidationError("El nombre no puede exceder 100 caracteres");
            nameField.requestFocus();
            return false;
        }
        
        if (city.length() > 50) {
            showValidationError("La ciudad no puede exceder 50 caracteres");
            cityField.requestFocus();
            return false;
        }
        
        if (country.length() > 50) {
            showValidationError("El país no puede exceder 50 caracteres");
            countryField.requestFocus();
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
