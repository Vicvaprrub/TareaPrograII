/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package cr.ac.una.tareaprograii.controller;

import cr.ac.una.tareaprograii.model.Cliente;
import cr.ac.una.tareaprograii.model.Ficha;
import cr.ac.una.tareaprograii.model.Tramite;
import cr.ac.una.tareaprograii.util.AppContext;
import java.io.File;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

/**
 * FXML Controller class
 *
 * @author User
 */
public class FuncionariosDetalleFichaController extends Controller implements Initializable {

    @FXML
    private TableView<Ficha> tvInfoFicha;
    @FXML
    private TableView<Cliente> tvInfoFichaCliente;
    @FXML
    private TableColumn<Ficha, String> tvColumnaTramite;
    @FXML
    private TableColumn<Ficha, String> tvColumnaPreferencial;
    @FXML
    private TableColumn<Cliente, String> tvColumnaCedula;
    @FXML
    private TableColumn<Cliente, String> tvColumnaNombre;
    @FXML
    private TableColumn<Cliente, String> tvColumnaEdad;
    @FXML
    private TableColumn<Cliente, String> tvColumnaFoto;

    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // TODO
        //recibe un cliente y ficha ligados entre sí, y los muestra en una modal al llamar una ficha
        Cliente cliente = (Cliente) AppContext.getInstance().get("clienteSeleccionado");
        Ficha ficha = (Ficha) AppContext.getInstance().get("fichaSeleccionada");
        
        tvInfoFichaCliente.getItems().clear();
        tvInfoFicha.getItems().clear();

        if(cliente != null && ficha != null){

            tvColumnaCedula.setCellValueFactory(data -> 
                new SimpleStringProperty(cliente.getCedula()));

            tvColumnaNombre.setCellValueFactory(data -> 
                new SimpleStringProperty(cliente.getNombre()));
            
            tvColumnaEdad.setCellValueFactory(data -> 
                new SimpleStringProperty(cliente.getEdad()));
            
            tvColumnaTramite.setCellValueFactory(data -> 
                new SimpleStringProperty(ficha.getTramite().getNombre()));

            tvColumnaPreferencial.setCellValueFactory(data -> 
                new SimpleStringProperty(ficha.isPreferencial() ? "Sí" : "No"));

            tvColumnaFoto.setCellValueFactory(data -> 
                new SimpleStringProperty(cliente.getFoto()));

            // Mostrar imagen
            tvColumnaFoto.setCellFactory(col -> new TableCell<Cliente, String>() {
            private final ImageView imageView = new ImageView();

            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                } else {
                    File file = new File(item);
                    imageView.setImage(new Image(file.toURI().toString()));
                    imageView.setFitHeight(50);
                    imageView.setFitWidth(50);
                    setGraphic(imageView);
                }
            }
            });

            tvInfoFichaCliente.getItems().add(cliente);
            tvInfoFicha.getItems().add(ficha);
        }
    }

    @Override
    public void initialize() {
        
    }
}