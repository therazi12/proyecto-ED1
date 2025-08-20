/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.mycompany.proyect.legacy;

import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 *
 * @author camig
 */
public class Proyect {

    public static void main(String[] args) {
         // Comparador para Aeropuertos basado en su código
        Comparator<Aeropuerto> cmp = Comparator.comparing(Aeropuerto::getCodigo);

        // Crear grafo dirigido (vuelos unidireccionales)
        GraphAL<Aeropuerto, String> grafo = new GraphAL<>(true, cmp);

        // Crear aeropuertos
        Aeropuerto pkx = new Aeropuerto("PKX", "Aeropuerto Internacional de Daxing", "Beijing", "China");
        Aeropuerto cdg = new Aeropuerto("CDG", "Aeropuerto Charles de Gaulle", "París", "Francia");
        Aeropuerto jfk = new Aeropuerto("JFK", "Aeropuerto John F. Kennedy", "Nueva York", "EE.UU.");
        Aeropuerto lhr = new Aeropuerto("LHR", "Aeropuerto Heathrow", "Londres", "Reino Unido");

        // Añadir vértices al grafo
        grafo.addVertex(pkx);
        grafo.addVertex(cdg);
        grafo.addVertex(jfk);
        grafo.addVertex(lhr);

        // Conectar aeropuertos (distancia aproximada en km como peso)
        grafo.connect(pkx, cdg, 8200, "Vuelo PKX-CDG");
        grafo.connect(pkx, jfk, 11500, "Vuelo PKX-JFK");
        grafo.connect(cdg, lhr, 340, "Vuelo CDG-LHR");
        grafo.connect(lhr, jfk, 5560, "Vuelo LHR-JFK");
        grafo.connect(cdg, jfk, 5840, "Vuelo CDG-JFK");

        // Preparar mapa de predecesores
        Map<Vertex<Aeropuerto, String>, Vertex<Aeropuerto, String>> prev = new HashMap<>();

        // Ejecutar Dijkstra desde PKX
        List<Vertex<Aeropuerto, String>> vertices = grafo.getVertices();

        Map<Vertex<Aeropuerto, String>, Integer> distancias = Dijkstra.dijkstra(vertices, grafo.findVertex(pkx), prev);

        // Mostrar distancias desde PKX
        System.out.println("Distancias desde PKX:");
        for (Vertex<Aeropuerto, String> v : vertices) {
            System.out.println(v.getContent() + " -> " + distancias.get(v) + " km");
        }

        // Obtener ruta más corta PKX -> JFK
        List<Vertex<Aeropuerto, String>> ruta = Dijkstra.getRuta(grafo.findVertex(jfk), prev);
        System.out.println("\nRuta mas corta de PKX a JFK:");
        for (Vertex<Aeropuerto, String> v : ruta) {
            System.out.println(v.getContent());
        }
    }

}
