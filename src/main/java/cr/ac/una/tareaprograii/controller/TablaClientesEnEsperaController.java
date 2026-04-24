/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package cr.ac.una.tareaprograii.controller;

import cr.ac.una.tareaprograii.model.Ficha;
import cr.ac.una.tareaprograii.util.GeneradorColaFichas;
import cr.ac.una.tareaprograii.util.AudioSequencePlayer;
import cr.ac.una.tareaprograii.util.GeneradorPDFs;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Pos;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.Stage;

/**
 * FXML Controller class
 *
 * @author vicda
 */
public class TablaClientesEnEsperaController extends Controller implements Initializable {

    @FXML
    private TableView<Ficha> tvFichasPendientes;
    @FXML
    private TableColumn<Ficha, Integer> colNumero;
    @FXML
    private TableColumn<Ficha, String> colCliente;
    @FXML
    private TableColumn<Ficha, String> colTramite;
    @FXML
    private TableColumn<Ficha, Boolean> colPreferencial;
    
    private GeneradorColaFichas colaFichas;
    private final AudioSequencePlayer audioSequencePlayer = new AudioSequencePlayer();

    /**
     * Initializes the controller class.
     */
    @Override
    //genera una tabla con toda la cola de fichas en una sucursal para el método del botón de llamar específica
    public void initialize(URL url, ResourceBundle rb) {
        colaFichas = GeneradorColaFichas.getInstance();
        colNumero.setCellValueFactory(new PropertyValueFactory<>("numero"));
        colCliente.setCellValueFactory(cellData->{
            String nombreCliente= cellData.getValue().getCliente() != null ? cellData.getValue().getCliente().getNombre() : "S/N";
            return new javafx.beans.property.SimpleStringProperty(nombreCliente);
        });
        colTramite.setCellValueFactory(cellData ->{
            String nombreTramite = cellData.getValue().getTramite() != null ? cellData.getValue().getTramite().getNombre() : "S/N";
            return new javafx.beans.property.SimpleStringProperty(nombreTramite);
        });
        colPreferencial.setCellValueFactory(new PropertyValueFactory<>("preferencial"));
        colPreferencial.setCellFactory(column -> new TableCell<Ficha, Boolean>(){
            private final ImageView imageView = new ImageView();
            @Override
            protected void updateItem(Boolean item, boolean empty){
                super.updateItem(item, empty);
                if(empty || item == null || !item){
                    setGraphic(null);
                    setText(null);
                }
                else{
                    try {
                        Image image = new Image(getClass().getResourceAsStream("/cr/ac/una/tareaprograii/resource/Signo_de_preferencial.png"));
                        imageView.setImage(image);
                        imageView.setFitHeight(24);
                        imageView.setFitWidth(24);
                        imageView.setPreserveRatio(true);
                        setGraphic(imageView);
                        setAlignment(Pos.CENTER);
                        setText(null);
                    } catch (Exception e) {
                        setText("Check");
                    }
                }
            }
        });
        
        tvFichasPendientes.setItems(colaFichas.getFichasEnEspera());
        tvFichasPendientes.setOnMouseClicked(event->{
            if(event.getClickCount()==2){
                Ficha fichaSeleccionada = tvFichasPendientes.getSelectionModel().getSelectedItem();
                if(fichaSeleccionada != null){
                    Ficha fichaObtenida = colaFichas.obtenerPorNumero((fichaSeleccionada.getNumero()));
                    if(fichaObtenida != null){
                        audioSequencePlayer.reproducirCodigoFicha(GeneradorPDFs.obtenerCodigoFicha(fichaObtenida));
                    }
                    System.out.println("DEBUG - Ficha obtenida: "+ (fichaObtenida != null ? fichaObtenida.getNumero() : "null"));
                    Stage stage = (Stage) tvFichasPendientes.getScene().getWindow();
                    stage.close();
                }
            }
        });
    }

    @Override
    public void initialize() {
        
    }
    
}
