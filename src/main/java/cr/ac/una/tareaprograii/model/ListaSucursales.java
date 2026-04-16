/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cr.ac.una.tareaprograii.model;
import com.google.gson.Gson;
import cr.ac.una.tareaprograii.controller.AdministradorSucursalesController;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author vicda
 */
public class ListaSucursales {
    public List<Sucursal> ListaSucursales;
    
    
     public boolean guardarJason(){
        try {
            
            Path path = Paths.get("sucursales.json");
            if (Files.notExists(path)) {
                Files.createFile(path);
            }
            
            Gson data = new Gson();
            java.nio.file.Files.writeString(Paths.get("sucursales.json"), data.toJson(this));
            return true;
            
        }catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public static ListaSucursales leerJason(){
        try{
            
            Path path = Paths.get("sucursales.json");
            if (Files.notExists(path)) {
                Files.createFile(path);
                ListaSucursales ls = new ListaSucursales();
                ls.ListaSucursales = new ArrayList<Sucursal>();
                return ls;
            }else{
            
                String content = Files.readString(Path.of("sucursales.json"));
                Gson data = new Gson();
                return data.fromJson(content,ListaSucursales.class);
            }
            
        }
        catch(Exception ex){
            java.util.logging.Logger.getLogger(AdministradorSucursalesController.class.getName()).log(java.util.logging.Level.SEVERE, "Error cargando Sucursales", ex);
            return null;

        }
    }
    
    
    
}
