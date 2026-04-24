/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package cr.ac.una.tareaprograii.controller;

import com.google.gson.Gson;
import cr.ac.una.tareaprograii.model.Ficha;
import cr.ac.una.tareaprograii.model.ParametrosEmpresa;
import cr.ac.una.tareaprograii.util.FlowController;
import cr.ac.una.tareaprograii.util.GeneradorColaFichas;
import cr.ac.una.tareaprograii.util.GeneradorPDFs;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;
import javafx.animation.TranslateTransition;
import javafx.application.Platform;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.collections.ListChangeListener;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.Pane;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import javafx.util.Duration;

/**
 * FXML Controller class
 *
 * @author User
 */
public class ProyeccionController extends Controller implements Initializable {

    private static final double VELOCIDAD_CINTA_PIXELES_SEGUNDO = 120.0;
    private static final String TEXTO_CINTA_DEFECTO = "Bienvenido. Gracias por su paciencia.";
    private static final Duration INTERVALO_REFRESCO_CINTA = Duration.seconds(1);
    private static final int SEPARACION_MINIMA_CARACTERES = 80;

    @FXML
    private Button btnRegresar;
    @FXML
    private Label lblFichaActualNumero;
    @FXML
    private Label lblFichaActualDetalle;
    @FXML
    private Label lblUltima1;
    @FXML
    private Label lblUltima2;
    @FXML
    private Label lblUltima3;
    @FXML
    private Label lblUltima4;
    @FXML
    private Pane tickerViewport;
    @FXML
    private Label textoMovil;
    @FXML
    private Label lblReloj;
    
    private GeneradorColaFichas colaFichas;
    private final List<Label> labelsUltimas = new ArrayList<>();
    private TranslateTransition animacionCinta;
    private Timeline refrescoCinta;
    private String ultimoTextoCintaNormalizado;
    private Instant ultimaModificacionParametros;
    private final ListChangeListener<Ficha> historialListener = change -> actualizarPanelFichas();
    

    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        
        Timeline reloj = new Timeline(new KeyFrame(Duration.seconds(1), e -> {
    LocalTime ahora = LocalTime.now();
    lblReloj.setText(String.format("%02d:%02d:%02d", 
        ahora.getHour(), ahora.getMinute(), ahora.getSecond()));
        }));
        reloj.setCycleCount(Timeline.INDEFINITE);
        reloj.play();
        
        colaFichas = GeneradorColaFichas.getInstance();
        labelsUltimas.add(lblUltima1);
        labelsUltimas.add(lblUltima2);
        labelsUltimas.add(lblUltima3);
        labelsUltimas.add(lblUltima4);

        colaFichas.getHistorialLlamadas().addListener(historialListener);
        configurarTickerViewport();
        configurarReinicioAnimacion();
        iniciarRefrescoTextoCinta();
        actualizarPanelFichas();

        Platform.runLater(btnRegresar::toFront);
        Platform.runLater(this::reiniciarAnimacionCinta);
    }

    @Override
    public void initialize() {
        
    }

    @FXML
    // Metodo que detiene recursos de proyeccion y regresa al menu principal.
    private void onActionBtnRegresar(ActionEvent event) {
        if (colaFichas != null) {
            colaFichas.getHistorialLlamadas().removeListener(historialListener);
        }
        detenerRefrescoTextoCinta();
        detenerAnimacionCinta();
        FlowController.getInstance().goMain();
        ((Stage) btnRegresar.getScene().getWindow()).close();
    }

    // Metodo que actualiza la ficha actual y el historial mostrado en pantalla.
    private void actualizarPanelFichas() {
        List<Ficha> historial = colaFichas.getHistorialLlamadas();
        if (historial.isEmpty()) {
            lblFichaActualNumero.setText("--");
            lblFichaActualDetalle.setText("Esperando llamadas...");
            for (Label label : labelsUltimas) {
                label.setText("--");
            }
            return;
        }

        Ficha actual = historial.get(historial.size() - 1);
        lblFichaActualNumero.setText(formatearFicha(actual));
        lblFichaActualDetalle.setText(construirDetalle(actual));

        for (int i = 0; i < labelsUltimas.size(); i++) {
            int indice = historial.size() - 2 - i;
            labelsUltimas.get(i).setText(indice >= 0 ? formatearFicha(historial.get(indice)) : "--");
        }
    }

    // Metodo que convierte una ficha al codigo visible en la proyeccion.
    private String formatearFicha(Ficha ficha) {
        if (ficha == null) {
            return "--";
        }
        return GeneradorPDFs.obtenerCodigoFicha(ficha);
    }

    // Metodo que construye el texto de detalle para la ficha mostrada.
    private String construirDetalle(Ficha ficha) {
        if (ficha == null) {
            return "";
        }

        String tramite = ficha.getTramite() != null ? ficha.getTramite().getNombre() : "Tramite";
        String estacion = normalizarTexto(ficha.getEstacionAtencion());
        String sucursal = normalizarTexto(ficha.getSucursalAtencion());
        String ubicacion = estacion != null && sucursal != null
                ? estacion + " - " + sucursal
                : (estacion != null ? estacion : (sucursal != null ? sucursal : ""));

        return ubicacion.isBlank() ? tramite : tramite + " | " + ubicacion;
    }

    // Metodo que inicia la tarea periodica para refrescar el texto de la cinta.
    private void iniciarRefrescoTextoCinta() {
        refrescoCinta = new Timeline(new KeyFrame(INTERVALO_REFRESCO_CINTA, event -> refrescarTextoCintaSiCambio()));
        refrescoCinta.setCycleCount(Timeline.INDEFINITE);
        refrescoCinta.play();
        refrescarTextoCintaSiCambio();
    }

    // Metodo que detiene la tarea automatica de refresco de la cinta.
    private void detenerRefrescoTextoCinta() {
        if (refrescoCinta != null) {
            refrescoCinta.stop();
            refrescoCinta = null;
        }
    }

    // Metodo que recarga el texto de la cinta cuando detecta cambios en parametros.
    private void refrescarTextoCintaSiCambio() {
        try {
            Path rutaParametros = Path.of("parametros.json");
            Instant modificacionActual = Files.exists(rutaParametros) ? Files.getLastModifiedTime(rutaParametros).toInstant() : null;
            if (modificacionActual != null && modificacionActual.equals(ultimaModificacionParametros)) {
                return;
            }

            ultimaModificacionParametros = modificacionActual;
            String texto = TEXTO_CINTA_DEFECTO;
            if (Files.exists(rutaParametros)) {
                String content = Files.readString(rutaParametros);
                ParametrosEmpresa parametros = new Gson().fromJson(content, ParametrosEmpresa.class);
                String personalizado = normalizarTexto(parametros != null ? parametros.getTextoCintaProyeccion() : null);
                if (personalizado != null) {
                    texto = personalizado;
                }
            }

            String textoNormalizado = normalizarTexto(texto);
            if (textoNormalizado == null) {
                textoNormalizado = TEXTO_CINTA_DEFECTO;
            }

            if (!textoNormalizado.equals(ultimoTextoCintaNormalizado)) {
                ultimoTextoCintaNormalizado = textoNormalizado;
                textoMovil.setText(construirTextoCinta(textoNormalizado));
                Platform.runLater(this::reiniciarAnimacionCinta);
            }
        } catch (Exception e) {
            String fallback = TEXTO_CINTA_DEFECTO;
            if (!fallback.equals(ultimoTextoCintaNormalizado)) {
                ultimoTextoCintaNormalizado = fallback;
                textoMovil.setText(construirTextoCinta(fallback));
                Platform.runLater(this::reiniciarAnimacionCinta);
            }
        }
    }

    // Metodo que prepara el contenido repetido para la animacion de la cinta.
    private String construirTextoCinta(String textoBase) {
        int separacionCaracteres = calcularSeparacionCinta();
        String separador = " ".repeat(separacionCaracteres);
        return textoBase + separador + textoBase + separador;
    }

    // Metodo que calcula el espacio minimo entre repeticiones del texto.
    private int calcularSeparacionCinta() {
        double anchoViewport = tickerViewport != null ? tickerViewport.getWidth() : 0;
        double anchoEspacio = medirAnchoTexto(" ");
        if (anchoViewport <= 0 || anchoEspacio <= 0) {
            return SEPARACION_MINIMA_CARACTERES;
        }
        int separacionEstimadA = (int) Math.ceil(anchoViewport / anchoEspacio) + 20;
        return Math.max(SEPARACION_MINIMA_CARACTERES, separacionEstimadA);
    }

    // Metodo que mantiene compatibilidad con la configuracion de la cinta.
    private void configurarTextoCinta() {
        // Se mantiene por compatibilidad con la estructura actual, la cinta se arma al refrescar.
    }

    // Metodo que define el area visible donde se recorta la cinta.
    private void configurarTickerViewport() {
        Rectangle clip = new Rectangle();
        clip.widthProperty().bind(tickerViewport.widthProperty());
        clip.heightProperty().bind(tickerViewport.heightProperty());
        tickerViewport.setClip(clip);
    }

    // Metodo que registra eventos para reiniciar la animacion cuando cambia la vista.
    private void configurarReinicioAnimacion() {
        tickerViewport.widthProperty().addListener((obs, oldVal, newVal) -> reiniciarAnimacionCinta());
        tickerViewport.heightProperty().addListener((obs, oldVal, newVal) -> reiniciarAnimacionCinta());
        textoMovil.textProperty().addListener((obs, oldVal, newVal) -> reiniciarAnimacionCinta());
        textoMovil.fontProperty().addListener((obs, oldVal, newVal) -> reiniciarAnimacionCinta());
    }

    // Metodo que reinicia la animacion horizontal de la cinta de texto.
    private void reiniciarAnimacionCinta() {
        detenerAnimacionCinta();

        double anchoViewport = tickerViewport.getWidth();
        double anchoTexto = medirAnchoTexto(textoMovil.getText());
        if (anchoViewport <= 0 || anchoTexto <= 0) {
            return;
        }

        double inicio = anchoViewport;
        double fin = -anchoTexto;
        double distancia = inicio - fin;
        double segundos = distancia / VELOCIDAD_CINTA_PIXELES_SEGUNDO;

        animacionCinta = new TranslateTransition(Duration.seconds(segundos), textoMovil);
        animacionCinta.setFromX(inicio);
        animacionCinta.setToX(fin);
        animacionCinta.setCycleCount(TranslateTransition.INDEFINITE);
        animacionCinta.play();
    }

    // Metodo que detiene la animacion activa de la cinta.
    private void detenerAnimacionCinta() {
        if (animacionCinta != null) {
            animacionCinta.stop();
            animacionCinta = null;
        }
    }

    // Metodo que mide el ancho del texto para calcular la animacion.
    private double medirAnchoTexto(String texto) {
        if (texto == null || texto.isBlank()) {
            return 0;
        }
        Text medicion = new Text(texto);
        medicion.setFont(textoMovil.getFont());
        return medicion.getLayoutBounds().getWidth();
    }

    // Metodo que limpia espacios y devuelve null cuando el texto esta vacio.
    private String normalizarTexto(String texto) {
        if (texto == null) {
            return null;
        }
        String limpio = texto.trim();
        return limpio.isEmpty() ? null : limpio;
    }
}
