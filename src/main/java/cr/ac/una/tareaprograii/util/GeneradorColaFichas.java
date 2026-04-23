/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cr.ac.una.tareaprograii.util;

import cr.ac.una.tareaprograii.model.Ficha;
import cr.ac.una.tareaprograii.model.ListaSucursales;
import cr.ac.una.tareaprograii.model.Sucursal;
import java.time.LocalDate;
import java.util.LinkedList;
import java.util.Optional;
import java.util.Queue;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

/**
 *
 * @author vicda
 */
public class GeneradorColaFichas {
    private static final int LIMITE_HISTORIAL_LLAMADAS = 50;
    private static GeneradorColaFichas INSTANCE = null;
    private Queue<Ficha> colaFichas;
    private ObservableList<Ficha> fichasEnEsperaObservable;
    private ObservableList<Ficha> fichasAtendiendo;
    private ObservableList<Ficha> historialLlamadas;
    private Ficha ultimaFichaLlamada;
    private String sucursalActual;
    private String estacionActual;
    private GeneradorColaFichas(){
        this.colaFichas = new LinkedList<>();
        this.fichasEnEsperaObservable= FXCollections.observableArrayList();
        this.fichasAtendiendo= FXCollections.observableArrayList();
        this.historialLlamadas = FXCollections.observableArrayList();
        this.ultimaFichaLlamada=null;
    }
    
    public static GeneradorColaFichas getInstance(){
        if(INSTANCE == null){
            synchronized (GeneradorColaFichas.class){
                if(INSTANCE == null){
                    INSTANCE = new GeneradorColaFichas();
                }
            }
        }
        return INSTANCE;
    }
    
    public synchronized void agregarFicha(Ficha ficha){
        ficha.setEstado("ESPERA");
        colaFichas.add(ficha);
        fichasEnEsperaObservable.add(ficha);
    }
    
    public synchronized Ficha obtenerSiguiente(){
        if(colaFichas.isEmpty()){
            return null;
        }
        
        for(Ficha f : colaFichas){ 
            if(!f.getEstado().equals("ATENDIENDO")){
                colaFichas.remove(f);
                fichasEnEsperaObservable.remove(f);
                f.setEstado("ATENDIENDO");
                
                f.setHoraDeAtencion(LocalDate.now());
                aplicarContextoAtencion(f);
                
                fichasAtendiendo.add(f);
                ultimaFichaLlamada = f;
                registrarLlamada(f);
                return f;
            }
        }
        return null;
    }
    
    public synchronized Ficha obtenerPreferencial(){
        Optional<Ficha> preferencial = colaFichas.stream().filter(Ficha::isPreferencial).findFirst();
        if(preferencial.isPresent()){
            Ficha ficha =preferencial.get();
            colaFichas.remove(ficha);
            fichasEnEsperaObservable.remove(ficha);
            ficha.setEstado("ATENDIENDO");
            
            ficha.setHoraDeAtencion(LocalDate.now());
            aplicarContextoAtencion(ficha);
            
            fichasAtendiendo.add(ficha);
            ultimaFichaLlamada = ficha;
            registrarLlamada(ficha);
            return ficha;
        }
        return null;
    }
    
    public synchronized Ficha obtenerPorNumero(int numero){
        Optional<Ficha> ficha = colaFichas.stream().filter(f->f.getNumero() == numero).findFirst();
        if(ficha.isPresent()){
            Ficha f = ficha.get();
            colaFichas.remove(f);
            fichasEnEsperaObservable.remove(f);
            f.setEstado("ATENDIENDO");
            f.setHoraDeAtencion(LocalDate.now());
            aplicarContextoAtencion(f);
            fichasAtendiendo.add(f);
            ultimaFichaLlamada = f;
            registrarLlamada(f);
            return f;
        }
        return null;
    }
    
    public synchronized void repetirUltimaFicha(){
        if(ultimaFichaLlamada != null){
            System.out.println("Repitiendo llamada de la ficha #"+ ultimaFichaLlamada.getNumero());
        }
    }
    
    public synchronized void completarFicha(Ficha ficha){
        aplicarContextoAtencion(ficha);
        ficha.setEstado("COMPLETADA");
        fichasAtendiendo.remove(ficha);
        guardarFichaEnHistorial(ficha);
    }

    public synchronized void setContextoAtencion(String sucursal, String estacion){
        this.sucursalActual = sucursal != null && !sucursal.trim().isEmpty() ? sucursal.trim() : null;
        this.estacionActual = estacion != null && !estacion.trim().isEmpty() ? estacion.trim() : null;
    }

    private void aplicarContextoAtencion(Ficha ficha){
        if(ficha == null){
            return;
        }
        if((ficha.getSucursalAtencion() == null || ficha.getSucursalAtencion().isBlank()) && sucursalActual != null){
            ficha.setSucursalAtencion(sucursalActual);
        }
        if((ficha.getEstacionAtencion() == null || ficha.getEstacionAtencion().isBlank()) && estacionActual != null){
            ficha.setEstacionAtencion(estacionActual);
        }
    }
    
    private void guardarFichaEnHistorial(Ficha ficha){
        try {
            cr.ac.una.tareaprograii.model.ListaFichas listaFichas = cr.ac.una.tareaprograii.model.ListaFichas.cargarFichas();
            listaFichas.ListaFichas.add(ficha);
            listaFichas.guardarFichas();
        } catch (Exception e) {
            System.out.println("Error guardando ficha en historial: " + e.getMessage());
        }
    }
    
    public ObservableList<Ficha> getFichasEnEspera(){
        return fichasEnEsperaObservable;
    }
    
    public ObservableList<Ficha> getFichasAtendiendo(){
        return FXCollections.unmodifiableObservableList(fichasAtendiendo);
    }
    
    public Ficha getUltimaFichaLlamada(){
        return ultimaFichaLlamada;
    }

    public ObservableList<Ficha> getHistorialLlamadas(){
        return FXCollections.unmodifiableObservableList(historialLlamadas);
    }
    
    public int getConteoPorTramite(String nombreTramite){
        return (int) colaFichas.stream().filter(f->f.getTramite() != null && f.getTramite().getNombre().equals(nombreTramite)).count();
    }
    
    public synchronized void limpiar(){
        colaFichas.clear();
        fichasAtendiendo.clear();
        historialLlamadas.clear();
        ultimaFichaLlamada = null;
    }

    private void registrarLlamada(Ficha ficha){
        if(ficha == null){
            return;
        }
        historialLlamadas.add(ficha);
        if(historialLlamadas.size() > LIMITE_HISTORIAL_LLAMADAS){
            historialLlamadas.remove(0, historialLlamadas.size() - LIMITE_HISTORIAL_LLAMADAS);
        }
    }
}
