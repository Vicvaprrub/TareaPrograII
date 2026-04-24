/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package cr.ac.una.tareaprograii.controller;

import com.google.gson.Gson;
import cr.ac.una.tareaprograii.model.ParametrosEmpresa;
import cr.ac.una.tareaprograii.util.FlowController;
import io.github.palexdev.materialfx.controls.MFXButton;
import java.io.File;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.Stage;

/**
 * FXML Controller class
 *
 * @author User
 */
public class FuncionariosController extends Controller implements Initializable {

    @FXML
    private MFXButton btnRegistroClientes;
    @FXML
    private MFXButton btnGestionDefichas;
    @FXML
    private Label lblNombreFuncionario;
    @FXML
    private Button btnRegresar;
    @FXML
    private Label lbNombreEmpresa;
    @FXML
    private ImageView imgvLogo;
    
    private ParametrosEmpresa ObjParametro;
    private String rutaLogoSeleccionado;

    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // TODO
        //lee el json y carga los parametros de la empresa
        try{ 
            String content = Files.readString(Path.of("parametros.json"));
            Gson data = new Gson();
            ObjParametro = data.fromJson(content,ParametrosEmpresa.class);
            
            if(ObjParametro != null){
                lbNombreEmpresa.setText(ObjParametro.getNombre() != null ? ObjParametro.getNombre() : "");
                rutaLogoSeleccionado = ObjParametro.getRutaLogo();
                if(rutaLogoSeleccionado != null && !rutaLogoSeleccionado.isEmpty()){
                    File archivoLogo = new File(rutaLogoSeleccionado);
                    if(archivoLogo.exists()){
                        imgvLogo.setImage(new Image(archivoLogo.toURI().toString()));
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }    
    
    @Override
    public void initialize() {
      
    }

    @FXML
    //abre la ventana de registro de clientes
    private void onActionBtnRegistroClientes(ActionEvent event) {
        Stage stage = (Stage)((Node) event.getSource()).getScene().getWindow();
        // Limpiar el loader anterior antes de cargar el nuevo
        FlowController.getInstance().limpiarLoader("FuncionariosFichasView");
        FlowController.getInstance().goViewInWindowModal("FuncionariosRegistroView", stage, Boolean.FALSE);
    }

    @FXML
    //abre la ventana de gestión de fichas
    private void onActionBtnGestionDeFichas(ActionEvent event) {
        Stage stage = (Stage)((Node) event.getSource()).getScene().getWindow();
        // Limpiar el loader anterior antes de cargar el nuevo
        FlowController.getInstance().limpiarLoader("FuncionariosRegistroView");
        FlowController.getInstance().goView("FuncionariosFichasView", stage);
    }

    @FXML
    private void onActionBtnRegresar(ActionEvent event) {
        FlowController.getInstance().goMain();
        ((Stage)btnRegresar.getScene().getWindow()).close();
    }
    
}
