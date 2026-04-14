package cr.ac.una.tareaprograii.controller;

import com.google.gson.Gson;
import cr.ac.una.tareaprograii.model.Estacion;
import cr.ac.una.tareaprograii.model.ListaSucursales;
import cr.ac.una.tareaprograii.model.ListaTramites;
import cr.ac.una.tareaprograii.model.Sucursal;
import cr.ac.una.tareaprograii.model.Tramite;
import java.io.IOException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;
import javafx.scene.input.ClipboardContent;
import javafx.scene.input.Dragboard;
import javafx.scene.input.TransferMode;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

/**
 * FXML Controller class
 *
 * @author vicda
 */
public class SucursalesEstacionesViewController extends Controller implements Initializable {
    
    private Tramite tramiteArrastrado;
    
    
    @FXML
    private VBox boxTramites;
    @FXML
    private HBox boxEstacion;
    
    private int sucursalId;
    
    public void setSucursalId(int pSucursalId){
        
        this.sucursalId = pSucursalId;
        
    }
    
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        
    }    

    @Override
    public void initialize() {
        
    }
    
    public void LoadData(int pSucursalId){
        this.sucursalId = pSucursalId;
        
        pintarTramites();
        pintarEstaciones();
    }
    
    //PRUEBA DRAG AND DROP!!!!
    
    private void pintarTramites(){
        boxTramites.getChildren().clear();
        ListaTramites ObjTramite = null;
        
        try {
            String content = Files.readString(Path.of("tramites.json"));
            Gson data = new Gson();
            ObjTramite = data.fromJson(content,ListaTramites.class);
        } catch (IOException e){
            e.printStackTrace();
        }
        
        if(ObjTramite != null){
        
            for(Tramite t: ObjTramite.ListaTramites){
                
                if(t.isActivo()){
                    Label label = new Label(t.getNombre());
                    label.setStyle("-fx-border-color: black; -fx-padding: 5;");

                    hacerDraggable(label,t);
                    boxTramites.getChildren().add(label);
                }
            }
        }
    }
    
    private void pintarEstaciones(){
        
        boxEstacion.getChildren().clear();
        
        ListaSucursales ObjSucursales = null;
        try{
        String content = Files.readString(Path.of("sucursales.json"));
            Gson data = new Gson();
            ObjSucursales = data.fromJson(content,ListaSucursales.class);
            
        }
        catch(Exception ex){
            java.util.logging.Logger.getLogger(AdministradorSucursalesController.class.getName()).log(java.util.logging.Level.SEVERE, "Error cargando Sucursales", ex);

        }
        
        for(Sucursal s : ObjSucursales.ListaSucursales){
            
            if(s.getId() == this.sucursalId){
                
                for(Estacion e : s.estaciones){
                    VBox caja = new VBox();
                    caja.setPrefSize(150,200);
                    caja.setStyle("-fx-border-color: blue; -fx-padding: 10;");

                    Label titulo = new Label(e.getNombre());
                    caja.getChildren().add(titulo);

                    hacerDroppable(caja, e);

                    boxEstacion.getChildren().add(caja);
                }
            }
        }
    }
    
    private void hacerDraggable(Label label, Tramite tramite){
        label.setOnDragDetected(event->{
            Dragboard db = label.startDragAndDrop(TransferMode.MOVE);
            
            ClipboardContent content = new ClipboardContent();
            content.putString(tramite.getNombre());
            
            db.setContent(content);
            tramiteArrastrado = tramite;
            event.consume();
        });
    }
    
    private void hacerDroppable(VBox caja, Estacion estacion){
        caja.setOnDragOver(event->{
           if(event.getGestureSource() != caja && event.getDragboard().hasString()) {
               event.acceptTransferModes(TransferMode.MOVE);
           }
           event.consume();
        });
        
        caja.setOnDragDropped(event->{
            boolean success = false;
            if(tramiteArrastrado != null){
                if(!estacion.getTramites().contains(tramiteArrastrado)){
                estacion.getTramites().add(tramiteArrastrado);
                Label nuevo = new Label(tramiteArrastrado.getNombre());
                nuevo.setStyle("-fx-border-color: green; -fx-padding: 5;");
                caja.getChildren().add(nuevo);
                success = true;
                }
            }
            event.setDropCompleted(success);
            event.consume();
        });
    }
}