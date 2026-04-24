/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package cr.ac.una.tareaprograii.controller;

import com.google.gson.Gson;
import cr.ac.una.tareaprograii.model.ParametrosEmpresa;
import cr.ac.una.tareaprograii.util.FlowController;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.Stage;

/**
 * FXML Controller class
 *
 * @author vicda
 */
public class MenuPrincipalController extends Controller implements Initializable {

    @FXML
    private Button btnAdministrador;
    @FXML
    private Button btnFuncionarios;
    @FXML
    private Button btnKiosco;
    @FXML
    private Button btnProyeccion;
    @FXML
    private ImageView imgEmpresaLogo;
    @FXML
    private Label lblEmpresaNombre;
    @FXML
    private Label lblMenuSubtitulo;

    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        cargarDatosEmpresa();

        btnAdministrador.sceneProperty().addListener((obs, oldScene, newScene) -> {
            if (newScene != null) {
                Stage stage = (Stage) newScene.getWindow();
                if (stage != null) {
                    stage.setResizable(true);
                    stage.setMinWidth(920);
                    stage.setMinHeight(620);
                } else {
                    newScene.windowProperty().addListener((wObs, oldWin, newWin) -> {
                        if (newWin instanceof Stage) {
                            Stage s = (Stage) newWin;
                            s.setResizable(true);
                            s.setMinWidth(920);
                            s.setMinHeight(620);
                        }
                    });
                }
            }
        });
    }    

    private void cargarDatosEmpresa() {
        lblEmpresaNombre.setText("Empresa");
        lblMenuSubtitulo.setText("Seleccione un modulo para continuar");

        try {
            String content = Files.readString(Path.of("parametros.json"));
            Gson gson = new Gson();
            ParametrosEmpresa parametros = gson.fromJson(content, ParametrosEmpresa.class);

            if (parametros != null) {
                if (parametros.getNombre() != null && !parametros.getNombre().isBlank()) {
                    lblEmpresaNombre.setText(parametros.getNombre());
                }

                if (parametros.getRutaLogo() != null && !parametros.getRutaLogo().isBlank()) {
                    File archivoLogo = new File(parametros.getRutaLogo());
                    if (archivoLogo.exists()) {
                        imgEmpresaLogo.setImage(new Image(archivoLogo.toURI().toString()));
                    }
                }
            }
        } catch (Exception e) {
            // Mantiene valores por defecto si no existe archivo de parametros.
        }
    }
    
    @FXML
    private void onActionBtnAdministrador(ActionEvent event) {
        FlowController.getInstance().goViewInWindow("AdministradorView");
        ((Stage)btnAdministrador.getScene().getWindow()).close();
    }
    
    @FXML
    private void onActionBtnFuncionarios(ActionEvent event) {
        FlowController.getInstance().goViewInWindow("FuncionariosView");
        ((Stage)btnFuncionarios.getScene().getWindow()).close();
    }

    @FXML
    private void onActionBtnKiosco(ActionEvent event) {
        FlowController.getInstance().goViewInWindow("KioscoView");
        ((Stage)btnKiosco.getScene().getWindow()).close();
    }

    @FXML
    private void onActionBtnProyeccion(ActionEvent event) {
        FlowController.getInstance().goViewInWindow("ProyeccionView");
        ((Stage)btnProyeccion.getScene().getWindow()).close();
    }
    
    @FXML
    private void onActionBtnSalir(ActionEvent event) {
        FlowController.getInstance().salir();
    }

    @Override
    public void initialize() {
        
    }
    
}
