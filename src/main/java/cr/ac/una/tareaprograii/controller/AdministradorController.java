package cr.ac.una.tareaprograii.controller;

import com.google.gson.Gson;
import cr.ac.una.tareaprograii.model.ParametrosEmpresa;
import cr.ac.una.tareaprograii.util.FlowController;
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
public class AdministradorController extends Controller implements Initializable {

    @FXML
    private Button btnRegresar;
    @FXML
    private Button btnRClientes;
    @FXML
    private Button btnPEmpresa;
    @FXML
    private Button btnTramites;
    @FXML
    private Button btnSucursales;
    @FXML
    private Button btnIndicadores;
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

    @FXML
    // Metodo que abre la vista de sucursales desde el panel de administrador.
    private void onActionBtnSucursales(ActionEvent event) {
        Stage stage = (Stage)((Node) event.getSource()).getScene().getWindow();
        // Limpiar loaders anteriores para evitar conflictos de nodos
        FlowController.getInstance().limpiarLoader("AdministradorTramitesView");
        FlowController.getInstance().goView("AdministradorSucursalesView", stage);
    }
    
    @Override
    public void initialize() {
      
    }

    @FXML
    // Metodo que regresa al menu principal y cierra la ventana actual.
    private void onActionBtnRegresar(ActionEvent event) {
        FlowController.getInstance().goMain();
        ((Stage)btnRegresar.getScene().getWindow()).close();
    }

    @FXML
    // Metodo que navega al registro de clientes.
    private void onActionBtnRClientes(ActionEvent event) {
        Stage stage = (Stage)((Node) event.getSource()).getScene().getWindow();
        FlowController.getInstance().limpiarLoader("AdministradorParametrosView");
        FlowController.getInstance().goView("funcionariosRegistroView", stage);
    }

    @FXML
    // Metodo que abre la vista para configurar parametros de la empresa.
    private void onActionBtnEmpresa(ActionEvent event) {
        Stage stage = (Stage)((Node) event.getSource()).getScene().getWindow();
        FlowController.getInstance().limpiarLoader("AdministradorIndicadoresView");
        FlowController.getInstance().goView("AdministradorParametrosView", stage);
    }

    @FXML
    // Metodo que abre la vista de mantenimiento de tramites.
    private void onActionBtnTramites(ActionEvent event) {
        Stage stage = (Stage)((Node) event.getSource()).getScene().getWindow();
        // Limpiar loaders anteriores para evitar conflictos de nodos
        FlowController.getInstance().limpiarLoader("AdministradorSucursalesView");
        FlowController.getInstance().goView("AdministradorTramitesView", stage);
    }

    @FXML
    // Metodo que navega a la vista de indicadores.
    private void onActionBtnIndicadores(ActionEvent event) {
        Stage stage = (Stage)((Node) event.getSource()).getScene().getWindow();
        FlowController.getInstance().limpiarLoader("AdministradorParametrosView");
        FlowController.getInstance().goView("AdministradorIndicadoresView", stage);
    }
    
}
