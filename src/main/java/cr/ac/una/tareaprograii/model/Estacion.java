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
public class Estacion {
    private String nombre;
    private boolean preferencial;
    private List<Tramite> tramites;

    public Estacion(String nombre, boolean preferencial, List<Tramite> tramites) {
        this.nombre = nombre;
        this.preferencial = preferencial;
        this.tramites = tramites;
    }

    public String getNombre() {
        return nombre;
    }

    public boolean isPreferencial() {
        return preferencial;
    }

    public List<Tramite> getTramites() {
        return tramites;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public void setPreferencial(boolean preferencial) {
        this.preferencial = preferencial;
    }

    public void setTramites(List<Tramite> tramites) {
        this.tramites = tramites;
    }
}
