/*
 * Clase para manejar la lista de fichas completadas
 */
package cr.ac.una.tareaprograii.model;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import cr.ac.una.tareaprograii.util.LocalDateTypeAdapter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author vicda
 */
public class ListaFichas {
    public List<Ficha> ListaFichas;
    
    public ListaFichas(){
        this.ListaFichas = new ArrayList<>();
    }
    
    public static ListaFichas cargarFichas(){
        try {
            String content = Files.readString(Path.of("fichas.json"));
            Gson data = new GsonBuilder()
                    .registerTypeAdapter(LocalDate.class, new LocalDateTypeAdapter())
                    .create();
            ListaFichas lista = data.fromJson(content, ListaFichas.class);
            if(lista == null){
                lista = new ListaFichas();
            }
            return lista;
        } catch (IOException e) {
            return new ListaFichas();
        }
    }
    
    public boolean guardarFichas(){
        try {
            Gson data = new GsonBuilder()
                    .registerTypeAdapter(LocalDate.class, new LocalDateTypeAdapter())
                    .create();
            String json = data.toJson(this);
            Files.writeString(Paths.get("listaFichas.json"), json);
            return true;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }
}
