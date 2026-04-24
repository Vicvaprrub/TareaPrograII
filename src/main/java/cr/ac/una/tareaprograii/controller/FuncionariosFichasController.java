/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package cr.ac.una.tareaprograii.controller;

import com.google.gson.Gson;
import cr.ac.una.tareaprograii.model.Cliente;
import cr.ac.una.tareaprograii.model.Estacion;
import cr.ac.una.tareaprograii.model.Ficha;
import cr.ac.una.tareaprograii.model.ListaClientes;
import cr.ac.una.tareaprograii.model.ListaSucursales;
import cr.ac.una.tareaprograii.model.ParametrosEmpresa;
import cr.ac.una.tareaprograii.model.Sucursal;
import cr.ac.una.tareaprograii.model.Tramite;
import cr.ac.una.tareaprograii.util.AppContext;
import cr.ac.una.tareaprograii.util.FlowController;
import cr.ac.una.tareaprograii.util.GeneradorColaFichas;
import cr.ac.una.tareaprograii.util.GeneradorPDFs;
import cr.ac.una.tareaprograii.util.Mensaje;
import cr.ac.una.tareaprograii.util.AudioSequencePlayer;
import java.nio.file.Files;
import java.nio.file.Path;
import io.github.palexdev.materialfx.controls.MFXButton;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.stage.Stage;

/**
 * FXML Controller class
 *
 * @author User
 */
public class FuncionariosFichasController extends Controller implements Initializable {

    @FXML
    private Label lblNombreEstacion;
    @FXML
    private Label lblUltimaFicha;
    @FXML
    private MFXButton btnLlamar;
    @FXML
    private MFXButton btnRepetir;
    @FXML
    private MFXButton btnLlamarPreferencial;
    @FXML
    private MFXButton btnLlamarEspecifico;
    
    private GeneradorColaFichas colaFichas;
    private final AudioSequencePlayer audioSequencePlayer = new AudioSequencePlayer();
    private Cliente clienteActual= null;
    private String nombreClienteActual = null;
    private Ficha ficha;

    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        colaFichas = GeneradorColaFichas.getInstance();
        configurarContextoAtencion();
        actualizarUltimaFicha();
    }    
    
    @Override
    public void initialize() {
      
    }

    @FXML
    // Metodo que llama la siguiente ficha disponible para atencion.
    private void onActionBtnLlamarSiguiente(ActionEvent event) {
        Ficha ficha = colaFichas.obtenerSiguiente();
        if(ficha != null){
            actualizarUltimaFicha();
            reproducirAudioFicha(ficha);
            
            new Mensaje().showModal(Alert.AlertType.INFORMATION, "Ficha llamada", getStage(), "Ficha " + GeneradorPDFs.obtenerCodigoFicha(ficha) + " - " + ficha.getCliente().getNombre());
            validarClientePorCedula(ficha);
        }
        else{
            new Mensaje().showModal(Alert.AlertType.WARNING, "Sin fichas", getStage(), "No hay fichas en espera");
        }
        
    }
    //valida la cédula en la ficha y si coincide con una deljson de registro de clientes muestra su info en una modal
    public void validarClientePorCedula(Ficha ficha){
    try {
        String content = Files.readString(Path.of("clientes.json"));
        Gson gson = new Gson();
        ListaClientes listaClientes = gson.fromJson(content, ListaClientes.class);

        if(listaClientes != null && listaClientes.ListaClientes != null){

            Cliente clienteEncontrado = listaClientes.ListaClientes.stream()
    .filter(c -> c.getCedula() != null &&
                 ficha.getCliente() != null &&
                 ficha.getCliente().getCedula() != null &&
                 c.getCedula().trim().equalsIgnoreCase(
                     ficha.getCliente().getCedula().trim()))
    .findFirst()
    .orElse(null);

            if(clienteEncontrado != null){

                //Guardar datos para la vista
                AppContext.getInstance().set("clienteSeleccionado", clienteEncontrado);
                AppContext.getInstance().set("fichaSeleccionada", ficha);
                

                //Abrir modal
                FlowController.getInstance().goViewInWindowModal(
                    "FuncionariosDetalleFichaView",
                    getStage(),
                    Boolean.FALSE
                );
                
                

            }
        }

    } catch (Exception e) {
        System.out.println("Error al validar cliente: " + e.getMessage());
    }
}
    

    @FXML
    // Metodo que repite la ultima ficha llamada por el sistema.
    private void onActionBtnRepetirLlamada(ActionEvent event) {
        colaFichas.repetirUltimaFicha();
        Ficha ficha = colaFichas.getUltimaFichaLlamada();
        if(ficha != null){
            reproducirAudioFicha(ficha);
            new Mensaje().showModal(Alert.AlertType.INFORMATION, "Ficha repetida", getStage(), "Ficha " + GeneradorPDFs.obtenerCodigoFicha(ficha) + " repetida");
        }
        else{
            new Mensaje().showModal(Alert.AlertType.WARNING, "Sin ficha", getStage(), "No hay ficha anterior para repetir");
        }
    }

    @FXML
    // Metodo que prioriza la llamada de una ficha preferencial.
    private void onActionBtnLlamarPreferencial(ActionEvent event) {
        Ficha ficha =colaFichas.obtenerPreferencial();
        if(ficha != null){
            validarClientePorCedula(ficha);
            actualizarUltimaFicha();
            reproducirAudioFicha(ficha);
            new Mensaje().showModal(Alert.AlertType.INFORMATION, "Ficha preferencial llamada", getStage(), "Ficha " + GeneradorPDFs.obtenerCodigoFicha(ficha) + " - " + ficha.getCliente().getNombre());
            validarClientePorCedula(ficha);
        }
        else{
            new Mensaje().showModal(Alert.AlertType.WARNING, "Sin fichas preferenciales", getStage(), "No hay fichas preferenciales en espera");
        }
    }

    @FXML
    // Metodo que abre la lista de clientes en espera para elegir una ficha especifica.
    private void onActionBtnLlamarEspecifica(ActionEvent event) {
        Stage stage = (Stage)((Node) event.getSource()).getScene().getWindow();
        FlowController.getInstance().goViewInWindowModal("TablaClientesEnEsperaView", stage, Boolean.FALSE);
        actualizarUltimaFicha();

        Ficha ficha = colaFichas.getUltimaFichaLlamada();
        if(ficha != null){
            validarClientePorCedula(ficha);
        }
    }
    
    // Metodo que actualiza la ficha mostrada como ultima llamada.
    private void actualizarUltimaFicha(){
        Ficha ultima = colaFichas.getUltimaFichaLlamada();
        if(ultima!= null){
            lblUltimaFicha.setText(GeneradorPDFs.obtenerCodigoFicha(ultima));
        }
        else{
            lblUltimaFicha.setText("Ninguna");
        }
    }
    
    // Metodo auxiliar que imprime un mensaje de audio en consola.
    private void reproducirAudio(String texto){
        System.out.println("Audio: " + texto);
    }

    // Metodo que reproduce el anuncio completo asociado a una ficha llamada.
    private void reproducirAudioFicha(Ficha ficha){
        audioSequencePlayer.reproducirAnuncioLlamada(ficha);
    }

    // Metodo que carga sucursal y estacion actuales para atender fichas.
    private void configurarContextoAtencion(){
        try {
            String content = Files.readString(Path.of("parametros.json"));
            Gson gson = new Gson();
            ParametrosEmpresa parametros = gson.fromJson(content, ParametrosEmpresa.class);
            String sucursalActual = normalizarTexto(parametros != null ? parametros.getSucursalActual() : null);
            String estacionActual = normalizarTexto(parametros != null ? parametros.getEstacionActual() : null);

            if(sucursalActual != null || estacionActual != null){
                if(sucursalActual != null && estacionActual != null){
                    lblNombreEstacion.setText(sucursalActual + " - " + estacionActual);
                } else if(estacionActual != null){
                    lblNombreEstacion.setText(estacionActual);
                }
                colaFichas.setContextoAtencion(sucursalActual, estacionActual);
                
                String contentSucursales = Files.readString(Path.of("sucursales.json"));
                ListaSucursales lista = gson.fromJson(contentSucursales, ListaSucursales.class);
                List<String> tramitesPermitidos = new ArrayList<>();

                for(Sucursal s : lista.ListaSucursales){
                    if(s.getNombre().equalsIgnoreCase(sucursalActual)){
        
                        for(Estacion e : s.getEstaciones()){
                            if(e.getNombre() != null && estacionActual != null && e.getNombre().trim().equalsIgnoreCase(estacionActual.trim())){

                                for(Tramite t : e.getTramites()){
                                    if(t.isActivo()){
                                        tramitesPermitidos.add(t.getNombre());
                                    }
                                }

                            }
                        }
                    }
                }

                colaFichas.setTramitesPermitidos(tramitesPermitidos);
                
            } else {
                colaFichas.setContextoAtencion(null, normalizarTexto(lblNombreEstacion.getText()));
            }
        } catch (Exception e) {
            colaFichas.setContextoAtencion(null, normalizarTexto(lblNombreEstacion.getText()));
        }
    }

    // Metodo que limpia espacios y devuelve null cuando el texto no aporta valor.
    private String normalizarTexto(String texto){
        if(texto == null){
            return null;
        }
        String limpio = texto.trim();
        return limpio.isEmpty() ? null : limpio;
    }
}
