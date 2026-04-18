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
import java.io.File;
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
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import com.github.sarxos.webcam.Webcam;
import java.awt.image.BufferedImage;
import javafx.scene.control.TableCell;
import javax.imageio.ImageIO;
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
    private TableView<Cliente> tvInformacionRegistro;
    @FXML
    private TableColumn<Cliente, String> tvColumnaCedula;
    @FXML
    private TableColumn<Cliente, String> tvColumnaNombre;
    @FXML
    private TableColumn<Cliente, String> tvColumnaEdad;
    
    private ListaClientes ObjCliente;
    
    private String rutaFotoSeleccionada;
    @FXML
    private ImageView imgFoto;
    @FXML
    private MFXButton btnTomarFoto;
    @FXML
    private TableColumn<Cliente, String> tvColumnaFoto;
    @FXML
    private MFXButton btnEditarRegistro;
    @FXML
    private MFXButton btnEliminarRegistro;
    
    private Cliente clienteEditando = null;
    

    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        //Código para que las fotos se vean en el table view
            
        tvColumnaFoto.setCellFactory(col -> new TableCell<Cliente, String>() {
            private final ImageView imageView = new ImageView();

            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                } else {
                    File file = new File(item);
                    imageView.setImage(new Image(file.toURI().toString()));
                    imageView.setFitHeight(50);
                    imageView.setFitWidth(50);
                    setGraphic(imageView);
                }
            }
        });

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

    private String tomarFotoCamara() {
    try {
        Webcam webcam = Webcam.getDefault();
        webcam.open();

        BufferedImage image = webcam.getImage();

        File carpeta = new File("fotos");
        if (!carpeta.exists()) {
        carpeta.mkdirs();
        }

        String nombreArchivo = "foto_" + System.currentTimeMillis() + ".png";
        File archivo = new File(carpeta, nombreArchivo);

        ImageIO.write(image, "PNG", archivo);

        webcam.close();
        return "fotos/" + nombreArchivo;

    } catch (Exception e) {
        e.printStackTrace();
        return null;
    }
}
    
    @FXML
    private void onActionBtnSeleccionarFoto(ActionEvent event) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Seleccionar Foto");

        fileChooser.getExtensionFilters().addAll(new FileChooser.ExtensionFilter("Imágenes", "*.png", "*.jpg", "*.jpeg")
    );
        
        File archivo = fileChooser.showOpenDialog(getStage());
        
        if (archivo != null) {
            try {
                // Crear carpeta si no existe
                File carpeta = new File("fotos");
                if (!carpeta.exists()) {
                    carpeta.mkdirs();
                }

                // Crear nombre único
                String nombreArchivo = "foto_" + System.currentTimeMillis() + ".png";
                File destino = new File(carpeta, nombreArchivo);

                // Copiar imagen
                Files.copy(archivo.toPath(),destino.toPath(),java.nio.file.StandardCopyOption.REPLACE_EXISTING);

                // Guardar ruta RELATIVA
                rutaFotoSeleccionada = "fotos/" + nombreArchivo;

                new Mensaje().showModal(Alert.AlertType.INFORMATION, "", getStage(), "Foto seleccionada correctamente.");

                imgFoto.setImage(new Image(destino.toURI().toString()));

            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    @FXML
    private void onActionBtnGuardar(ActionEvent event) {
        Cliente nuevoCliente = new Cliente(txfCedula.getText(), txfNombre.getText(), txfEdad.getText(), rutaFotoSeleccionada);
        ObjCliente.ListaClientes.add(nuevoCliente);
        
        try{
            if (rutaFotoSeleccionada == null) {
                new Mensaje().showModal(Alert.AlertType.ERROR, "", getStage(), "Debe seleccionar una foto.");
                return;
            }
            Gson data = new Gson();
            java.nio.file.Files.writeString(Paths.get("clientes.json"), data.toJson(ObjCliente));
            new Mensaje().showModal(Alert.AlertType.INFORMATION, "", getStage(), "El Cliente se guardó correctamente.");
            
            tvInformacionRegistro.getItems().clear();
            txfCedula.clear();
            txfNombre.clear();
            txfEdad.clear();
            imgFoto.setImage(null);
            rutaFotoSeleccionada = null;
        
            tvColumnaCedula.setCellValueFactory(new PropertyValueFactory<Cliente, String>("cedula"));
            tvColumnaNombre.setCellValueFactory(new PropertyValueFactory<Cliente, String>("nombre"));
            tvColumnaEdad.setCellValueFactory(new PropertyValueFactory<Cliente, String>("edad"));
            tvColumnaFoto.setCellValueFactory(new PropertyValueFactory<Cliente, String>("foto"));
            
            if(ObjCliente != null && ObjCliente.ListaClientes != null){
                for(Cliente cliente : ObjCliente.ListaClientes){
                    if (clienteEditando != null) {
                        clienteEditando.setCedula(txfCedula.getText());
                        clienteEditando.setNombre(txfNombre.getText());
                        clienteEditando.setEdad(txfEdad.getText());
                        clienteEditando.setFoto(rutaFotoSeleccionada);
                        clienteEditando = null;
                    } else {
                        tvInformacionRegistro.getItems().add(cliente );
                    }
                }
                tvInformacionRegistro.getItems().clear();
                for(int i =0; i< ObjCliente.ListaClientes.size(); i++){
                    tvInformacionRegistro.getItems().add(ObjCliente.ListaClientes.get(i));
                }
            }
            
        }catch (IOException e){
            e.printStackTrace();
        }
    }

    @FXML
    private void onActionBtnTomarFoto(ActionEvent event) {
        String ruta = tomarFotoCamara();
        
        if (ruta != null) {
            rutaFotoSeleccionada = ruta;

            new Mensaje().showModal(Alert.AlertType.INFORMATION, "", getStage(), "Foto tomada correctamente.");

            imgFoto.setImage(new Image(new File(ruta).toURI().toString()));
        }
    }

    @FXML
    private void onActionBtnEditar(ActionEvent event) {
        Cliente cliente = tvInformacionRegistro.getSelectionModel().getSelectedItem();
    
        if (cliente != null) {
            txfCedula.setText(cliente.getCedula());
            txfNombre.setText(cliente.getNombre());
            txfEdad.setText(cliente.getEdad());
            rutaFotoSeleccionada = cliente.getFoto();

            imgFoto.setImage(new Image(new File(cliente.getFoto()).toURI().toString()));
        }
        
        clienteEditando = cliente;
        ObjCliente.ListaClientes.remove(cliente);
    }

    @FXML
    private void onActionBtnEliminar(ActionEvent event) {
        Cliente seleccionado = tvInformacionRegistro.getSelectionModel().getSelectedItem();
        
        if (seleccionado != null) {
            boolean confirmar = new Mensaje().showConfirmation("Eliminar Cliente",getStage(),"¿Seguro que deseas eliminar el cliente seleccionado: " + seleccionado.getNombre() + "?");

            if (confirmar) {

                ObjCliente.ListaClientes.remove(seleccionado);

                try {
                    Gson data = new Gson();
                    Files.writeString(Paths.get("clientes.json"), data.toJson(ObjCliente));
                } catch (IOException e) {
                     e.printStackTrace();
                }
            }
            //Al eliminar limpia y carga la tabla
            tvInformacionRegistro.getItems().clear();
            for(int i =0; i< ObjCliente.ListaClientes.size(); i++){
                tvInformacionRegistro.getItems().add(ObjCliente.ListaClientes.get(i));
            }
        }
    }
}
