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
    private List<Estacion> estaciones;
    private int id;

    public Sucursal(String nombre, List<Estacion> estaciones) {
        this.nombre = nombre;
        this.estaciones = estaciones;
//        this.id = id;
    }

//    public int getId() {
//        return id;
//    }
//
//    public void setId(int id) {
//        this.id = id;
//    }
  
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
}
