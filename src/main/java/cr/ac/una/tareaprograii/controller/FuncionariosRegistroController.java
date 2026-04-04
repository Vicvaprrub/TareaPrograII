/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package cr.ac.una.tareaprograii.controller;

import io.github.palexdev.materialfx.controls.MFXButton;
import io.github.palexdev.materialfx.controls.MFXTextField;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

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
    private TableView<?> tvInformacionRegistro;
    @FXML
    private TableColumn<?, ?> tvColumnaCedula;
    @FXML
    private TableColumn<?, ?> tvColumnaNombre;
    @FXML
    private TableColumn<?, ?> tvColumnaEdad;

    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // TODO
    }    
    
    @Override
    public void initialize() {
      
    }
}
