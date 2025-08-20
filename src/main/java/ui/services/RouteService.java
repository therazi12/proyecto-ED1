package ui.services;

import com.mycompany.proyect.*;
import java.util.*;

/**
 * Servicio para búsqueda de rutas y operaciones con algoritmo Dijkstra
 */
public class RouteService {
    private final AirportService airportService;
    
    public RouteService(AirportService airportService) {
        this.airportService = airportService;
    }
    
    public enum WeightCriteria {
        DISTANCE("Distancia"),
        TIME("Tiempo"), 
        COST("Costo");
        
        private final String displayName;
        
        WeightCriteria(String displayName) {
            this.displayName = displayName;
        }
        
        public String getDisplayName() {
            return displayName;
        }
    }
    
    /**
     * Busca la ruta más corta entre dos aeropuertos usando Dijkstra
     */
    public RouteResult findShortestRoute(String origenCodigo, String destinoCodigo, WeightCriteria criteria) {
        Aeropuerto origen = airportService.findAirport(origenCodigo);
        Aeropuerto destino = airportService.findAirport(destinoCodigo);
        
        if (origen == null || destino == null) {
            return new RouteResult(null, -1, false, "Aeropuerto origen o destino no encontrado");
        }
        
        if (origen.equals(destino)) {
            return new RouteResult(Arrays.asList(origen), 0, true, "El origen y destino son el mismo");
        }
        
        GraphAL<Aeropuerto, String> graph = airportService.getGraph();
        Vertex<Aeropuerto, String> origenVertex = graph.findVertex(origen);
        Vertex<Aeropuerto, String> destinoVertex = graph.findVertex(destino);
        
        if (origenVertex == null || destinoVertex == null) {
            return new RouteResult(null, -1, false, "Error interno: vértices no encontrados");
        }
        
        // Preparar estructuras para Dijkstra
        Map<Vertex<Aeropuerto, String>, Vertex<Aeropuerto, String>> prev = new HashMap<>();
        List<Vertex<Aeropuerto, String>> vertices = graph.getVertices();
        
        // Ejecutar Dijkstra
        Map<Vertex<Aeropuerto, String>, Integer> distances = 
            Dijkstra.dijkstra(vertices, origenVertex, prev);
        
        Integer distance = distances.get(destinoVertex);
        if (distance == null || distance == Integer.MAX_VALUE) {
            return new RouteResult(null, -1, false, "No existe ruta entre los aeropuertos");
        }
        
        // Reconstruir la ruta
        List<Vertex<Aeropuerto, String>> pathVertices = Dijkstra.getRuta(destinoVertex, prev);
        List<Aeropuerto> path = new ArrayList<>();
        for (Vertex<Aeropuerto, String> vertex : pathVertices) {
            path.add(vertex.getContent());
        }
        
        return new RouteResult(path, distance, true, "Ruta encontrada exitosamente");
    }
    
    /**
     * Clase resultado para encapsular la respuesta de búsqueda de ruta
     */
    public static class RouteResult {
        private final List<Aeropuerto> path;
        private final int totalWeight;
        private final boolean success;
        private final String message;
        
        public RouteResult(List<Aeropuerto> path, int totalWeight, boolean success, String message) {
            this.path = path;
            this.totalWeight = totalWeight;
            this.success = success;
            this.message = message;
        }
        
        public List<Aeropuerto> getPath() { return path; }
        public int getTotalWeight() { return totalWeight; }
        public boolean isSuccess() { return success; }
        public String getMessage() { return message; }
        
        public String getFormattedPath() {
            if (path == null || path.isEmpty()) return "Sin ruta";
            
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < path.size(); i++) {
                sb.append(path.get(i).getCodigo());
                if (i < path.size() - 1) {
                    sb.append(" → ");
                }
            }
            return sb.toString();
        }
    }
}
