package com.mycompany.proyect.legacy;

public class Vuelo {
    private Aeropuerto origen;
    private Aeropuerto destino;
    private double peso; // Puede ser distancia, tiempo o costo

    public Vuelo(Aeropuerto origen, Aeropuerto destino, double peso) {
        this.origen = origen;
        this.destino = destino;
        this.peso = peso;
    }

    public Aeropuerto getOrigen() { return origen; }
    public Aeropuerto getDestino() { return destino; }
    public double getPeso() { return peso; }

    public void setPeso(double peso) { this.peso = peso; }

    @Override
    public String toString() {
        return origen.getCodigo() + " -> " + destino.getCodigo() + " (" + peso + ")";
    }
}
