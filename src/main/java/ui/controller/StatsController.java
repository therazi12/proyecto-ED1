package ui.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import ui.MainApp;
import ui.services.StatsService;

import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

/**
 * Controlador para la vista de estadísticas del sistema
 */
public class StatsController implements Initializable {
    
    @FXML private Button refreshButton;
    
    // Etiquetas de resumen general
    @FXML private Label totalAirportsLabel;
    @FXML private Label totalFlightsLabel;
    @FXML private Label avgConnectionsLabel;
    
    // Etiquetas de aeropuerto más conectado
    @FXML private Label mostConnectedCodeLabel;
    @FXML private Label mostConnectedNameLabel;
    @FXML private Label mostConnectedStatsLabel;
    
    // Etiquetas de aeropuerto menos conectado
    @FXML private Label leastConnectedCodeLabel;
    @FXML private Label leastConnectedNameLabel;
    @FXML private Label leastConnectedStatsLabel;
    
    // Tabla de vuelos salientes
    @FXML private TableView<AirportStatsRow> topOutboundTable;
    @FXML private TableColumn<AirportStatsRow, Integer> outRankColumn;
    @FXML private TableColumn<AirportStatsRow, String> outCodeColumn;
    @FXML private TableColumn<AirportStatsRow, String> outNameColumn;
    @FXML private TableColumn<AirportStatsRow, String> outCityColumn;
    @FXML private TableColumn<AirportStatsRow, Integer> outFlightsColumn;
    @FXML private TableColumn<AirportStatsRow, Integer> outTotalColumn;
    
    // Tabla de vuelos entrantes
    @FXML private TableView<AirportStatsRow> topInboundTable;
    @FXML private TableColumn<AirportStatsRow, Integer> inRankColumn;
    @FXML private TableColumn<AirportStatsRow, String> inCodeColumn;
    @FXML private TableColumn<AirportStatsRow, String> inNameColumn;
    @FXML private TableColumn<AirportStatsRow, String> inCityColumn;
    @FXML private TableColumn<AirportStatsRow, Integer> inFlightsColumn;
    @FXML private TableColumn<AirportStatsRow, Integer> inTotalColumn;
    
    private final ObservableList<AirportStatsRow> topOutboundData = FXCollections.observableArrayList();
    private final ObservableList<AirportStatsRow> topInboundData = FXCollections.observableArrayList();
    
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        setupTables();
        refreshStats();
    }
    
    private void setupTables() {
        // Configurar tabla de vuelos salientes
        outRankColumn.setCellValueFactory(new PropertyValueFactory<>("rank"));
        outCodeColumn.setCellValueFactory(new PropertyValueFactory<>("code"));
        outNameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        outCityColumn.setCellValueFactory(new PropertyValueFactory<>("city"));
        outFlightsColumn.setCellValueFactory(new PropertyValueFactory<>("primaryMetric"));
        outTotalColumn.setCellValueFactory(new PropertyValueFactory<>("totalConnections"));
        
        topOutboundTable.setItems(topOutboundData);
        
        // Configurar tabla de vuelos entrantes
        inRankColumn.setCellValueFactory(new PropertyValueFactory<>("rank"));
        inCodeColumn.setCellValueFactory(new PropertyValueFactory<>("code"));
        inNameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        inCityColumn.setCellValueFactory(new PropertyValueFactory<>("city"));
        inFlightsColumn.setCellValueFactory(new PropertyValueFactory<>("primaryMetric"));
        inTotalColumn.setCellValueFactory(new PropertyValueFactory<>("totalConnections"));
        
        topInboundTable.setItems(topInboundData);
    }
    
    private void refreshStats() {
        StatsService.SystemStats stats = MainApp.getStatsService().getSystemStats();
        
        // Actualizar resumen general
        updateGeneralStats(stats);
        
        // Actualizar aeropuerto más conectado
        updateMostConnected(stats.getMostConnected());
        
        // Actualizar aeropuerto menos conectado
        updateLeastConnected(stats.getLeastConnected());
        
        // Actualizar tablas
        updateTopOutboundTable();
        updateTopInboundTable();
    }
    
    private void updateGeneralStats(StatsService.SystemStats stats) {
        totalAirportsLabel.setText("Aeropuertos: " + stats.getTotalAirports());
        totalFlightsLabel.setText("Vuelos: " + stats.getTotalFlights());
        avgConnectionsLabel.setText("Promedio conexiones: " + 
            String.format("%.2f", stats.getAverageConnections()));
    }
    
    private void updateMostConnected(StatsService.AirportStats mostConnected) {
        if (mostConnected != null) {
            mostConnectedCodeLabel.setText("Código: " + mostConnected.getAirport().getCodigo());
            mostConnectedNameLabel.setText("Nombre: " + mostConnected.getAirport().getNombre());
            mostConnectedStatsLabel.setText("Conexiones: " + mostConnected.getTotalDegree() + 
                " (Out: " + mostConnected.getOutDegree() + ", In: " + mostConnected.getInDegree() + ")");
        } else {
            mostConnectedCodeLabel.setText("Código: -");
            mostConnectedNameLabel.setText("Nombre: -");
            mostConnectedStatsLabel.setText("Conexiones: 0");
        }
    }
    
    private void updateLeastConnected(StatsService.AirportStats leastConnected) {
        if (leastConnected != null) {
            leastConnectedCodeLabel.setText("Código: " + leastConnected.getAirport().getCodigo());
            leastConnectedNameLabel.setText("Nombre: " + leastConnected.getAirport().getNombre());
            leastConnectedStatsLabel.setText("Conexiones: " + leastConnected.getTotalDegree() + 
                " (Out: " + leastConnected.getOutDegree() + ", In: " + leastConnected.getInDegree() + ")");
        } else {
            leastConnectedCodeLabel.setText("Código: -");
            leastConnectedNameLabel.setText("Nombre: -");
            leastConnectedStatsLabel.setText("Conexiones: 0");
        }
    }
    
    private void updateTopOutboundTable() {
        topOutboundData.clear();
        
        List<StatsService.AirportStats> topOutbound = MainApp.getStatsService().getTopOutbound(5);
        
        for (int i = 0; i < topOutbound.size(); i++) {
            StatsService.AirportStats stats = topOutbound.get(i);
            topOutboundData.add(new AirportStatsRow(
                i + 1,
                stats.getAirport(),
                stats.getOutDegree(), // Métrica principal: vuelos salientes
                stats.getTotalDegree()
            ));
        }
    }
    
    private void updateTopInboundTable() {
        topInboundData.clear();
        
        List<StatsService.AirportStats> topInbound = MainApp.getStatsService().getTopInbound(5);
        
        for (int i = 0; i < topInbound.size(); i++) {
            StatsService.AirportStats stats = topInbound.get(i);
            topInboundData.add(new AirportStatsRow(
                i + 1,
                stats.getAirport(),
                stats.getInDegree(), // Métrica principal: vuelos entrantes
                stats.getTotalDegree()
            ));
        }
    }
    
    // === MANEJADORES DE EVENTOS ===
    
    @FXML
    private void handleRefresh() {
        refreshStats();
    }
    
    // === CLASE INTERNA PARA DATOS DE TABLA ===
    
    public static class AirportStatsRow {
        private final int rank;
        private final com.mycompany.proyect.Aeropuerto airport;
        private final int primaryMetric;
        private final int totalConnections;
        
        public AirportStatsRow(int rank, com.mycompany.proyect.Aeropuerto airport, 
                              int primaryMetric, int totalConnections) {
            this.rank = rank;
            this.airport = airport;
            this.primaryMetric = primaryMetric;
            this.totalConnections = totalConnections;
        }
        
        public int getRank() { return rank; }
        public String getCode() { return airport.getCodigo(); }
        public String getName() { return airport.getNombre(); }
        public String getCity() { return airport.getCiudad(); }
        public int getPrimaryMetric() { return primaryMetric; }
        public int getTotalConnections() { return totalConnections; }
        
        public com.mycompany.proyect.Aeropuerto getAirport() { return airport; }
    }
}
