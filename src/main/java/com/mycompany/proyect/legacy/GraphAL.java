package com.mycompany.proyect.legacy;
import java.util.Comparator;
import java.util.LinkedList;

public class GraphAL<V, E> {  
    private LinkedList<Vertex<V, E>> vertices; // Lista de vértices
    private boolean isDirected;
    private Comparator<V> cmp; // Comparador para verificar duplicados

    // Constructor con lista de vértices externa
    public GraphAL(LinkedList<Vertex<V, E>> vertices) {
        this.vertices = vertices != null ? vertices : new LinkedList<>();
        this.isDirected = false;
        this.cmp = null;
    }

    // Constructor con orientación y comparador
    public GraphAL(boolean isDirected, Comparator<V> cmp) {
        this.isDirected = isDirected;
        this.cmp = cmp;
        this.vertices = new LinkedList<>();  // Inicialización obligatoria
    }

    // Constructor vacío
    public GraphAL() {
        this.vertices = new LinkedList<>();
        this.isDirected = false;
        this.cmp = null;
    }

    // Agregar un vértice
    public boolean addVertex(V content) {
        if (content == null || findVertex(content) != null) {
            return false;
        }
        Vertex<V, E> newVertex = new Vertex<>(content);
        this.vertices.add(newVertex);
        return true;
    }

    // Buscar un vértice por contenido
    public Vertex<V, E> findVertex(V content) {
        if (content == null) return null;
        for (Vertex<V, E> v : vertices) {
            V c = v.getContent();
            if (cmp != null) {
                if (cmp.compare(c, content) == 0) return v;
            } else {
                if (c.equals(content)) return v;
            }
        }
        return null;
    }

    // Conectar dos vértices con un arco
    public boolean connect(V content1, V content2, int weight, E data) {
        if (content1 == null || content2 == null) return false;

        Vertex<V, E> v1 = findVertex(content1);
        Vertex<V, E> v2 = findVertex(content2);

        if (v1 == null || v2 == null) return false;

        Edge<E, V> newEdge = new Edge<>(v1, v2, weight, data);
        v1.getEdges().add(newEdge);

        if (!isDirected) {
            Edge<E, V> reverseEdge = new Edge<>(v2, v1, weight, data);
            v2.getEdges().add(reverseEdge);
        }
        return true;
    }

    // Getter para los vértices
    public LinkedList<Vertex<V, E>> getVertices() {
        return vertices;
    }
}
