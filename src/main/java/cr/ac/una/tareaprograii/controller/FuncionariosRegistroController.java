/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package cr.ac.una.tareaprograii.controller;

import com.google.gson.Gson;
import cr.ac.una.tareaprograii.App;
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
import cr.ac.una.tareaprograii.util.Formato;
import java.awt.image.BufferedImage;
import javafx.application.Platform;
import javafx.embed.swing.SwingFXUtils;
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
    private ImageView imgFotoActual;
    @FXML
    private MFXButton btnTomarFoto;
    @FXML
    private TableColumn<Cliente, String> tvColumnaFoto;
    @FXML
    private MFXButton btnEditarRegistro;
    @FXML
    private MFXButton btnEliminarRegistro;
    
    private Cliente clienteEditando = null;
    
    private Webcam webcam;
    private boolean camaraActiva = false;
    private BufferedImage frameActual;
    @FXML
    private MFXTextField txfBusquedaCliente;
    @FXML
    private MFXButton btnCancelarAcciones;

    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        //carga los datos siempre al abrir la ventana en caso de que el json no esté vacío
        tvColumnaCedula.setCellValueFactory(new PropertyValueFactory<>("cedula"));
        tvColumnaNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        tvColumnaEdad.setCellValueFactory(new PropertyValueFactory<>("edad"));
        tvColumnaFoto.setCellValueFactory(new PropertyValueFactory<>("foto"));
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
        
        //Busqueda en tiempo real tanto para el campo de cédula como el de nombre
        txfBusquedaCliente.textProperty().addListener((observable, oldValue, newValue) -> {
            filtrarClientes(newValue);
        });
        //Formato para textfields de nombre y edad
        txfCedula.delegateSetTextFormatter(Formato.getInstance().cedulaFormat(12));
        txfNombre.delegateSetTextFormatter(Formato.getInstance().letrasFormat(50));
        txfEdad.delegateSetTextFormatter(Formato.getInstance().integerFormatEdad(110)); 

        try {
            String content = Files.readString(Path.of("clientes.json"));
            Gson data = new Gson();
            ObjCliente = data.fromJson(content,ListaClientes.class);
            
            if (ObjCliente != null && ObjCliente.ListaClientes != null) {
                tvInformacionRegistro.getItems().clear();
                tvInformacionRegistro.getItems().addAll(ObjCliente.ListaClientes);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        javafx.application.Platform.runLater(()->{
            Stage stage =getStage();
            if(stage != null){
                stage.setOnCloseRequest(event ->{
                    camaraActiva = false;
                    if(webcam != null && webcam.isOpen()){
                        webcam.close();
                    }
                });
            }
        });
    }    
    
    @Override
    public void initialize() {
        
    }
    //metodo que filta los clientes por cedula o nombre según si hay coincidencias
    private void filtrarClientes(String filtro) {
        tvInformacionRegistro.getItems().clear();

        if (ObjCliente == null || ObjCliente.ListaClientes == null) {
            return;
        }

        if (filtro == null || filtro.isEmpty()) {
            tvInformacionRegistro.getItems().addAll(ObjCliente.ListaClientes);
            return;
        }

        String filtroLower = filtro.toLowerCase();

        for (Cliente cliente : ObjCliente.ListaClientes) {
            if (cliente.getCedula().toLowerCase().contains(filtroLower) ||
                cliente.getNombre().toLowerCase().contains(filtroLower)) {

                tvInformacionRegistro.getItems().add(cliente);
            }
        }
    }
    //enciende la webcam del dispositivo
    private void iniciarCamara() {
        try{
        //lit solo inicia la camara y la abre
        webcam = Webcam.getDefault();
        if(webcam == null){
            System.out.println("No se encontro camara");
            return;
        }
        webcam.open();
        Thread.sleep(500);
        camaraActiva = true;
        Thread hilo = new Thread(() -> {
            while (camaraActiva) {
                try {
                    frameActual = webcam.getImage();
                    //si se cancela se ejecuta
                    if (frameActual != null && camaraActiva){
                    Image imagenFX = SwingFXUtils.toFXImage(frameActual, null);
                    Platform.runLater(() -> {
                        if(imgFotoActual != null && camaraActiva){
                            imgFotoActual.setImage(imagenFX);
                        }
                    });
                    }
                    Thread.sleep(30);

                } catch (Exception e) {
                    System.out.println("Error en hilo camara:"+ e.getMessage());
                    camaraActiva = false;
                }
            }
        });
        hilo.setDaemon(true);
        hilo.start();
        System.out.println("Camara iniciada correctamente");
        }catch(Exception e){
            System.out.println("Error iniciando camara: "+ e.getMessage());
            camaraActiva =false;
        }
    }
    //abre el explorador de archivos y permite elegir una imagen
    @FXML
    private void onActionBtnSeleccionarFoto(ActionEvent event) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Seleccionar Foto");

        fileChooser.getExtensionFilters().addAll(new FileChooser.ExtensionFilter("Imágenes", "*.png", "*.jpg", "*.jpeg")
    );
        
        File archivo = fileChooser.showOpenDialog(getStage());
        
        if (archivo != null) {
            try {
                // Crea carpeta si no existe
                File carpeta = new File("fotos");
                if (!carpeta.exists()) {
                    carpeta.mkdirs();
                }

                // Crea nombre para cada imagen
                String nombreArchivo = "foto_" + System.currentTimeMillis() + ".png";
                File destino = new File(carpeta, nombreArchivo);

                // Copia la imagen
                Files.copy(archivo.toPath(),destino.toPath(),java.nio.file.StandardCopyOption.REPLACE_EXISTING);

                // Guarda en ruta reletiva
                rutaFotoSeleccionada = "fotos/" + nombreArchivo;

                new Mensaje().showModal(Alert.AlertType.INFORMATION, "", getStage(), "Foto seleccionada correctamente.");

                imgFoto.setImage(new Image(destino.toURI().toString()));

            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
    //guarda todos los datos en el json luego de las validaciones necesarias y funciona tanto al haber editado como agegado nuevo
    @FXML
    private void onActionBtnGuardar(ActionEvent event) {
        
        try{
            if (txfCedula.getText().isEmpty() ||
                txfNombre.getText().isEmpty() ||
                txfEdad.getText().isEmpty()) {

                new Mensaje().showModal(Alert.AlertType.WARNING, "Campos vacíos", getStage(),"Debe completar todos los campos antes de guardar.");
                return;
            }
            
            if (rutaFotoSeleccionada == null) {
                new Mensaje().showModal(Alert.AlertType.ERROR, "", getStage(), "Debe seleccionar una foto.");
                return;
            }
            
            String cedula = txfCedula.getText().trim();
             //valida si ya una cedula está en el sistema
            for (Cliente c : ObjCliente.ListaClientes) {
                // ignora si se está editando
                if (clienteEditando != null && c == clienteEditando) {
                    continue;
                }

                if (c.getCedula().equals(cedula)) {
                    new Mensaje().showModal(Alert.AlertType.ERROR, "", getStage(), "Ya existe un cliente con esa cédula.");
                    return;
                }
            }
            
                        int longitud = txfCedula.getText().length();

            if (!(longitud == 9 || longitud == 12)) {
                new Mensaje().showModal(Alert.AlertType.ERROR, "", getStage(),
                "Identificación inválida. Debe tener 9 dígitos (cédula/pasaporte) o 12 dígitos (DIMEX).");
                return;
            }
            
            String nombre = txfNombre.getText().trim();
            
            if (nombre.length() < 2) {
                new Mensaje().showModal(Alert.AlertType.ERROR, "", getStage(),"El nombre debe tener al menos 2 caracteres.");
                return;
            }
            
            int edad = Integer.parseInt(txfEdad.getText());
            if (edad < 18){
                new Mensaje().showModal(Alert.AlertType.ERROR, "", getStage(), "El cliente debe ser mayor de edad.");
                return;
            }
                
            
            if (clienteEditando != null) {
                clienteEditando.setCedula(txfCedula.getText());
                clienteEditando.setNombre(txfNombre.getText());
                clienteEditando.setEdad(txfEdad.getText());
                clienteEditando.setFoto(rutaFotoSeleccionada);
                clienteEditando = null;
            } else {
                Cliente nuevoCliente = new Cliente(txfCedula.getText(), txfNombre.getText(), txfEdad.getText(), rutaFotoSeleccionada);
                ObjCliente.ListaClientes.add(nuevoCliente);
                        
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
            
            tvInformacionRegistro.getItems().clear();
            for(int i =0; i< ObjCliente.ListaClientes.size(); i++){
                tvInformacionRegistro.getItems().add(ObjCliente.ListaClientes.get(i));
            }
            
            
        }catch (IOException e){
            e.printStackTrace();
        }
    }
    //es el boton en cargado de encender la camara llamando un método y de tomar la foto a su segundo click
    @FXML
    private void onActionBtnTomarFoto(ActionEvent event) {
        Stage stage = getStage();
        if(stage != null && !stage.isAlwaysOnTop() && stage.getModality()==javafx.stage.Modality.NONE){
            abrirCamaraEnModal();
            return;
        }
        // Si la cámara no está activa la abre
        if (!camaraActiva) {
            imgFotoActual = imgFoto;
            iniciarCamara();
            new Mensaje().showModal(Alert.AlertType.INFORMATION, "", getStage(), "Cámara encendida.");
            return;
        }

        // Si ya está activa toma la foto
        if (frameActual == null) {
            new Mensaje().showModal(Alert.AlertType.ERROR, "", getStage(), "No se pudo tomar la foto.");
            return;
        }

        try {
            File carpeta = new File("fotos");
            if (!carpeta.exists()) carpeta.mkdirs();

            String nombre = "foto_" + System.currentTimeMillis() + ".png";
            File archivo = new File(carpeta, nombre);

            ImageIO.write(frameActual, "PNG", archivo);

            rutaFotoSeleccionada = "fotos/" + nombre;

            // detener cámara y tomar la foto
            camaraActiva = false;
            if (webcam != null && webcam.isOpen()) {
                webcam.close();
            }
        
            imgFoto.setImage(new Image(archivo.toURI().toString()));

            new Mensaje().showModal(Alert.AlertType.INFORMATION, "", getStage(), "Foto tomada correctamente.");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    //agrega los datos de una fila seleccionada en el table view a los espacios de txf y imgView para poder ser editados
    @FXML
    private void onActionBtnEditar(ActionEvent event) {
        Cliente cliente = tvInformacionRegistro.getSelectionModel().getSelectedItem();
        
        if (cliente == null) {
            new Mensaje().showModal(Alert.AlertType.WARNING, "Editar Cliente", getStage(),"Debe seleccionar un cliente para editar.");
            return;
        }
        
        if (cliente != null) {
            txfCedula.setText(cliente.getCedula());
            txfNombre.setText(cliente.getNombre());
            txfEdad.setText(cliente.getEdad());
            rutaFotoSeleccionada = cliente.getFoto();

            imgFoto.setImage(new Image(new File(cliente.getFoto()).toURI().toString()));
        }
        //Auxiliar del cliente a editar y eliminación del cliente antiguo
        clienteEditando = cliente;
        //ObjCliente.ListaClientes.remove(cliente);
    }
    //elimina los datos directamente del json al presionar una fila del table view y pulsar eliminar
    @FXML
    private void onActionBtnEliminar(ActionEvent event) {
        Cliente seleccionado = tvInformacionRegistro.getSelectionModel().getSelectedItem();
        
        if (seleccionado == null) {
            new Mensaje().showModal(Alert.AlertType.WARNING, "Eliminar Cliente", getStage(),"Debe seleccionar un cliente para eliminar.");
            return;
        }
        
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
    //en caso de camara encendida de manera accidental o datos ingresados sin mayor relevancia limpia toda la vista
    @FXML
    private void onActionBtnCancelarAcciones(ActionEvent event) {
        
        if (clienteEditando == null 
        && rutaFotoSeleccionada == null
        && txfCedula.getText().isBlank()
        && txfNombre.getText().isBlank()
        && txfEdad.getText().isBlank()
        && !camaraActiva) {

            new Mensaje().showModal(Alert.AlertType.WARNING,"Cancelar acción",getStage(),"No hay ninguna acción en curso para cancelar.");
            return;
        }
        
        txfCedula.clear();
        txfNombre.clear();
        txfEdad.clear();
        imgFoto.setImage(null);
        rutaFotoSeleccionada = null;
        
        camaraActiva = false;

        if (webcam != null && webcam.isOpen()) {
            webcam.close();
        }
        
        clienteEditando = null;
    }
    //abre la camara de manera modal para cuando la vista se encuentra abierta onView
    private void abrirCamaraEnModal(){
        Stage stageCamara = new Stage();
        stageCamara.setTitle("Capturar Foto");
        stageCamara.setWidth(460);
        stageCamara.setHeight(560);
        stageCamara.initModality(javafx.stage.Modality.APPLICATION_MODAL);
        javafx.scene.layout.VBox vbox = new javafx.scene.layout.VBox(10);
        vbox.getStyleClass().add("camera-modal-root");
        vbox.setAlignment(javafx.geometry.Pos.CENTER);
        vbox.setPadding(new javafx.geometry.Insets(10));
        ImageView imgCamara = new ImageView();
        imgCamara.getStyleClass().add("camera-modal-preview");
        imgCamara.setFitHeight(300);
        imgCamara.setFitWidth(420);
        imgCamara.setPreserveRatio(true);
        javafx.scene.control.Button btnCapturar = new javafx.scene.control.Button("Capturar Foto");
        btnCapturar.getStyleClass().add("camera-modal-button");
        
        btnCapturar.setOnAction(e->{
            try {
                File carpeta = new File("fotos");
                if(!carpeta.exists()) carpeta.mkdir();
                String nombre = "foto_" + System.currentTimeMillis() + ".png";
                File archivo = new File(carpeta, nombre);
                ImageIO.write(frameActual, "PNG", archivo);
                rutaFotoSeleccionada = "fotos/"+ nombre;
                camaraActiva = false;
                if(webcam != null && webcam.isOpen()){
                   webcam.close();
                }
                imgFoto.setImage(new Image(archivo.toURI().toString()));
                new Mensaje().showModal(Alert.AlertType.INFORMATION, "", getStage(),"Foto tomada correctamente");
                stageCamara.close();
            } catch (Exception ex) {
                ex.printStackTrace();   
            }
        });
        javafx.scene.layout.HBox actionBox = new javafx.scene.layout.HBox();
        actionBox.setAlignment(javafx.geometry.Pos.CENTER);
        actionBox.getChildren().add(btnCapturar);

        vbox.getChildren().addAll(imgCamara, actionBox);
        javafx.scene.Scene scene = new javafx.scene.Scene(vbox);
        scene.getStylesheets().add(App.class.getResource("view/Styles.css").toExternalForm());
        stageCamara.setScene(scene);
        stageCamara.setOnCloseRequest(event->{
            camaraActiva = false;
            if(webcam!=null && webcam.isOpen()){
                webcam.close();
            }
        });
        stageCamara.show();
        imgFotoActual = imgCamara;
        iniciarCamara();
    }
}
