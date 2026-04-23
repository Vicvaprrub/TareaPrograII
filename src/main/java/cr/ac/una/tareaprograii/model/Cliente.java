/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cr.ac.una.tareaprograii.model;

/**
 *
 * @author User
 */
public class Cliente {
    private String cedula;
    private String nombre;
    private String edad;
    public String foto;

    public Cliente() {
        this.cedula = "";
        this.nombre = "";
        this.edad = "";
        this.foto = "";
    }

    public Cliente(String cedula, String nombre, String edad, String foto) {
        this.cedula = cedula;
        this.nombre = nombre;
        this.edad = edad;
        this.foto = foto;
    }

    public void setCedula(String cedula) {
        this.cedula = cedula;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public void setEdad(String edad) {
        this.edad = edad;
    }

    public void setFoto(String foto) {
       this.foto = foto;
    }

    public String getCedula() {
        return cedula;
    }

    public String getNombre() {
        return nombre;
    }

    public String getEdad() {
        return edad;
    }

    public String getFoto() {
        return foto;
    }
    
    
}
