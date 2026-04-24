package cr.ac.una.tareaprograii.util;

import cr.ac.una.tareaprograii.App;
import java.io.IOException;
import java.util.HashMap;
import java.util.ResourceBundle;
import java.util.logging.Level;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.WindowEvent;
import cr.ac.una.tareaprograii.controller.Controller;
import cr.ac.una.tareaprograii.controller.SucursalesEstacionesViewController;
import io.github.palexdev.materialfx.css.themes.MFXThemeManager;
import io.github.palexdev.materialfx.css.themes.Themes;
import javafx.scene.layout.HBox;

public class FlowController {

    private static FlowController INSTANCE = null;
    private static Stage mainStage;
    private static ResourceBundle idioma;
    private static HashMap<String, FXMLLoader> loaders = new HashMap<>();

    private FlowController() {
    }

    private static void createInstance() {
        if (INSTANCE == null) {
            synchronized (FlowController.class) {
                if (INSTANCE == null) {
                    INSTANCE = new FlowController();
                }
            }
        }
    }

    public static FlowController getInstance() {
        if (INSTANCE == null) {
            createInstance();
        }
        return INSTANCE;
    }

    @Override
    public Object clone() throws CloneNotSupportedException {
        throw new CloneNotSupportedException();
    }

    public void InitializeFlow(Stage stage, ResourceBundle idioma) {
        getInstance();
        this.mainStage = stage;
        this.idioma = idioma;
    }

    private FXMLLoader getLoader(String name) {
        FXMLLoader loader = loaders.get(name);
        if (loader == null) {
            synchronized (FlowController.class) {
                if (loader == null) {
                    try {
                        loader = new FXMLLoader(App.class.getResource("view/" + name + ".fxml"), this.idioma);
                        loader.load();
                        loaders.put(name, loader);
                    } catch (Exception ex) {
                        loader = null;
                        java.util.logging.Logger.getLogger(FlowController.class.getName()).log(Level.SEVERE, "Creando loader [" + name + "].", ex);
                    }
                }
            }
        }
        return loader;
    }

    public void goMain() {
        try {
            // Limpiar todos los loaders cacheados de las subvistas para evitar corrupción de estado
            limpiarLoader("FuncionariosView");
            limpiarLoader("funcionariosRegistroView");
            limpiarLoader("FuncionariosFichasView");
            limpiarLoader("AdministradorView");
            limpiarLoader("AdministradorSucursalesView");
            limpiarLoader("AdministradorTramitesView");
            limpiarLoader("SucursalesEstacionesView");
            limpiarLoader("KioscoView");
            limpiarLoader("KioscoPinPreferencialView");
            limpiarLoader("ProyeccionView");
            limpiarLoader("AdministradorParametrosView");
            limpiarLoader("AdministradorIndicadoresView");
            limpiarLoader("FuncionariosDetalleFichaView");
            
            this.mainStage.setScene(new Scene(FXMLLoader.load(App.class.getResource("view/MenuPrincipalView.fxml"), this.idioma)));
            MFXThemeManager.addOn(this.mainStage.getScene(), Themes.DEFAULT, Themes.LEGACY);
            this.mainStage.setResizable(true);
            this.mainStage.setMinWidth(920);
            this.mainStage.setMinHeight(620);
            this.mainStage.show();
        } catch (IOException ex) {
            java.util.logging.Logger.getLogger(FlowController.class.getName()).log(Level.SEVERE, "Error inicializando la vista base.", ex);
        }
    }

    public void goView(String viewName) {
        goView(viewName, "Center", null);
    }

    public void goView(String viewName, String accion) {
        goView(viewName, "Center", accion);
    }

    public void goView(String viewName, Stage stage) {
        goView(viewName, "Center", null, stage);
    }

    public void goView(String viewName, String location, String accion) {
        goView(viewName, location, accion, null);
    }

    public void goView(String viewName, String location, String accion, Stage customStage) {
        FXMLLoader loader = getLoader(viewName);
        Controller controller = loader.getController();
        //controller.setAccion(accion);
        controller.initialize();
        Stage stage = controller.getStage();
        if (stage == null) {
            stage = customStage != null ? customStage : this.mainStage;
            controller.setStage(stage);
        }
        switch (location) {
            case "Center":
                
                BorderPane borderPane = (BorderPane) stage.getScene().getRoot();
                VBox vbox = (VBox)borderPane.getCenter();
                vbox.getChildren().clear();
                vbox.getChildren().add(loader.getRoot());
                        
                /*VBox vBox = ((VBox) ((BorderPane) stage.getScene().getRoot()).getCenter());
                vBox.getChildren().clear();
                vBox.getChildren().add(loader.getRoot());*/
                break;
            case "Top":
                BorderPane borderPane2 = (BorderPane) stage.getScene().getRoot();
                HBox hBox = (HBox)borderPane2.getTop();
                hBox.getChildren().clear();
                hBox.getChildren().add(loader.getRoot());
                break;
            case "Bottom":
                break;
            case "Right":
                break;
            case "Left":
                break;
            default:
                break;
        }
    }

    public void goViewInStage(String viewName, Stage stage) {
        FXMLLoader loader = getLoader(viewName);
        Controller controller = loader.getController();
        controller.setStage(stage);
        controller.initialize();
        if(stage.getScene() == null){
            stage.setScene(new Scene(loader.getRoot()));
        }
        else{
            stage.getScene().setRoot(loader.getRoot());
        }
        MFXThemeManager.addOn(stage.getScene(), Themes.DEFAULT, Themes.LEGACY);
        
    }

    public void goViewInWindow(String viewName) {
        FXMLLoader loader = getLoader(viewName);
        Controller controller = loader.getController();
        controller.initialize();
        Stage stage = new Stage();
        /*stage.getIcons().add(new Image("cr/ac/una/unaplanilla/resource/LogoUNArojo.png"));*/
        stage.setTitle(controller.getNombreVista());
        stage.setOnHidden((WindowEvent event) -> {
            controller.getStage().getScene().setRoot(new Pane());
            controller.setStage(null);
        });
        controller.setStage(stage);
        Parent root = loader.getRoot();
        Scene scene = new Scene(root);
        MFXThemeManager.addOn(scene, Themes.DEFAULT, Themes.LEGACY);
        stage.setScene(scene);
        stage.centerOnScreen();
        stage.show();
    }

    public void goViewInWindowParaSucursal(String viewName, int id) {
        FXMLLoader loader = getLoader(viewName);
        SucursalesEstacionesViewController controller = loader.getController();
        controller.initialize();
        controller.LoadData(id);
        Stage stage = new Stage();
        //stage.getIcons().add(new Image("cr/ac/una/unaplanilla/resource/LogoUNArojo.png"));/
        stage.setTitle(controller.getNombreVista());
        stage.setOnHidden((WindowEvent event) -> {
            controller.getStage().getScene().setRoot(new Pane());
            controller.setStage(null);
        });
        controller.setStage(stage);
        Parent root = loader.getRoot();
        Scene scene = new Scene(root);
        MFXThemeManager.addOn(scene, Themes.DEFAULT, Themes.LEGACY);
        stage.setScene(scene);
        stage.centerOnScreen();
        stage.show();
    }
    
    public void goViewInWindowModal(String viewName, Stage parentStage, Boolean resizable) {
        FXMLLoader loader = getLoader(viewName);
        Controller controller = loader.getController();
        controller.initialize();
        Stage stage = new Stage();
        /*stage.getIcons().add(new Image("cr/ac/una/unaplanilla/resource/LogoUNArojo.png"));*/
        stage.setTitle(controller.getNombreVista());
        stage.setResizable(resizable);
        stage.setOnHidden((WindowEvent event) -> {
            controller.getStage().getScene().setRoot(new Pane());
            controller.setStage(null);
        });
        controller.setStage(stage);
        Parent root = loader.getRoot();
        Scene scene = new Scene(root);
        MFXThemeManager.addOn(scene, Themes.DEFAULT, Themes.LEGACY);
        stage.setScene(scene);
        stage.initModality(Modality.WINDOW_MODAL);
        stage.initOwner(parentStage);
        stage.centerOnScreen();
        stage.showAndWait();

    }
//Metodo para Abrir la ventana exactamente abajo de un texfield
    public void goViewInWindowModalAtPosition(String viewName, Stage parentStage, Boolean resizable, double x, double y) {
    FXMLLoader loader = getLoader(viewName);
    Controller controller = loader.getController();
    controller.initialize();

    Stage stage = new Stage();
    stage.setTitle(controller.getNombreVista());
    stage.setResizable(resizable);

    stage.setOnHidden((WindowEvent event) -> {
        controller.getStage().getScene().setRoot(new Pane());
        controller.setStage(null);
    });

    controller.setStage(stage);
    Parent root = loader.getRoot();
    Scene scene = new Scene(root);
    MFXThemeManager.addOn(scene, Themes.DEFAULT, Themes.LEGACY);

    stage.setScene(scene);
    stage.initModality(Modality.WINDOW_MODAL);
    stage.initOwner(parentStage);

    stage.setX(x);
    stage.setY(y);

    stage.show();
}
    
    public Controller getController(String viewName) {
        return getLoader(viewName).getController();
    }
    
    public void limpiarLoader(String view){
        this.loaders.remove(view);
    }

    public static void setIdioma(ResourceBundle idioma) {
        FlowController.idioma = idioma;
    }
    
    public ResourceBundle getIdioma() {
        return this.idioma;
    }
    
    public void initialize() {
        this.loaders.clear();
    }

    public void salir() {
        this.mainStage.close();
    }

}
