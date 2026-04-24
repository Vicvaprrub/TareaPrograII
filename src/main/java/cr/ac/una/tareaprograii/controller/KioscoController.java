package cr.ac.una.tareaprograii.controller;


import cr.ac.una.tareaprograii.model.Estacion;
import cr.ac.una.tareaprograii.model.ListaSucursales;
import cr.ac.una.tareaprograii.model.ListaTramites;
import cr.ac.una.tareaprograii.model.Sucursal;
import cr.ac.una.tareaprograii.model.Tramite;
import cr.ac.una.tareaprograii.util.FlowController;
import com.google.gson.Gson;
import cr.ac.una.tareaprograii.model.Cliente;
import cr.ac.una.tareaprograii.model.Ficha;
import cr.ac.una.tareaprograii.model.ListaClientes;
import cr.ac.una.tareaprograii.model.ParametrosEmpresa;
import cr.ac.una.tareaprograii.util.AppContext;
import cr.ac.una.tareaprograii.util.FlowController;
import cr.ac.una.tareaprograii.util.Formato;
import cr.ac.una.tareaprograii.util.GeneradorColaFichas;
import cr.ac.una.tareaprograii.util.GeneradorPDFs;
import cr.ac.una.tareaprograii.util.Mensaje;
import io.github.palexdev.materialfx.controls.MFXButton;
import io.github.palexdev.materialfx.controls.MFXTextField;
import java.io.File;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ResourceBundle;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.event.ActionEvent;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;
/**
 * FXML Controller class
 *
 * @author User
 */
public class KioscoController extends Controller implements Initializable {

    @FXML
    private MFXButton btnImprimir;
    @FXML
    private MFXButton btnPreferencial;
    @FXML
    private BorderPane root;
    @FXML
    private MFXTextField txfCedula;
    @FXML
    private Button btnRegresar;
    @FXML
    private GridPane gpKioskoTramites;
    
    
    private ListaSucursales objSucursales;

    private String tramiteSeleccionado = null;
    private String nombreClienteActual = null;
    private boolean esPreferencial = false;
    private Cliente clienteActual= null;
    
    
    
    @FXML
    private ImageView imgvLogo;
    @FXML
    private Label lbNombreEmpresa;
    
    private ParametrosEmpresa ObjParametro;
    private String rutaLogoSeleccionado;
    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        
        
       txfCedula.textProperty().addListener((obs, oldVal, newVal)->{
    String cedula = newVal.trim();

    
});
        cargarTramites();
        //Formato
        txfCedula.delegateSetTextFormatter(Formato.getInstance().cedulaFormat(12));
        txfCedula.setTextFormatter(Formato.getInstance().cedulaFormat(12));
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

    //Aca se llama al teclado para agregar la cedula
        txfCedula.addEventFilter(MouseEvent.MOUSE_PRESSED, e -> {
    try {
        
        
        Stage stage = (Stage) txfCedula.getScene().getWindow();

        double x = txfCedula.localToScreen(txfCedula.getBoundsInLocal()).getMinX();
        double y = txfCedula.localToScreen(txfCedula.getBoundsInLocal()).getMaxY();

        
         FlowController.getInstance().goViewInWindowModalAtPosition("TecladoKioscoView",stage,false,x,y);

     
        TecladoKioscoController controller = (TecladoKioscoController) FlowController.getInstance().getController("TecladoKioscoView");

        controller.setCampoDestino(txfCedula);
        controller.setMostrarConfirmar(true);
        controller.setLimitePin(13);
     

    } catch (Exception ex) {
        ex.printStackTrace();
    }
});
    }    
    //Se busca la cedula en el sistema
    public void validarClientePorCedula(String cedula){
        try {
            String content = Files.readString(Path.of("clientes.json"));
            Gson gson = new Gson();
            ListaClientes listaClientes = gson.fromJson(content, ListaClientes.class);
            if(listaClientes != null && listaClientes.ListaClientes != null){
                Cliente clienteEncontrado = listaClientes.ListaClientes.stream().filter(c-> c.getCedula() != null && c.getCedula().equals(cedula)).findFirst().orElse(null);
                if(clienteEncontrado != null){
                    clienteActual = clienteEncontrado;
                    nombreClienteActual = clienteEncontrado.getNombre();
                    new Mensaje().showModal(Alert.AlertType.INFORMATION, "Bienvenido", getStage(), "Bienvenido de vuelta, " + clienteEncontrado.getNombre() + "!");
                    // Si la edad del cliente es mayor a 65, se asigna ficha preferencial automáticamente
                    if(!clienteEncontrado.getEdad().isBlank() && Integer.parseInt(clienteEncontrado.getEdad().trim()) >= 65){
                        esPreferencial = true;
                        new Mensaje().showModal(Alert.AlertType.INFORMATION, "Ficha Preferencial", getStage(), "Usted tendrá una ficha preferencial");
                    }
                }
                else{
                    clienteActual = null;
                    nombreClienteActual = null;
                    new Mensaje().showModal(Alert.AlertType.INFORMATION, "Bienvenido", getStage(), "Bienvenido! Por favor complete el formulario de registro");
                }
            }
        } catch (Exception e) {
            System.out.println("Error al validad cliente: " + e.getMessage());
            clienteActual = null;
            nombreClienteActual = null;
        }
    }
    //Lo hace preferencial
    @FXML
    public void onActionBtnPreferencial(ActionEvent event){
        Stage stage = (Stage)((Node) event.getSource()).getScene().getWindow();
        FlowController.getInstance().goViewInWindowModal("KioscoPinPreferencialView",stage,false);
        esPreferencial = true;
    }
    //Carga los tramites activos generando los botones dinamicamente
    private void cargarTramites(){
        objSucursales = ListaSucursales.leerJason();
        
        ListaTramites tramitesActivos = null;
        try {
            String content = Files.readString(Path.of("tramites.json"));
            Gson gson = new Gson();
            tramitesActivos = gson.fromJson(content, ListaTramites.class);
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        List<Tramite> lTramites = new ArrayList<Tramite>();
        
        for(Sucursal s : objSucursales.ListaSucursales){
            if(s.getId() == 2){
                for(Estacion e : s.estaciones){
                    for(Tramite t : e.getTramites()){
                        // Verificar si el trámite está activo en tramites.json
                        boolean esActivo = tramitesActivos != null && tramitesActivos.ListaTramites.stream()
                            .anyMatch(ta -> ta.getNombre().equals(t.getNombre()) && ta.isActivo());
                        
                        if(esActivo && !lTramites.stream().filter(o -> o.getNombre().equals(t.getNombre())).findFirst().isPresent()){
                            lTramites.add(t);
                        }
                    }
                }
            }
        }
        
        int gpx = 0,gpy = 0;
        
        for(Tramite t : lTramites){
            
            MFXButton b = new MFXButton(t.getNombre());
            b.setPrefSize(200, 80);
            b.setMinSize(200, 80);
            b.setMaxSize(200, 80);
            b.getStyleClass().add("jfx-btn");
            b.setOnAction(e->{ tramiteSeleccionado = t.getNombre();
                new Mensaje().showModal(Alert.AlertType.INFORMATION, "", getStage(), "Tramite seleccionado: "+ t.getNombre());
            });
            
            gpKioskoTramites.add(b, gpy, gpx);
            gpy++;
            if(gpy > 1){
                gpx++;
                gpy =0;
            }
        }
    }
    
    @Override
    public void initialize() {
        AppContext.getInstance().set("KioscoController", this);

    }

    @FXML
    private void onActionBtnRegresar(ActionEvent event) {
        FlowController.getInstance().goMain();
        ((Stage)btnRegresar.getScene().getWindow()).close();
    }

    @FXML
    // Metodo que valida datos y genera la ficha para impresion.
    private void onActionBtnImprimir(ActionEvent event) {
        String cedula = txfCedula.getText().trim();
        if(tramiteSeleccionado == null || tramiteSeleccionado.isEmpty()){
            new Mensaje().showModal(Alert.AlertType.ERROR, "Error", getStage(), "Debe seleccionar un tramite para continuar");
            return;
        }
        try {
            String cedulaFinal = cedula.isEmpty() ? "S-N" : cedula;
            String nombreFinal = nombreClienteActual != null ? nombreClienteActual : "Cliente";
            Ficha fichaGenerada = GeneradorPDFs.generarFichaPreferencial(cedulaFinal, nombreFinal, tramiteSeleccionado, esPreferencial);
            GeneradorColaFichas.getInstance().agregarFicha(fichaGenerada);
            new Mensaje().showModal(Alert.AlertType.INFORMATION, "Exito", getStage(), "Ficha generada y abierta correctamente");
            txfCedula.clear();
            tramiteSeleccionado = null;
            nombreClienteActual = null;
            clienteActual = null;
            esPreferencial = false;
        } catch (Exception e) {
            new Mensaje().showModal(Alert.AlertType.ERROR, "Error", getStage(), "Error al generar la ficha: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    public void  recargarTramites(){
        gpKioskoTramites.getChildren().clear();
        cargarTramites();
    }
    
    public void setTramiteSeleccionado(String nombreTramite){
        this.tramiteSeleccionado = nombreTramite;
    }
    
    public void setNombreClienteActual(String nombre){
        this.nombreClienteActual = nombre;
    }
    
    public boolean isEsPreferencial(){
        return esPreferencial;
    }
    
    public void setEsPreferencial(boolean preferencial){
        this.esPreferencial = preferencial;
    }
}