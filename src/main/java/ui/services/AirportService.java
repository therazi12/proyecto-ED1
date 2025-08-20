package ui.services;

import com.mycompany.proyect.*;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Servicio para operaciones con aeropuertos
 */
public class AirportService {
    private final GraphAL<Aeropuerto, String> graph;
    private final Comparator<Aeropuerto> comparator;
    
    public AirportService() {
        this.comparator = Comparator.comparing(Aeropuerto::getCodigo);
        this.graph = new GraphAL<>(true, comparator);
        loadDefaultData();
    }
    
    public AirportService(GraphAL<Aeropuerto, String> graph) {
        this.graph = graph;
        this.comparator = Comparator.comparing(Aeropuerto::getCodigo);
    }
    
    private void loadDefaultData() {
        // Datos de ejemplo
        addAirport("PKX", "Aeropuerto Internacional de Daxing", "Beijing", "China");
        addAirport("CDG", "Aeropuerto Charles de Gaulle", "París", "Francia");
        addAirport("JFK", "Aeropuerto John F. Kennedy", "Nueva York", "EE.UU.");
        addAirport("LHR", "Aeropuerto Heathrow", "Londres", "Reino Unido");
        addAirport("MAD", "Aeropuerto Barajas", "Madrid", "España");
        addAirport("FCO", "Aeropuerto Leonardo da Vinci", "Roma", "Italia");
        addAirport("GYE", "Aeropuerto José Joaquín de Olmedo", "Guayaquil", "Ecuador");
        
        // Vuelos de ejemplo - creando conexiones bidireccionales
        addFlight("PKX", "CDG", 6240, "Vuelo PKX-CDG");
        addFlight("CDG", "PKX", 6240, "Vuelo CDG-PKX");
        addFlight("PKX", "GYE", 14500, "Vuelo PKX-GYE");
        addFlight("GYE", "PKX", 14500, "Vuelo GYE-PKX");
        addFlight("CDG", "LHR", 340, "Vuelo CDG-LHR");
        addFlight("LHR", "CDG", 340, "Vuelo LHR-CDG");
        addFlight("LHR", "JFK", 5540, "Vuelo LHR-JFK");
        addFlight("JFK", "LHR", 5540, "Vuelo JFK-LHR");
        addFlight("CDG", "JFK", 5840, "Vuelo CDG-JFK");
        addFlight("JFK", "CDG", 5840, "Vuelo JFK-CDG");
        addFlight("MAD", "CDG", 1415, "Vuelo MAD-CDG");
        addFlight("CDG", "MAD", 1415, "Vuelo CDG-MAD");
        addFlight("MAD", "FCO", 1365, "Vuelo MAD-FCO");
        addFlight("FCO", "MAD", 1365, "Vuelo FCO-MAD");
        addFlight("FCO", "LHR", 1435, "Vuelo FCO-LHR");
        addFlight("LHR", "FCO", 1435, "Vuelo LHR-FCO");
        addFlight("FCO", "GYE", 9000, "Vuelo FCO-GYE");
        addFlight("GYE", "FCO", 9000, "Vuelo GYE-FCO");
    }
    
    public boolean addAirport(String codigo, String nombre, String ciudad, String pais) {
        if (codigo == null || codigo.trim().isEmpty()) return false;
        Aeropuerto airport = new Aeropuerto(codigo.toUpperCase(), nombre, ciudad, pais);
        return graph.addVertex(airport);
    }
    
    public boolean removeAirport(String codigo) {
        Aeropuerto airport = findAirport(codigo);
        if (airport == null) return false;
        
        Vertex<Aeropuerto, String> vertex = graph.findVertex(airport);
        if (vertex == null) return false;
        
        // Remover todas las conexiones entrantes
        for (Vertex<Aeropuerto, String> v : graph.getVertices()) {
            v.getEdges().removeIf(edge -> edge.getTarget().equals(vertex));
        }
        
        // Remover el vértice
        graph.getVertices().remove(vertex);
        return true;
    }
    
    public boolean addFlight(String origen, String destino, int weight, String data) {
        return graph.connect(findAirport(origen), findAirport(destino), weight, data);
    }
    
    public boolean removeFlight(String origen, String destino) {
        Vertex<Aeropuerto, String> sourceVertex = graph.findVertex(findAirport(origen));
        if (sourceVertex == null) return false;
        
        return sourceVertex.getEdges().removeIf(edge -> 
            edge.getTarget().getContent().getCodigo().equals(destino));
    }
    
    public Aeropuerto findAirport(String codigo) {
        if (codigo == null) return null;
        for (Vertex<Aeropuerto, String> vertex : graph.getVertices()) {
            if (vertex.getContent().getCodigo().equalsIgnoreCase(codigo)) {
                return vertex.getContent();
            }
        }
        return null;
    }
    
    public List<Aeropuerto> getAllAirports() {
        return graph.getVertices().stream()
                .map(Vertex::getContent)
                .sorted(Comparator.comparing(Aeropuerto::getCodigo))
                .collect(Collectors.toList());
    }
    
    public List<Vuelo> getAllFlights() {
        List<Vuelo> flights = new ArrayList<>();
        for (Vertex<Aeropuerto, String> vertex : graph.getVertices()) {
            for (Edge<String, Aeropuerto> edge : vertex.getEdges()) {
                flights.add(new Vuelo(
                    edge.getSource().getContent(),
                    edge.getTarget().getContent(),
                    edge.getWeight()
                ));
            }
        }
        return flights;
    }
    
    public int getOutDegree(Aeropuerto airport) {
        Vertex<Aeropuerto, String> vertex = graph.findVertex(airport);
        return vertex != null ? vertex.getEdges().size() : 0;
    }
    
    public int getInDegree(Aeropuerto airport) {
        int count = 0;
        for (Vertex<Aeropuerto, String> vertex : graph.getVertices()) {
            for (Edge<String, Aeropuerto> edge : vertex.getEdges()) {
                if (edge.getTarget().getContent().equals(airport)) {
                    count++;
                }
            }
        }
        return count;
    }
    
    public GraphAL<Aeropuerto, String> getGraph() {
        return graph;
    }
}
