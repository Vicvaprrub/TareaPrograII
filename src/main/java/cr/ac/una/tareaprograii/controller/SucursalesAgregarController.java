/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package cr.ac.una.tareaprograii.controller;

import com.google.gson.Gson;
import cr.ac.una.tareaprograii.model.Estacion;
import cr.ac.una.tareaprograii.model.ListaSucursales;
import cr.ac.una.tareaprograii.model.ListaTramites;
import cr.ac.una.tareaprograii.model.Sucursal;
import cr.ac.una.tareaprograii.util.AppContext;
import cr.ac.una.tareaprograii.util.Mensaje;
import io.github.palexdev.materialfx.controls.MFXTextField;
import java.io.IOException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/**
 * FXML Controller class
 *
 * @author vicda
 */
public class SucursalesAgregarController extends Controller implements Initializable {

    @FXML
    private Button btnGuardar;
    @FXML
    private MFXTextField txfNombreSucursal;
    
    private ListaSucursales ObjSucursales;
    @FXML
    private MFXTextField txfCantidadEstaciones;
    @FXML
    private VBox vboxTramites;
    @FXML
    private GridPane gridEstaciones;
    @FXML
    private Button btnCancelar;
    @FXML
    private Button btnGuardarEst;//Est = Estaciones, nombre de la pestaña
    @FXML
    private Button btnCancelarEst;
    @FXML
    private Button btnCancelarTr;//Tr = Tramites, nombre de la pestaña
    @FXML
    private Button btnGuardarTr;

    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // TODO
    }    

    @Override
    public void initialize() {
        try {
            String content = Files.readString(Path.of("sucursales.json"));
            Gson data = new Gson();
            ObjSucursales = data.fromJson(content,ListaSucursales.class);
        } catch (IOException e){
            e.printStackTrace();
        }
    }

    @FXML
   private void onActionBtnGuardar(ActionEvent event) {
    try {
        int cantidadEstaciones = Integer.parseInt(txfCantidadEstaciones.getText());

        List<Estacion> estaciones = new ArrayList<>();
        for (int i = 0; i < cantidadEstaciones; i++) {
            Estacion estacion = new Estacion("Estacion" + (i + 1), false, new ArrayList<>());
            estaciones.add(estacion);
        }

        
        int nuevoId = 1;

        if (ObjSucursales != null && ObjSucursales.ListaSucursales != null && !ObjSucursales.ListaSucursales.isEmpty()) {
            for (Sucursal s : ObjSucursales.ListaSucursales) {
                if (s.getId() >= nuevoId) {
                    nuevoId = s.getId() + 1;
                }
            }
        }

        
        Sucursal nuevaSucursal = new Sucursal( txfNombreSucursal.getText(), estaciones, nuevoId);

        ObjSucursales.ListaSucursales.add(nuevaSucursal);

       
        Gson data = new Gson();
        java.nio.file.Files.writeString(Paths.get("sucursales.json"), data.toJson(ObjSucursales));

        
        AdministradorSucursalesController controller =
                (AdministradorSucursalesController) AppContext.getInstance().get("AdministradorSucursalesController");

        if (controller != null) {
            controller.agregarSucursalAlVBox(nuevaSucursal);
        }

        new Mensaje().showModal(Alert.AlertType.INFORMATION, "", getStage(),
                "La Sucursal se guardó correctamente.");

        ((Stage) btnGuardar.getScene().getWindow()).close();

    } catch (NumberFormatException e) {
        new Mensaje().showModal(Alert.AlertType.ERROR, "", getStage(),
                "Ingresa un numero valido en cantidad de estaciones.");
    } catch (IOException e) {
        e.printStackTrace();
    }
}

    @FXML
    private void onActionBtnCancelar(ActionEvent event) {
    }

    @FXML
    private void onActionBtnGuardarEst(ActionEvent event) {
    }

    @FXML
    private void onActionBtnCancelarEst(ActionEvent event) {
    }

    @FXML
    private void onActionBtnGuardarTr(ActionEvent event) {
    }

    @FXML
    private void onActionBtnCancelarTr(ActionEvent event) {
    }
    
}
