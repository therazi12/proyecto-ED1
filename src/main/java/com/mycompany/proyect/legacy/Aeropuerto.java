package com.mycompany.proyect.legacy;

public class Aeropuerto {
    private String codigo;       // Ej: "PKX"
    private String nombre;       // Ej: "Aeropuerto Internacional de Daxing"
    private String ciudad;       // Ej: "Beijing"
    private String pais;         // Ej: "China"
    private double latitud;      // Coordenada latitud (opcional)
    private double longitud;     // Coordenada longitud (opcional)

    public Aeropuerto(String codigo, String nombre, String ciudad, String pais) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.ciudad = ciudad;
        this.pais = pais;
        this.latitud = 0.0;
        this.longitud = 0.0;
    }
    
    public Aeropuerto(String codigo, String nombre, String ciudad, String pais, double latitud, double longitud) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.ciudad = ciudad;
        this.pais = pais;
        this.latitud = latitud;
        this.longitud = longitud;
    }

    // Getters y setters
    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getCiudad() { return ciudad; }
    public void setCiudad(String ciudad) { this.ciudad = ciudad; }

    public String getPais() { return pais; }
    public void setPais(String pais) { this.pais = pais; }
    
    public double getLatitud() { return latitud; }
    public void setLatitud(double latitud) { this.latitud = latitud; }
    
    public double getLongitud() { return longitud; }
    public void setLongitud(double longitud) { this.longitud = longitud; }

    @Override
    public String toString() {
        return nombre + " (" + codigo + ")";
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Aeropuerto that = (Aeropuerto) obj;
        return codigo != null ? codigo.equals(that.codigo) : that.codigo == null;
    }
    
    @Override
    public int hashCode() {
        return codigo != null ? codigo.hashCode() : 0;
    }
}
