/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cr.ac.una.tareaprograii.model;

import java.time.LocalDate;

/**
 *
 * @author User
 */
public class Ficha {
    private int numero;
    private Tramite tramite;
    private Cliente cliente;
    private boolean preferencial;
    private String estado;
    private String sucursalAtencion;
    private String estacionAtencion;
    
    private LocalDate horaDeAtencion;

    public Ficha(){
    }

    public Ficha(int numero, Tramite tramite, Cliente cliente, boolean preferencial, String estado) {
        this.numero = numero;
        this.tramite = tramite;
        this.cliente = cliente;
        this.preferencial = preferencial;
        this.estado = estado;
    }

    public LocalDate getHoraDeAtencion() {
        return horaDeAtencion;
    }

    public void setHoraDeAtencion(LocalDate horaDeAtencion) {
        this.horaDeAtencion = horaDeAtencion;
    }

    public int getNumero() {
        return numero;
    }

    public Tramite getTramite() {
        return tramite;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public boolean isPreferencial() {
        return preferencial;
    }

    public String getEstado() {
        return estado;
    }

    public String getSucursalAtencion() {
        return sucursalAtencion;
    }

    public String getEstacionAtencion() {
        return estacionAtencion;
    }

    public void setNumero(int numero) {
        this.numero = numero;
    }

    public void setTramite(Tramite tramite) {
        this.tramite = tramite;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }

    public void setPreferencial(boolean preferencial) {
        this.preferencial = preferencial;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public void setSucursalAtencion(String sucursalAtencion) {
        this.sucursalAtencion = sucursalAtencion;
    }

    public void setEstacionAtencion(String estacionAtencion) {
        this.estacionAtencion = estacionAtencion;
    }
}
