/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package cr.ac.una.tareaprograii.controller;

import com.google.gson.Gson;
import cr.ac.una.tareaprograii.model.Cliente;
import cr.ac.una.tareaprograii.model.ListaClientes;
import cr.ac.una.tareaprograii.model.ParametrosEmpresa;
import cr.ac.una.tareaprograii.util.AppContext;
import cr.ac.una.tareaprograii.util.Mensaje;
import io.github.palexdev.materialfx.controls.MFXButton;
import io.github.palexdev.materialfx.controls.MFXTextField;
import java.io.IOException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;

/**
 * FXML Controller class
 *
 * @author User
 */
public class FuncionariosRegistroController extends Controller implements Initializable {

    @FXML
    private MFXTextField txfCedula;
    @FXML
    private MFXTextField txfNombre;
    @FXML
    private MFXTextField txfEdad;
    @FXML
    private MFXButton btnSeleccionarFoto;
    @FXML
    private MFXButton btnGuardarRegistro;
    @FXML
    private MFXButton btnLimpiarRegistro;
    @FXML
    private TableView<Cliente> tvInformacionRegistro;
    @FXML
    private TableColumn<Cliente, String> tvColumnaCedula;
    @FXML
    private TableColumn<Cliente, String> tvColumnaNombre;
    @FXML
    private TableColumn<Cliente, String> tvColumnaEdad;
    
    private ListaClientes ObjCliente;

    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        try {
            String content = Files.readString(Path.of("clientes.json"));
            Gson data = new Gson();
            ObjCliente = data.fromJson(content,ListaClientes.class);
        } catch (Exception e) {
        }
    }    
    
    @Override
    public void initialize() {
      
    }


    @FXML
    private void onActionBtnSeleccionarFoto(ActionEvent event) {
    }

    @FXML
    private void onActionBtnGuardar(ActionEvent event) {
        Cliente nuevoCliente = new Cliente(txfCedula.getText(), txfNombre.getText(), txfEdad.getText());
        ObjCliente.ListaClientes.add(nuevoCliente);
        
        try{
            Gson data = new Gson();
            java.nio.file.Files.writeString(Paths.get("clientes.json"), data.toJson(ObjCliente));
            new Mensaje().showModal(Alert.AlertType.INFORMATION, "", getStage(), "El Cliente se guardó correctamente.");
            txfCedula.clear();
            txfNombre.clear();
            txfEdad.clear();
        
            tvColumnaCedula.setCellValueFactory(new PropertyValueFactory<Cliente, String>("cedula"));
            tvColumnaNombre.setCellValueFactory(new PropertyValueFactory<Cliente, String>("nombre"));
            tvColumnaEdad.setCellValueFactory(new PropertyValueFactory<Cliente, String>("edad"));
            
            if(ObjCliente != null && ObjCliente.ListaClientes != null){
                for(Cliente cliente : ObjCliente.ListaClientes){
                  tvInformacionRegistro.getItems().add(cliente );
                    
                    
                    
                    
                    
                    
                }
            }
            
        }catch (IOException e){
            e.printStackTrace();
        }
    }

    @FXML
    private void onActionBtnLimpiar(ActionEvent event) {
        int selectedID = tvInformacionRegistro.getSelectionModel().getSelectedIndex();
        tvInformacionRegistro.getItems().remove(selectedID);
    }
}
