package ui.services;

import com.mycompany.proyect.*;
import java.io.*;
import java.nio.file.Files;
import java.util.List;

/**
 * Servicio para operaciones de persistencia (carga y guardado de datos)
 */
public class PersistenceService {
    private final AirportService airportService;
    
    public PersistenceService(AirportService airportService) {
        this.airportService = airportService;
    }
    
    /**
     * Guarda los datos actuales en un archivo CSV
     */
    public boolean saveToFile(File file) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(file))) {
            // Escribir cabeceras
            writer.println("# Aeropuertos");
            writer.println("# Codigo,Nombre,Ciudad,Pais");
            
            // Escribir aeropuertos
            for (Aeropuerto airport : airportService.getAllAirports()) {
                writer.printf("%s,\"%s\",\"%s\",\"%s\"%n",
                    airport.getCodigo(),
                    escapeCSV(airport.getNombre()),
                    escapeCSV(airport.getCiudad()),
                    escapeCSV(airport.getPais()));
            }
            
            writer.println();
            writer.println("# Vuelos");
            writer.println("# Origen,Destino,Peso,Descripcion");
            
            // Escribir vuelos
            for (Vuelo flight : airportService.getAllFlights()) {
                writer.printf("%s,%s,%.0f,\"Vuelo %s-%s\"%n",
                    flight.getOrigen().getCodigo(),
                    flight.getDestino().getCodigo(),
                    flight.getPeso(),
                    flight.getOrigen().getCodigo(),
                    flight.getDestino().getCodigo());
            }
            
            return true;
        } catch (IOException e) {
            System.err.println("Error guardando archivo: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Carga datos desde un archivo CSV
     */
    public boolean loadFromFile(File file) {
        if (!file.exists()) return false;
        
        try {
            List<String> lines = Files.readAllLines(file.toPath());
            
            // Limpiar datos actuales
            clearData();
            
            boolean inAirportsSection = false;
            boolean inFlightsSection = false;
            
            for (String line : lines) {
                line = line.trim();
                
                // Ignorar líneas vacías y comentarios
                if (line.isEmpty() || line.startsWith("#")) {
                    if (line.contains("Aeropuertos")) {
                        inAirportsSection = true;
                        inFlightsSection = false;
                    } else if (line.contains("Vuelos")) {
                        inAirportsSection = false;
                        inFlightsSection = true;
                    }
                    continue;
                }
                
                // Procesar líneas de datos
                if (inAirportsSection) {
                    parseAirportLine(line);
                } else if (inFlightsSection) {
                    parseFlightLine(line);
                }
            }
            
            return true;
        } catch (IOException e) {
            System.err.println("Error cargando archivo: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Carga datos de ejemplo por defecto
     */
    public void loadDefaultData() {
        clearData();
        // Los datos por defecto se cargan automáticamente en AirportService
    }
    
    /**
     * Exporta aeropuertos a CSV
     */
    public boolean exportAirportsToCSV(File file) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(file))) {
            writer.println("Codigo,Nombre,Ciudad,Pais,VuelosSalientes,VuelosEntrantes");
            
            for (Aeropuerto airport : airportService.getAllAirports()) {
                writer.printf("%s,\"%s\",\"%s\",\"%s\",%d,%d%n",
                    airport.getCodigo(),
                    escapeCSV(airport.getNombre()),
                    escapeCSV(airport.getCiudad()),
                    escapeCSV(airport.getPais()),
                    airportService.getOutDegree(airport),
                    airportService.getInDegree(airport));
            }
            
            return true;
        } catch (IOException e) {
            System.err.println("Error exportando aeropuertos: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Exporta vuelos a CSV
     */
    public boolean exportFlightsToCSV(File file) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(file))) {
            writer.println("Origen,Destino,OrigenNombre,DestinoNombre,Peso");
            
            for (Vuelo flight : airportService.getAllFlights()) {
                writer.printf("%s,%s,\"%s\",\"%s\",%.0f%n",
                    flight.getOrigen().getCodigo(),
                    flight.getDestino().getCodigo(),
                    escapeCSV(flight.getOrigen().getNombre()),
                    escapeCSV(flight.getDestino().getNombre()),
                    flight.getPeso());
            }
            
            return true;
        } catch (IOException e) {
            System.err.println("Error exportando vuelos: " + e.getMessage());
            return false;
        }
    }
    
    private void clearData() {
        // Limpiar el grafo actual
        airportService.getGraph().getVertices().clear();
    }
    
    private void parseAirportLine(String line) {
        String[] parts = parseCSVLine(line);
        if (parts.length >= 4) {
            airportService.addAirport(parts[0], parts[1], parts[2], parts[3]);
        }
    }
    
    private void parseFlightLine(String line) {
        String[] parts = parseCSVLine(line);
        if (parts.length >= 3) {
            try {
                int weight = (int) Double.parseDouble(parts[2]);
                String data = parts.length > 3 ? parts[3] : "Vuelo " + parts[0] + "-" + parts[1];
                airportService.addFlight(parts[0], parts[1], weight, data);
            } catch (NumberFormatException e) {
                System.err.println("Error parseando peso del vuelo: " + line);
            }
        }
    }
    
    private String[] parseCSVLine(String line) {
        // Simple CSV parser que maneja comillas
        return line.split(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)", -1);
    }
    
    private String escapeCSV(String value) {
        if (value == null) return "";
        return value.replace("\"", "\"\"");
    }
}
