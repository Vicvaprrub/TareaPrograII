package cr.ac.una.tareaprograii.controller;

import com.google.gson.Gson;
import cr.ac.una.tareaprograii.model.Estacion;
import cr.ac.una.tareaprograii.model.ListaSucursales;
import cr.ac.una.tareaprograii.model.ListaTramites;
import cr.ac.una.tareaprograii.model.Sucursal;
import cr.ac.una.tareaprograii.model.Tramite;
import cr.ac.una.tareaprograii.util.Mensaje;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.ClipboardContent;
import javafx.scene.input.Dragboard;
import javafx.scene.input.TransferMode;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundImage;
import javafx.scene.layout.BackgroundPosition;
import javafx.scene.layout.BackgroundRepeat;
import javafx.scene.layout.BackgroundSize;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.RowConstraints;
import javafx.scene.layout.VBox;

/**
 * FXML Controller class
 *
 * @author vicda
 */
public class SucursalesEstacionesViewController extends Controller implements Initializable {
    
    private Tramite tramiteArrastrado;
    private Tramite tramiteArrastradoEliminar;
    private Estacion estacionEliminar;
    private VBox vBoxEliminar;
    private Label labelTramiteEliminar;
    private ListaSucursales ObjSucursales;
    
    @FXML
    private VBox boxTramites;
    
    private int sucursalId;
    @FXML
    private GridPane gpEstaciones;
    @FXML
    private Button btnGuardarTramiteEstacion;
    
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
        hacerDroppableEnTramites(boxTramites);
    }
    
    private void pintarEstaciones() {
        
        gpEstaciones.getChildren().clear();
        
        
        try{
        String content = Files.readString(Path.of("sucursales.json"));
            Gson data = new Gson();
            ObjSucursales = data.fromJson(content,ListaSucursales.class);
            
        }
        catch(Exception ex){
            java.util.logging.Logger.getLogger(AdministradorSucursalesController.class.getName()).log(java.util.logging.Level.SEVERE, "Error cargando Sucursales", ex);

        }
        
        int gpx = 0,gpy = 0;
        
        
    
        
        for(Sucursal s : ObjSucursales.ListaSucursales){
            
            if(s.getId() == this.sucursalId){
                
                for(Estacion e : s.estaciones){
                    VBox caja = new VBox();
                    caja.setPrefSize(150,200);
                    caja.setStyle("-fx-border-color: blue; -fx-padding: 10;");

                    Label titulo = new Label(e.getNombre());
                    
                    if(e.isPreferencial()){
                        
                        titulo.setText(e.getNombre() + " - Pref");
                    }
                    
                    
                    caja.getChildren().add(titulo);
                    for(Tramite t : e.getTramites()){
                
                        Label nuevo = new Label(t.getNombre());
                        nuevo.setStyle("-fx-border-color: green; -fx-padding: 5;");
                        
                        hacerDraggableEnEstaciones(nuevo, t, e, caja);
                        
                        caja.getChildren().add(nuevo);
                    }
                    
                    hacerDroppable(caja, e);
                    
                    gpEstaciones.add(caja, gpy, gpx);
                    
                    gpy++;
                    if(gpy > 3){
                        gpx++;
                        gpy =0;
                    }
                }
            }
        }
        
        gpEstaciones.getColumnConstraints().clear();
        for (int i = 0; i < 4; i++) {
            ColumnConstraints colConst = new ColumnConstraints();
            colConst.setPercentWidth(100.0 / 4);
            gpEstaciones.getColumnConstraints().add(colConst);
        }
        
        gpx++;
        gpEstaciones.getRowConstraints().clear();
        for (int i = 0; i < gpx; i++) {
            RowConstraints rowConst = new RowConstraints();
            rowConst.setPercentHeight(100.0 / gpx);
            gpEstaciones.getRowConstraints().add(rowConst);
        }
    }
    
    // Metodo que habilita arrastrar tramites desde la lista lateral.
    private void hacerDraggable(Label label, Tramite tramite){
        label.setOnDragDetected(event->{
            Dragboard db = label.startDragAndDrop(TransferMode.MOVE);
            
            ClipboardContent content = new ClipboardContent();
            content.putString(tramite.getNombre());
            
            db.setContent(content);
            tramiteArrastrado = tramite;
            tramiteArrastradoEliminar = null;
            event.consume();
        });
    }
    
    // Metodo que habilita arrastrar tramites desde una estacion para removerlos.
    private void hacerDraggableEnEstaciones(Label label, Tramite tramite, Estacion estacion, VBox caja){
        label.setOnDragDetected(event->{
            Dragboard db = label.startDragAndDrop(TransferMode.MOVE);
            
            ClipboardContent content = new ClipboardContent();
            content.putString(tramite.getNombre());
            
            db.setContent(content);
            tramiteArrastradoEliminar = tramite;
            estacionEliminar = estacion;
            vBoxEliminar = caja;
            labelTramiteEliminar = label;
            
            tramiteArrastrado = null;
            event.consume();
        });
    }
    
    // Metodo que permite soltar tramites en una estacion.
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
                if(!estacion.getTramites().stream().filter(o -> o.getNombre().equals(tramiteArrastrado.getNombre())).findFirst().isPresent()){
                estacion.getTramites().add(tramiteArrastrado);
                
                Label nuevo = new Label(tramiteArrastrado.getNombre());
                nuevo.setStyle("-fx-border-color: green; -fx-padding: 5;");
                
                hacerDraggableEnEstaciones(nuevo, tramiteArrastrado, estacion, caja);
                
                caja.getChildren().add(nuevo);
                success = true;
                }
            }
            event.setDropCompleted(success);
            event.consume();
        });
    }
    
    private void hacerDroppableEnTramites(VBox caja){
        caja.setOnDragOver(event->{
           if(event.getGestureSource() != caja && event.getDragboard().hasString()) {
               event.acceptTransferModes(TransferMode.MOVE);
           }
           event.consume();
        });
        
        caja.setOnDragDropped(event->{
            boolean success = false;
            if(tramiteArrastradoEliminar != null){
                
                estacionEliminar.getTramites().remove(tramiteArrastradoEliminar);
                vBoxEliminar.getChildren().remove(labelTramiteEliminar);
                success = true;                
            }
            event.setDropCompleted(success);
            event.consume();
        });
    }

    @FXML
    private void onActionBtnGuardarTramiteEstacion(ActionEvent event) {
        
        if(ObjSucursales.guardarJason()){
            
            new Mensaje().showModal(Alert.AlertType.INFORMATION, "", getStage(),
                "Los trámites se guardaron correctamente en estaciones.");
            
        }else{
            new Mensaje().showModal(Alert.AlertType.ERROR, "", getStage(),
                "Error al guardar trámites en estaciones.");
        }
    }
}