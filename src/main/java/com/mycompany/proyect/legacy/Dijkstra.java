package com.mycompany.proyect.legacy;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.PriorityQueue;
import java.util.*;

public class Dijkstra {

    public static <V, E> Map<Vertex<V, E>, Integer> dijkstra(
            List<Vertex<V, E>> vertices, Vertex<V, E> origen,
            Map<Vertex<V, E>, Vertex<V, E>> prev) {

        Map<Vertex<V, E>, Integer> dist = new HashMap<>();
        Set<Vertex<V, E>> visitados = new HashSet<>();

        // Inicializar distancias
        for (Vertex<V, E> v : vertices) {
            dist.put(v, Integer.MAX_VALUE);
            prev.put(v, null); // Ningún predecesor al inicio
        }
        dist.put(origen, 0);

        // Cola de prioridad
        PriorityQueue<Vertex<V, E>> pq =
                new PriorityQueue<>(Comparator.comparingInt(dist::get));
        pq.add(origen);

        while (!pq.isEmpty()) {
            Vertex<V, E> actual = pq.poll();
            if (!visitados.add(actual)) continue; // Ya procesado

            for (Edge<E, V> arista : actual.getEdges()) {
                Vertex<V, E> vecino = arista.getTarget();
                int nuevoDist = dist.get(actual) + arista.getWeight();

                if (nuevoDist < dist.get(vecino)) {
                    dist.put(vecino, nuevoDist);
                    prev.put(vecino, actual); // Guardar predecesor
                    pq.add(vecino);
                }
            }
        }

        return dist;
    }

    // Método para reconstruir la ruta desde origen hasta destino
    public static <V, E> List<Vertex<V, E>> getRuta(
            Vertex<V, E> destino, Map<Vertex<V, E>, Vertex<V, E>> prev) {
        
        LinkedList<Vertex<V, E>> camino = new LinkedList<>();
        for (Vertex<V, E> at = destino; at != null; at = prev.get(at)) {
            camino.addFirst(at);
        }
        return camino;
    }
}
