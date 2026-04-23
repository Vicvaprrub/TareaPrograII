/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cr.ac.una.tareaprograii.model;

/**
 *
 * @author User
 */
public class ParametrosEmpresa {
    public String Nombre;
    public String Funciones;
    public String TextoCintaProyeccion;
    public String RutaLogo;
    public String PinAdministrador;
    public String SucursalActual;
    public String EstacionActual;
    
    public ParametrosEmpresa(){}

    public ParametrosEmpresa(String Nombre, String Funciones, String RutaLogo, String PinAdministrador){
        this.Nombre=Nombre;
        this.Funciones=Funciones;
        this.RutaLogo=RutaLogo;
        this.PinAdministrador=PinAdministrador;
    }

    public String getTextoCintaProyeccion() {
        return TextoCintaProyeccion;
    }

    public void setTextoCintaProyeccion(String TextoCintaProyeccion) {
        this.TextoCintaProyeccion = TextoCintaProyeccion;
    }

    public String getSucursalActual() {
        return SucursalActual;
    }

    public void setSucursalActual(String SucursalActual) {
        this.SucursalActual = SucursalActual;
    }

    public String getEstacionActual() {
        return EstacionActual;
    }

    public void setEstacionActual(String EstacionActual) {
        this.EstacionActual = EstacionActual;
    }

    public String getFunciones() {
        return Funciones;
    }

    public void setFunciones(String Funciones) {
        this.Funciones = Funciones;
    }

    public String getRutaLogo() {
        return RutaLogo;
    }

    public void setRutaLogo(String RutaLogo) {
        this.RutaLogo = RutaLogo;
    }

    public String getPinAdministrador() {
        return PinAdministrador;
    }

    public void setPinAdministrador(String PinAdministrador) {
        this.PinAdministrador = PinAdministrador;
    }
    public String getNombre() {
        return Nombre;
    }

    public void setNombre(String Nombre) {
        this.Nombre = Nombre;
    }
}
