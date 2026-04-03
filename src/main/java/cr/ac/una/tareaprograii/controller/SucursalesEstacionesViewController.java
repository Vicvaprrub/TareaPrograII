package cr.ac.una.tareaprograii.controller;

import cr.ac.una.tareaprograii.model.Estacion;
import cr.ac.una.tareaprograii.model.Tramite;
import java.net.URL;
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
    
    private List<Tramite> listaTramites= new ArrayList<>();
    private List<Estacion> listaEstaciones= new ArrayList<>();
    @FXML
    private VBox boxTramites;
    @FXML
    private HBox boxEstacion;
    
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        
    }    

    @Override
    public void initialize() {
        cargarDatosEjemplo();
        pintarTramites();
        pintarEstaciones();
    }
    
    //PRUEBA DRAG AND DROP!!!!
    
    private void cargarDatosEjemplo(){
        listaTramites.add(new Tramite("Deposito", true));
        listaTramites.add(new Tramite("Retiro", true));
        listaTramites.add(new Tramite("Pago", true));
        
        listaEstaciones.add(new Estacion("Caja 1", false, new ArrayList<>()));
        listaEstaciones.add(new Estacion("Caja 2", true, new ArrayList<>()));
    }
    
    private void pintarTramites(){
        boxTramites.getChildren().clear();
        for(Tramite t: listaTramites){
            Label label = new Label(t.getNombre());
            label.setStyle("-fx-border-color: black; -fx-padding: 5;");
            
            hacerDraggable(label,t);
            boxTramites.getChildren().add(label);
        }
    }
    
    private void pintarEstaciones(){
        boxEstacion.getChildren().clear();
        
        for(Estacion e : listaEstaciones){
            VBox caja = new VBox();
            caja.setPrefSize(150,200);
            caja.setStyle("-fx-border-color: blue; -fx-padding: 10;");
            
            Label titulo = new Label(e.getNombre());
            caja.getChildren().add(titulo);
            
            hacerDroppable(caja, e);
            
            boxEstacion.getChildren().add(caja);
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
