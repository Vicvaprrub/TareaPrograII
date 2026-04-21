/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cr.ac.una.tareaprograii.model;

import java.util.List;

/**
 *
 * @author User
 */
public class Sucursal {
    private String nombre;
    public List<Estacion> estaciones;
    private int id;
    private String ubicacion;

    public Sucursal(String nombre, List<Estacion> estaciones, int id, String ubicacion) {
        this.nombre = nombre;
        this.estaciones = estaciones;
        this.id = id;
        this.ubicacion = ubicacion;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }
  
    public String getNombre() {
        return nombre;
    }

    public List<Estacion> getEstaciones() {
        return estaciones;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public void setEstaciones(List<Estacion> estaciones) {
        this.estaciones = estaciones;
    }

    public String getUbicacion() {
        return ubicacion;
    }

    public void setUbicacion(String ubicacion) {
        this.ubicacion = ubicacion;
    }
}
