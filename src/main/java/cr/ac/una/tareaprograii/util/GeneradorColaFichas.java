/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cr.ac.una.tareaprograii.util;

import cr.ac.una.tareaprograii.model.Ficha;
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
    private static GeneradorColaFichas INSTANCE = null;
    private Queue<Ficha> colaFichas;
    private ObservableList<Ficha> fichasEnEsperaObservable;
    private ObservableList<Ficha> fichasAtendiendo;
    private Ficha ultimaFichaLlamada;
    private GeneradorColaFichas(){
        this.colaFichas = new LinkedList<>();
        this.fichasEnEsperaObservable= FXCollections.observableArrayList();
        this.fichasAtendiendo= FXCollections.observableArrayList();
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
        int index =0;
        for(Ficha f:colaFichas){
            index++;
        }
        for(Ficha f : colaFichas){
            if(f.isPreferencial() && !f.getEstado().equals("ATENDIENDO")){
                f.setEstado("ATENDIENDO");
                fichasAtendiendo.add(f);
                ultimaFichaLlamada = f;
                return f;
            }
        }
        for(Ficha f : colaFichas){ 
            if(!f.getEstado().equals("ATENDIENDO")){
                f.setEstado("ATENDIENDO");
                fichasAtendiendo.add(f);
                ultimaFichaLlamada = f;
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
            fichasAtendiendo.add(ficha);
            ultimaFichaLlamada = ficha;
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
            fichasAtendiendo.add(f);
            ultimaFichaLlamada = f;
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
        ficha.setEstado("COMPLETADA");
        fichasAtendiendo.remove(ficha);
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
    
    public int getConteoPorTramite(String nombreTramite){
        return (int) colaFichas.stream().filter(f->f.getTramite() != null && f.getTramite().getNombre().equals(nombreTramite)).count();
    }
    
    public synchronized void limpiar(){
        colaFichas.clear();
        fichasAtendiendo.clear();
        ultimaFichaLlamada = null;
    }
}
