package ui.components;

import com.mycompany.proyect.*;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import java.util.*;

/**
 * Canvas personalizado para dibujar el grafo de aeropuertos y vuelos
 */
public class GraphCanvas extends Canvas {
    private final Map<Aeropuerto, Point> airportPositions = new HashMap<>();
    private final Set<Aeropuerto> highlightedPath = new HashSet<>();
    private GraphAL<Aeropuerto, String> graph;
    
    private static final double NODE_RADIUS = 20;
    private static final double ARROW_LENGTH = 10;
    private static final Color NODE_COLOR = Color.LIGHTBLUE;
    private static final Color HIGHLIGHTED_NODE_COLOR = Color.ORANGE;
    private static final Color EDGE_COLOR = Color.GRAY;
    private static final Color HIGHLIGHTED_EDGE_COLOR = Color.RED;
    private static final Color TEXT_COLOR = Color.BLACK;
    
    public GraphCanvas() {
        super();
        setupCanvas();
    }
    
    public GraphCanvas(double width, double height) {
        super(width, height);
        setupCanvas();
    }
    
    private void setupCanvas() {
        // Redibujar cuando cambie el tamaño
        widthProperty().addListener((obs, oldVal, newVal) -> redraw());
        heightProperty().addListener((obs, oldVal, newVal) -> redraw());
        
        // Hacer el canvas redimensionable
        setOnMouseClicked(event -> {
            // Aquí se puede agregar interactividad (click en nodos)
            handleMouseClick(event.getX(), event.getY());
        });
    }
    
    public void setGraph(GraphAL<Aeropuerto, String> graph) {
        this.graph = graph;
        calculatePositions();
        redraw();
    }
    
    public void highlightPath(List<Aeropuerto> path) {
        highlightedPath.clear();
        if (path != null) {
            highlightedPath.addAll(path);
        }
        redraw();
    }
    
    public void clearHighlight() {
        highlightedPath.clear();
        redraw();
    }
    
    private void calculatePositions() {
        if (graph == null || graph.getVertices().isEmpty()) return;
        
        airportPositions.clear();
        List<Vertex<Aeropuerto, String>> vertices = graph.getVertices();
        
        // Distribuir los aeropuertos en un círculo
        double centerX = getWidth() / 2;
        double centerY = getHeight() / 2;
        double radius = Math.min(getWidth(), getHeight()) / 3;
        
        int count = vertices.size();
        for (int i = 0; i < count; i++) {
            double angle = 2 * Math.PI * i / count;
            double x = centerX + radius * Math.cos(angle);
            double y = centerY + radius * Math.sin(angle);
            
            airportPositions.put(vertices.get(i).getContent(), new Point(x, y));
        }
    }
    
    private void redraw() {
        if (graph == null) return;
        
        GraphicsContext gc = getGraphicsContext2D();
        gc.clearRect(0, 0, getWidth(), getHeight());
        
        // Dibujar fondo
        gc.setFill(Color.WHITE);
        gc.fillRect(0, 0, getWidth(), getHeight());
        
        // Dibujar aristas (vuelos)
        drawEdges(gc);
        
        // Dibujar nodos (aeropuertos)
        drawNodes(gc);
        
        // Dibujar etiquetas
        drawLabels(gc);
    }
    
    private void drawEdges(GraphicsContext gc) {
        if (graph == null || airportPositions.isEmpty()) return;
        
        for (Vertex<Aeropuerto, String> vertex : graph.getVertices()) {
            Point sourcePoint = airportPositions.get(vertex.getContent());
            if (sourcePoint == null) continue;
            
            for (Edge<String, Aeropuerto> edge : vertex.getEdges()) {
                Point targetPoint = airportPositions.get(edge.getTarget().getContent());
                if (targetPoint == null) continue;
                
                boolean isHighlighted = highlightedPath.contains(vertex.getContent()) && 
                                       highlightedPath.contains(edge.getTarget().getContent());
                
                drawArrow(gc, sourcePoint, targetPoint, 
                         isHighlighted ? HIGHLIGHTED_EDGE_COLOR : EDGE_COLOR,
                         edge.getWeight());
            }
        }
    }
    
    private void drawNodes(GraphicsContext gc) {
        if (airportPositions.isEmpty()) return;
        
        for (Map.Entry<Aeropuerto, Point> entry : airportPositions.entrySet()) {
            Point point = entry.getValue();
            boolean isHighlighted = highlightedPath.contains(entry.getKey());
            
            // Dibujar círculo del nodo
            gc.setFill(isHighlighted ? HIGHLIGHTED_NODE_COLOR : NODE_COLOR);
            gc.fillOval(point.x - NODE_RADIUS, point.y - NODE_RADIUS, 
                       NODE_RADIUS * 2, NODE_RADIUS * 2);
            
            // Dibujar borde
            gc.setStroke(Color.BLACK);
            gc.setLineWidth(2);
            gc.strokeOval(point.x - NODE_RADIUS, point.y - NODE_RADIUS, 
                         NODE_RADIUS * 2, NODE_RADIUS * 2);
        }
    }
    
    private void drawLabels(GraphicsContext gc) {
        if (airportPositions.isEmpty()) return;
        
        gc.setFill(TEXT_COLOR);
        gc.setFont(Font.font("Arial", FontWeight.BOLD, 12));
        
        for (Map.Entry<Aeropuerto, Point> entry : airportPositions.entrySet()) {
            Point point = entry.getValue();
            String label = entry.getKey().getCodigo();
            
            // Centrar el texto en el nodo
            double textWidth = label.length() * 7; // Aproximación
            gc.fillText(label, point.x - textWidth / 2, point.y + 4);
        }
    }
    
    private void drawArrow(GraphicsContext gc, Point start, Point end, Color color, int weight) {
        gc.setStroke(color);
        gc.setLineWidth(color == HIGHLIGHTED_EDGE_COLOR ? 3 : 1);
        
        // Calcular puntos para evitar solapamiento con los nodos
        double dx = end.x - start.x;
        double dy = end.y - start.y;
        double distance = Math.sqrt(dx * dx + dy * dy);
        
        if (distance == 0) return;
        
        double unitX = dx / distance;
        double unitY = dy / distance;
        
        double startX = start.x + unitX * NODE_RADIUS;
        double startY = start.y + unitY * NODE_RADIUS;
        double endX = end.x - unitX * NODE_RADIUS;
        double endY = end.y - unitY * NODE_RADIUS;
        
        // Dibujar línea principal
        gc.strokeLine(startX, startY, endX, endY);
        
        // Dibujar punta de flecha
        double arrowAngle = Math.PI / 6; // 30 grados
        double arrowX1 = endX - ARROW_LENGTH * Math.cos(Math.atan2(dy, dx) - arrowAngle);
        double arrowY1 = endY - ARROW_LENGTH * Math.sin(Math.atan2(dy, dx) - arrowAngle);
        double arrowX2 = endX - ARROW_LENGTH * Math.cos(Math.atan2(dy, dx) + arrowAngle);
        double arrowY2 = endY - ARROW_LENGTH * Math.sin(Math.atan2(dy, dx) + arrowAngle);
        
        gc.strokeLine(endX, endY, arrowX1, arrowY1);
        gc.strokeLine(endX, endY, arrowX2, arrowY2);
        
        // Dibujar peso en el medio de la arista (opcional)
        if (weight > 0) {
            double midX = (startX + endX) / 2;
            double midY = (startY + endY) / 2;
            
            gc.setFill(Color.BLACK);
            gc.setFont(Font.font("Arial", 8));
            gc.fillText(String.valueOf(weight), midX + 5, midY - 5);
        }
    }
    
    private void handleMouseClick(double x, double y) {
        // Detectar click en nodos
        for (Map.Entry<Aeropuerto, Point> entry : airportPositions.entrySet()) {
            Point point = entry.getValue();
            double distance = Math.sqrt(Math.pow(x - point.x, 2) + Math.pow(y - point.y, 2));
            
            if (distance <= NODE_RADIUS) {
                // TODO: Mostrar información del aeropuerto en popup
                System.out.println("Clicked on airport: " + entry.getKey().getCodigo());
                break;
            }
        }
    }
    
    @Override
    public boolean isResizable() {
        return true;
    }
    
    @Override
    public double maxHeight(double width) {
        return Double.POSITIVE_INFINITY;
    }
    
    @Override
    public double maxWidth(double height) {
        return Double.POSITIVE_INFINITY;
    }
    
    /**
     * Clase helper para representar puntos 2D
     */
    private static class Point {
        final double x, y;
        
        Point(double x, double y) {
            this.x = x;
            this.y = y;
        }
    }
}
