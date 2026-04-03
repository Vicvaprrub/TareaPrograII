package cr.ac.una.tareaprograii.controller;

import cr.ac.una.tareaprograii.util.FlowController;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;

/**
 * FXML Controller class
 *
 * @author User
 */
public class AdministradorController extends Controller implements Initializable {

    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // TODO
    }    

    @FXML
    private void onActionBtnSucursales(ActionEvent event) {
        FlowController.getInstance().goView("AdministradorSucursalesView");
    }
    
    @Override
    public void initialize() {
      
    }

    @FXML
    private void onActionBtnSalir(ActionEvent event) {
        FlowController.getInstance().salir();
    }
}
