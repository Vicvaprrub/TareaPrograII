package cr.ac.una.tareaprograii.controller;

import cr.ac.una.tareaprograii.util.FlowController;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.control.Button;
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

    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // TODO
    }    

    @FXML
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
    private void onActionBtnRegresar(ActionEvent event) {
        FlowController.getInstance().goMain();
        ((Stage)btnRegresar.getScene().getWindow()).close();
    }

    @FXML
    private void onActionBtnRClientes(ActionEvent event) {
        Stage stage = (Stage)((Node) event.getSource()).getScene().getWindow();
        FlowController.getInstance().limpiarLoader("AdministradorParametrosView");
        FlowController.getInstance().goView("funcionariosRegistroView", stage);
    }

    @FXML
    private void onActionBtnEmpresa(ActionEvent event) {
        Stage stage = (Stage)((Node) event.getSource()).getScene().getWindow();
        FlowController.getInstance().limpiarLoader("AdministradorIndicadoresView");
        FlowController.getInstance().goView("AdministradorParametrosView", stage);
    }

    @FXML
    private void onActionBtnTramites(ActionEvent event) {
        Stage stage = (Stage)((Node) event.getSource()).getScene().getWindow();
        // Limpiar loaders anteriores para evitar conflictos de nodos
        FlowController.getInstance().limpiarLoader("AdministradorSucursalesView");
        FlowController.getInstance().goView("AdministradorTramitesView", stage);
    }

    @FXML
    private void onActionBtnIndicadores(ActionEvent event) {
        Stage stage = (Stage)((Node) event.getSource()).getScene().getWindow();
        FlowController.getInstance().limpiarLoader("AdministradorParametrosView");
        FlowController.getInstance().goView("AdministradorIndicadoresView", stage);
    }
    
}
