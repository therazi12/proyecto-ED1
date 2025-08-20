package ui.services;

import com.mycompany.proyect.*;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Servicio para generar estadísticas del sistema de aeropuertos
 */
public class StatsService {
    private final AirportService airportService;
    
    public StatsService(AirportService airportService) {
        this.airportService = airportService;
    }
    
    /**
     * Obtiene el aeropuerto más conectado (mayor grado total)
     */
    public AirportStats getMostConnectedAirport() {
        List<Aeropuerto> airports = airportService.getAllAirports();
        if (airports.isEmpty()) return null;
        
        Aeropuerto mostConnected = airports.get(0);
        int maxConnections = getTotalDegree(mostConnected);
        
        for (Aeropuerto airport : airports) {
            int connections = getTotalDegree(airport);
            if (connections > maxConnections) {
                maxConnections = connections;
                mostConnected = airport;
            }
        }
        
        return new AirportStats(mostConnected, maxConnections, 
            airportService.getOutDegree(mostConnected), 
            airportService.getInDegree(mostConnected));
    }
    
    /**
     * Obtiene el aeropuerto menos conectado (menor grado total)
     */
    public AirportStats getLeastConnectedAirport() {
        List<Aeropuerto> airports = airportService.getAllAirports();
        if (airports.isEmpty()) return null;
        
        Aeropuerto leastConnected = airports.get(0);
        int minConnections = getTotalDegree(leastConnected);
        
        for (Aeropuerto airport : airports) {
            int connections = getTotalDegree(airport);
            if (connections < minConnections) {
                minConnections = connections;
                leastConnected = airport;
            }
        }
        
        return new AirportStats(leastConnected, minConnections,
            airportService.getOutDegree(leastConnected),
            airportService.getInDegree(leastConnected));
    }
    
    /**
     * Calcula el promedio de conexiones por aeropuerto
     */
    public double getAverageConnections() {
        List<Aeropuerto> airports = airportService.getAllAirports();
        if (airports.isEmpty()) return 0.0;
        
        int totalConnections = airports.stream()
            .mapToInt(this::getTotalDegree)
            .sum();
        
        return (double) totalConnections / airports.size();
    }
    
    /**
     * Obtiene el top N de aeropuertos con más vuelos salientes
     */
    public List<AirportStats> getTopOutbound(int limit) {
        return airportService.getAllAirports().stream()
            .map(airport -> new AirportStats(airport, getTotalDegree(airport),
                airportService.getOutDegree(airport),
                airportService.getInDegree(airport)))
            .sorted((a, b) -> Integer.compare(b.getOutDegree(), a.getOutDegree()))
            .limit(limit)
            .collect(Collectors.toList());
    }
    
    /**
     * Obtiene el top N de aeropuertos con más vuelos entrantes
     */
    public List<AirportStats> getTopInbound(int limit) {
        return airportService.getAllAirports().stream()
            .map(airport -> new AirportStats(airport, getTotalDegree(airport),
                airportService.getOutDegree(airport),
                airportService.getInDegree(airport)))
            .sorted((a, b) -> Integer.compare(b.getInDegree(), a.getInDegree()))
            .limit(limit)
            .collect(Collectors.toList());
    }
    
    /**
     * Genera un resumen completo de estadísticas
     */
    public SystemStats getSystemStats() {
        List<Aeropuerto> airports = airportService.getAllAirports();
        int totalAirports = airports.size();
        int totalFlights = airportService.getAllFlights().size();
        
        AirportStats mostConnected = getMostConnectedAirport();
        AirportStats leastConnected = getLeastConnectedAirport();
        double avgConnections = getAverageConnections();
        
        return new SystemStats(totalAirports, totalFlights, mostConnected,
            leastConnected, avgConnections);
    }
    
    private int getTotalDegree(Aeropuerto airport) {
        return airportService.getOutDegree(airport) + airportService.getInDegree(airport);
    }
    
    /**
     * Clase para encapsular estadísticas de un aeropuerto
     */
    public static class AirportStats {
        private final Aeropuerto airport;
        private final int totalDegree;
        private final int outDegree;
        private final int inDegree;
        
        public AirportStats(Aeropuerto airport, int totalDegree, int outDegree, int inDegree) {
            this.airport = airport;
            this.totalDegree = totalDegree;
            this.outDegree = outDegree;
            this.inDegree = inDegree;
        }
        
        public Aeropuerto getAirport() { return airport; }
        public int getTotalDegree() { return totalDegree; }
        public int getOutDegree() { return outDegree; }
        public int getInDegree() { return inDegree; }
    }
    
    /**
     * Clase para encapsular estadísticas del sistema completo
     */
    public static class SystemStats {
        private final int totalAirports;
        private final int totalFlights;
        private final AirportStats mostConnected;
        private final AirportStats leastConnected;
        private final double averageConnections;
        
        public SystemStats(int totalAirports, int totalFlights, AirportStats mostConnected,
                          AirportStats leastConnected, double averageConnections) {
            this.totalAirports = totalAirports;
            this.totalFlights = totalFlights;
            this.mostConnected = mostConnected;
            this.leastConnected = leastConnected;
            this.averageConnections = averageConnections;
        }
        
        public int getTotalAirports() { return totalAirports; }
        public int getTotalFlights() { return totalFlights; }
        public AirportStats getMostConnected() { return mostConnected; }
        public AirportStats getLeastConnected() { return leastConnected; }
        public double getAverageConnections() { return averageConnections; }
    }
}
