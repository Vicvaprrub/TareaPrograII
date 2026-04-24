/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cr.ac.una.tareaprograii.util;

import com.google.gson.Gson;
import cr.ac.una.tareaprograii.model.Ficha;
import cr.ac.una.tareaprograii.model.ListaSucursales;
import cr.ac.una.tareaprograii.model.Sucursal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;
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
    private List<String> tramitesPermitidos;
    
    private void guardarCola(){
        try {
            Gson gson = new Gson();
            String json = gson.toJson(colaFichas);
            Files.writeString(Path.of("fichas.json"), json);
        } catch (Exception e) {
            System.out.println("Error guardando cola: " + e.getMessage());
        }
    }
    
    private void cargarCola(){
        try {
            String content = Files.readString(Path.of("fichas.json"));
            Gson gson = new Gson();

            Queue<Ficha> cola = gson.fromJson(content,
            new com.google.gson.reflect.TypeToken<LinkedList<Ficha>>(){}.getType());

            if(cola != null){
            this.colaFichas.addAll(cola);
            this.fichasEnEsperaObservable.addAll(cola);
            }

        } catch (Exception e) {
            System.out.println("No hay cola previa");
        }
    }
    
    public synchronized void setTramitesPermitidos(List<String> tramites){
        if(tramites == null || tramites.isEmpty()){
            this.tramitesPermitidos = null;
        } else {
            this.tramitesPermitidos = tramites;
        }
    }
    
    private GeneradorColaFichas(){
        this.colaFichas = new LinkedList<>();
        this.fichasEnEsperaObservable= FXCollections.observableArrayList();
        this.fichasAtendiendo= FXCollections.observableArrayList();
        this.historialLlamadas = FXCollections.observableArrayList();
        this.ultimaFichaLlamada=null;
        cargarCola();
    }
    
    // Metodo que retorna la unica instancia de la cola de fichas.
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
    
    // Metodo que agrega una ficha nueva a la cola de espera.
    public synchronized void agregarFicha(Ficha ficha){
        ficha.setEstado("ESPERA");
        colaFichas.add(ficha);
        fichasEnEsperaObservable.add(ficha);
        guardarCola();
    }
    
    // Metodo que obtiene y marca la siguiente ficha para atencion.
    public synchronized Ficha obtenerSiguiente(){
        if(colaFichas.isEmpty()){
            return null;
        }
        
        for(Ficha f : colaFichas){ 
            if(!f.getEstado().equals("ATENDIENDO") && !f.isPreferencial() && (tramitesPermitidos == null || 
        (f.getTramite() != null && 
         tramitesPermitidos.contains(f.getTramite().getNombre())))){
                colaFichas.remove(f);
                fichasEnEsperaObservable.remove(f);
                f.setEstado("ATENDIENDO");
                
                f.setHoraDeAtencion(LocalDate.now());
                aplicarContextoAtencion(f);
                
                fichasAtendiendo.add(f);
                ultimaFichaLlamada = f;
                registrarLlamada(f);
                guardarCola();
                return f;
            }
        }
        return null;
    }
    
    // Metodo que prioriza y obtiene la siguiente ficha preferencial.
    public synchronized Ficha obtenerPreferencial(){
        Optional<Ficha> preferencial = colaFichas.stream().filter(f -> f.isPreferencial()&& (tramitesPermitidos == null || 
        (f.getTramite() != null && 
         tramitesPermitidos.contains(f.getTramite().getNombre())))).findFirst();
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
    
    // Metodo que busca una ficha por numero y la pasa a atencion.
    public synchronized Ficha obtenerPorNumero(int numero){
        Optional<Ficha> ficha = colaFichas.stream().filter(f -> f.getNumero() == numero &&
        (tramitesPermitidos != null &&
         f.getTramite() != null &&
         tramitesPermitidos.contains(f.getTramite().getNombre()))).findFirst();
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
            guardarCola();
            return f;
        }
        return null;
    }
    
    // Metodo que vuelve a anunciar la ultima ficha llamada.
    public synchronized void repetirUltimaFicha(){
        if(ultimaFichaLlamada != null){
            System.out.println("Repitiendo llamada de la ficha #"+ ultimaFichaLlamada.getNumero());
        }
    }
    
    // Metodo que finaliza una ficha en atencion y la guarda en historial.
    public synchronized void completarFicha(Ficha ficha){
        aplicarContextoAtencion(ficha);
        ficha.setEstado("COMPLETADA");
        fichasAtendiendo.remove(ficha);
        guardarFichaEnHistorial(ficha);
    }

    // Metodo que define la sucursal y estacion usadas al atender fichas.
    public synchronized void setContextoAtencion(String sucursal, String estacion){
        this.sucursalActual = sucursal != null && !sucursal.trim().isEmpty() ? sucursal.trim() : null;
        this.estacionActual = estacion != null && !estacion.trim().isEmpty() ? estacion.trim() : null;
    }

    // Metodo que aplica el contexto de atencion a una ficha.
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
    
    // Metodo que persiste una ficha completada en el historial general.
    private void guardarFichaEnHistorial(Ficha ficha){
        try {
            cr.ac.una.tareaprograii.model.ListaFichas listaFichas = cr.ac.una.tareaprograii.model.ListaFichas.cargarFichas();
            listaFichas.ListaFichas.add(ficha);
            listaFichas.guardarFichas();
        } catch (Exception e) {
            System.out.println("Error guardando ficha en historial: " + e.getMessage());
        }
    }
    
    // Metodo que devuelve la lista observable de fichas en espera.
    public ObservableList<Ficha> getFichasEnEspera(){
        return fichasEnEsperaObservable;
    }
    
    // Metodo que devuelve la lista observable de fichas en atencion.
    public ObservableList<Ficha> getFichasAtendiendo(){
        return FXCollections.unmodifiableObservableList(fichasAtendiendo);
    }
    
    // Metodo que retorna la ultima ficha llamada.
    public Ficha getUltimaFichaLlamada(){
        return ultimaFichaLlamada;
    }

    // Metodo que devuelve el historial reciente de llamadas.
    public ObservableList<Ficha> getHistorialLlamadas(){
        return FXCollections.unmodifiableObservableList(historialLlamadas);
    }
    
    // Metodo que cuenta cuantas fichas hay en espera para un tramite.
    public int getConteoPorTramite(String nombreTramite){
        return (int) colaFichas.stream().filter(f->f.getTramite() != null && f.getTramite().getNombre().equals(nombreTramite)).count();
    }
    
    // Metodo que limpia toda la cola y reinicia el estado interno.
    public synchronized void limpiar(){
        colaFichas.clear();
        fichasAtendiendo.clear();
        historialLlamadas.clear();
        ultimaFichaLlamada = null;
    }

    // Metodo que registra una ficha en el historial con limite maximo.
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
