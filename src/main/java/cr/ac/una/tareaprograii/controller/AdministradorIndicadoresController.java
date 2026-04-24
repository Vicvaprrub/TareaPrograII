/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package cr.ac.una.tareaprograii.controller;

import com.google.gson.Gson;
import cr.ac.una.tareaprograii.model.Ficha;
import cr.ac.una.tareaprograii.model.ListaFichas;
import cr.ac.una.tareaprograii.model.ListaSucursales;
import cr.ac.una.tareaprograii.model.Sucursal;
import io.github.palexdev.materialfx.controls.MFXButton;
import io.github.palexdev.materialfx.controls.MFXDatePicker;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.ResourceBundle;
import java.util.Set;
import java.util.stream.Collectors;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;

/**
 * FXML Controller class
 *
 * @author vicda
 */
public class AdministradorIndicadoresController extends Controller implements Initializable {

    @FXML
    private ComboBox<String> cmbSucursal;
    
    @FXML
    private ComboBox<String> cmbEstacion;
    
    @FXML
    private MFXDatePicker dpFechaInicio;
    
    @FXML
    private MFXDatePicker dpFechaFin;
    
    @FXML
    private MFXButton btnFiltrar;
    
    @FXML
    private BarChart<Number, String> barChartClientes;
    
    @FXML
    private BarChart<String, Number> barChartTramites;
    
    @FXML
    private BarChart<Number, String> barChartEstaciones;
    
    private ListaFichas listaFichas;
    private ListaSucursales listaSucursales;

    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // TODO
    }    

    @Override
    public void initialize() {
        cargarDatos();
        inicializarFiltros();
        cargarGraficos(null, null, null, null);
    }
    
    // Metodo que carga las fichas y sucursales para trabajar los indicadores.
    private void cargarDatos(){
        try {
            listaFichas = ListaFichas.cargarFichas();
            String contentSuc = Files.readString(Path.of("sucursales.json"));
            Gson data = new Gson();
            listaSucursales = data.fromJson(contentSuc, ListaSucursales.class);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    // Metodo que prepara los filtros iniciales de sucursal y estacion.
    private void inicializarFiltros(){
        // Cargar sucursales en el combobox
        cmbSucursal.getItems().add("Todas");
        if(listaSucursales != null && listaSucursales.ListaSucursales != null){
            for(Sucursal s : listaSucursales.ListaSucursales){
                cmbSucursal.getItems().add(s.getNombre());
            }
        }
        cmbSucursal.setValue("Todas");
        // Solo actualiza estaciones disponibles; no dispara filtrado automático.
        cmbSucursal.setOnAction(e -> actualizarEstaciones());
        actualizarEstaciones();
    }
    
    // Metodo que recarga las estaciones disponibles segun la sucursal elegida.
    private void actualizarEstaciones(){
        cmbEstacion.getItems().clear();
        cmbEstacion.getItems().add("Todas");
        
        String sucursalSeleccionada = cmbSucursal.getValue();
        
        if(sucursalSeleccionada != null && !sucursalSeleccionada.equals("Todas") && listaSucursales != null){
            for(Sucursal s : listaSucursales.ListaSucursales){
                if(s.getNombre().equals(sucursalSeleccionada)){
                    if(s.getEstaciones() != null){
                        for(int i = 0; i < s.getEstaciones().size(); i++){
                            String claveEstacion = formatearClaveEstacion(s.getEstaciones().get(i).getNombre(), s.getNombre());
                            cmbEstacion.getItems().add(claveEstacion);
                        }
                    }
                    break;
                }
            }
        } else if(listaSucursales != null && listaSucursales.ListaSucursales != null){
            for(Sucursal s : listaSucursales.ListaSucursales){
                if(s.getEstaciones() != null){
                    for(int i = 0; i < s.getEstaciones().size(); i++){
                        String claveEstacion = formatearClaveEstacion(s.getEstaciones().get(i).getNombre(), s.getNombre());
                        cmbEstacion.getItems().add(claveEstacion);
                    }
                }
            }
        }
        cmbEstacion.setValue("Todas");
    }

    @FXML
    // Metodo que aplica filtros y actualiza los graficos de indicadores.
    private void onActionBtnFiltrar(ActionEvent event) {
        String sucursal = cmbSucursal.getValue();
        String estacion = cmbEstacion.getValue();
        LocalDate fechaInicio = dpFechaInicio.getValue();
        LocalDate fechaFin = dpFechaFin.getValue();

        if (fechaInicio != null && fechaFin != null && fechaInicio.isAfter(fechaFin)) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Rango de fecha inválido");
            alert.setHeaderText(null);
            alert.setContentText("La fecha de inicio no puede ser mayor que la fecha final.");
            alert.show();
            return;
        }

        cargarGraficos(
            (sucursal == null || "Todas".equals(sucursal)) ? null : sucursal,
            (estacion == null || "Todas".equals(estacion)) ? null : estacion,
            fechaInicio,
            fechaFin
        );
    }
    
    // Metodo que carga todos los graficos con la lista filtrada.
    private void cargarGraficos(String sucursal, String estacion, LocalDate fechaInicio, LocalDate fechaFin){
        List<Ficha> fichasFiltradas = filtrarFichas(sucursal, estacion, fechaInicio, fechaFin);
        
        cargarGraficoClientes(fichasFiltradas);
        cargarGraficoTramites(fichasFiltradas);
        cargarGraficoEstaciones(fichasFiltradas, sucursal, estacion);
    }
    
    // Metodo que filtra las fichas por estado, ubicacion y rango de fechas.
    private List<Ficha> filtrarFichas(String sucursal, String estacion, LocalDate fechaInicio, LocalDate fechaFin){
        if(listaFichas == null || listaFichas.ListaFichas == null){
            return new ArrayList<>();
        }
        
        return listaFichas.ListaFichas.stream()
            .filter(f -> "COMPLETADA".equals(f.getEstado()))
            .filter(f -> sucursal == null || verificarSucursal(f, sucursal))
            .filter(f -> estacion == null || verificarEstacion(f, sucursal, estacion))
            .filter(f -> fechaInicio == null || (f.getHoraDeAtencion() != null && !f.getHoraDeAtencion().isBefore(fechaInicio)))
            .filter(f -> fechaFin == null || (f.getHoraDeAtencion() != null && !f.getHoraDeAtencion().isAfter(fechaFin)))
            .collect(Collectors.toList());
    }
    
    // Metodo que valida si una ficha pertenece a la sucursal filtrada.
    private boolean verificarSucursal(Ficha ficha, String nombreSucursal){
        // Si no hay filtro de sucursal, incluir todas las fichas
        if(nombreSucursal == null){
            return true;
        }
        
        // Si la ficha tiene contexto explícito, verificar que coincida
        if(ficha.getSucursalAtencion() != null && !ficha.getSucursalAtencion().isBlank()){
            return ficha.getSucursalAtencion().equals(nombreSucursal);
        }
        
        // Para fichas viejas, intentar inferir por trámite
        // Verificar si el trámite de la ficha existe en alguna estación de la sucursal solicitada
        if(listaSucursales != null && ficha.getTramite() != null && ficha.getTramite().getNombre() != null){
            for(Sucursal s : listaSucursales.ListaSucursales){
                if(!s.getNombre().equals(nombreSucursal)){
                    continue; // Solo revisar la sucursal solicitada
                }
                if(s.getEstaciones() == null){
                    continue;
                }
                for(int i = 0; i < s.getEstaciones().size(); i++){
                    if(s.getEstaciones().get(i).getTramites() == null){
                        continue;
                    }
                    for(int j = 0; j < s.getEstaciones().get(i).getTramites().size(); j++){
                        if(ficha.getTramite().getNombre().equals(s.getEstaciones().get(i).getTramites().get(j).getNombre())){
                            return true; // El trámite existe en esta sucursal
                        }
                    }
                }
            }
        }
        
        return false; // El trámite NO existe en la sucursal solicitada
    }
    
    // Metodo que valida si una ficha corresponde a la estacion seleccionada.
    private boolean verificarEstacion(Ficha ficha, String nombreSucursal, String claveEstacion){
        // Para fichas viejas sin estacionAtencion, permitirlas siempre si no hay filtro específico
        if(claveEstacion == null){
            return true; // Si no hay filtro de estación, incluir todas las fichas
        }
        
        // Si la ficha tiene contexto explícito, verificar que coincida
        if(ficha.getEstacionAtencion() != null && !ficha.getEstacionAtencion().isBlank()){
            if(ficha.getSucursalAtencion() != null && !ficha.getSucursalAtencion().isBlank()){
                if(nombreSucursal != null && !nombreSucursal.equals(ficha.getSucursalAtencion())){
                    return false;
                }
                String claveGuardada = formatearClaveEstacion(ficha.getEstacionAtencion(), ficha.getSucursalAtencion());
                return claveGuardada.equals(claveEstacion);
            }

            String[] partesEstacionFiltro = parsearClaveEstacion(claveEstacion);
            String nombreEstacionFiltro = partesEstacionFiltro[0];
            return nombreEstacionFiltro != null && nombreEstacionFiltro.equals(ficha.getEstacionAtencion());
        }
        
        // Para fichas viejas, intentar inferir por trámite (pero requiere coincidencia única)
        return resolverClaveEstacionExacta(ficha, nombreSucursal, claveEstacion) != null;
    }

    // Metodo que busca la clave exacta de estacion para una ficha.
    private String resolverClaveEstacionExacta(Ficha ficha, String sucursalFiltrada, String claveEstacionFiltrada){
        if(ficha == null || ficha.getTramite() == null || ficha.getTramite().getNombre() == null){
            return null;
        }
        if(listaSucursales == null || listaSucursales.ListaSucursales == null){
            return null;
        }

        // Si tiene contexto explícito, usarlo
        if(ficha.getSucursalAtencion() != null && !ficha.getSucursalAtencion().isBlank()
            && ficha.getEstacionAtencion() != null && !ficha.getEstacionAtencion().isBlank()){
            String claveExacta = formatearClaveEstacion(ficha.getEstacionAtencion(), ficha.getSucursalAtencion());
            if(sucursalFiltrada != null && !sucursalFiltrada.equals(ficha.getSucursalAtencion())){
                return null;
            }
            if(claveEstacionFiltrada != null && !claveEstacionFiltrada.equals(claveExacta)){
                return null;
            }
            return claveExacta;
        }

        String[] partesEstacionFiltro = parsearClaveEstacion(claveEstacionFiltrada);
        String nombreEstacionFiltro = partesEstacionFiltro[0];
        String nombreSucursalDesdeEstacion = partesEstacionFiltro[1];
        List<String> candidatos = new ArrayList<>();

        for(Sucursal s : listaSucursales.ListaSucursales){
            if(sucursalFiltrada != null && !sucursalFiltrada.equals(s.getNombre())){
                continue;
            }
            if(nombreSucursalDesdeEstacion != null && !nombreSucursalDesdeEstacion.equals(s.getNombre())){
                continue;
            }
            if(s.getEstaciones() == null){
                continue;
            }

            for(int i = 0; i < s.getEstaciones().size(); i++){
                String nombreEstacion = s.getEstaciones().get(i).getNombre();
                if(nombreEstacionFiltro != null && !nombreEstacionFiltro.equals(nombreEstacion)){
                    continue;
                }
                if(s.getEstaciones().get(i).getTramites() == null){
                    continue;
                }
                for(int j = 0; j < s.getEstaciones().get(i).getTramites().size(); j++){
                    String nombreTramite = s.getEstaciones().get(i).getTramites().get(j).getNombre();
                    if(ficha.getTramite().getNombre().equals(nombreTramite)){
                        String clave = formatearClaveEstacion(nombreEstacion, s.getNombre());
                        candidatos.add(clave);
                        break;
                    }
                }
            }
        }
        
        // Si hay exactamente 1 candidato, retornarlo
        if(candidatos.size() == 1){
            return candidatos.get(0);
        }
        
        // Si hay múltiples candidatos y NO hay filtro específico de estación, 
        // distribuir consistentemente usando hash del número de ficha
        if(candidatos.size() > 1 && claveEstacionFiltrada == null){
            // Usar el número de ficha para distribuir las fichas de forma consistente
            int indice = Math.abs(ficha.getNumero() % candidatos.size());
            return candidatos.get(indice);
        }
        
        return null;
    }

    // Metodo que construye una clave de estacion con formato uniforme.
    private String formatearClaveEstacion(String nombreEstacion, String nombreSucursal){
        return nombreEstacion + " (" + nombreSucursal + ")";
    }

    // Metodo que obtiene la clave de estacion guardada en una ficha.
    private String obtenerClaveEstacionDeFicha(Ficha ficha){
        if(ficha == null || ficha.getEstacionAtencion() == null || ficha.getEstacionAtencion().isBlank()){
            return null;
        }
        if(ficha.getSucursalAtencion() != null && !ficha.getSucursalAtencion().isBlank()){
            return formatearClaveEstacion(ficha.getEstacionAtencion(), ficha.getSucursalAtencion());
        }
        return ficha.getEstacionAtencion();
    }

    // Metodo que separa nombre de estacion y sucursal desde una clave.
    private String[] parsearClaveEstacion(String claveEstacion){
        if(claveEstacion == null || "Todas".equals(claveEstacion)){
            return new String[]{null, null};
        }
        int indice = claveEstacion.lastIndexOf(" (");
        if(indice <= 0 || !claveEstacion.endsWith(")")){
            return new String[]{claveEstacion, null};
        }
        String nombreEstacion = claveEstacion.substring(0, indice);
        String nombreSucursal = claveEstacion.substring(indice + 2, claveEstacion.length() - 1);
        return new String[]{nombreEstacion, nombreSucursal};
    }
    
    // Metodo que carga el grafico de clientes mas atendidos.
    private void cargarGraficoClientes(List<Ficha> fichas){
        barChartClientes.getData().clear();

        CategoryAxis yAxis = (CategoryAxis) barChartClientes.getYAxis();
        NumberAxis xAxis = (NumberAxis) barChartClientes.getXAxis();
        yAxis.getCategories().clear();
        xAxis.setLabel("Cantidad");
        
        Map<String, Integer> conteoClientes = new HashMap<>();
        for(Ficha f : fichas){
            if(f.getCliente() != null && f.getCliente().getNombre() != null && !f.getCliente().getNombre().trim().isEmpty()){
                String nombreCliente = f.getCliente().getNombre();
                conteoClientes.put(nombreCliente, conteoClientes.getOrDefault(nombreCliente, 0) + 1);
            }
        }
        
        // Mostrar TOP 10 clientes ordenados por cantidad
        List<Map.Entry<String, Integer>> topClientes = conteoClientes.entrySet().stream()
            .sorted((a, b) -> b.getValue().compareTo(a.getValue()))
            .limit(10)
            .collect(Collectors.toList());

        XYChart.Series<Number, String> series = new XYChart.Series<>();
        series.setName("Cantidad de fichas");
        for(Map.Entry<String, Integer> entry : topClientes){
            yAxis.getCategories().add(entry.getKey());
            series.getData().add(new XYChart.Data<>(entry.getValue(), entry.getKey()));
        }

        barChartClientes.getData().add(series);

        if(topClientes.size() > 0){
            // Calcular altura de forma más compacta: 20px por cliente + 50px base
            double alturaCalculada = 50 + (topClientes.size() * 20);
            barChartClientes.setPrefHeight(alturaCalculada);
        }
    }
    
    
    
    // Metodo que carga el grafico de tramites mas solicitados.
    private void cargarGraficoTramites(List<Ficha> fichas){
        barChartTramites.getData().clear();
        
        Map<String, Integer> conteoTramites = new HashMap<>();
        for(Ficha f : fichas){
            if(f.getTramite() != null && f.getTramite().getNombre() != null){
                String nombreTramite = f.getTramite().getNombre();
                conteoTramites.put(nombreTramite, conteoTramites.getOrDefault(nombreTramite, 0) + 1);
            }
        }
        
        // Mostrar TOP 10 trámites ordenados por cantidad
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Cantidad de trámites");
        conteoTramites.entrySet().stream()
            .sorted((a, b) -> b.getValue().compareTo(a.getValue()))
            .limit(10)
            .forEach(entry -> {
                series.getData().add(new XYChart.Data<>(entry.getKey(), entry.getValue()));
            });
        
        barChartTramites.getData().add(series);
    }
    
    // Metodo que carga el grafico de atenciones por estacion.
    private void cargarGraficoEstaciones(List<Ficha> fichas, String sucursal, String claveEstacion){
        barChartEstaciones.getData().clear();
        
        // Obtener el eje Y antes de limpiar
        CategoryAxis yAxis = (CategoryAxis) barChartEstaciones.getYAxis();
        yAxis.getCategories().clear();
        
        Map<String, Integer> conteoEstaciones = new LinkedHashMap<>();
        
        // Inicializar estaciones según el filtro de sucursal y/o estación
        if(listaSucursales != null){
            for(Sucursal s : listaSucursales.ListaSucursales){
                if(sucursal != null && !s.getNombre().equals(sucursal)){
                    continue;
                }
                if(s.getEstaciones() != null){
                    for(int i = 0; i < s.getEstaciones().size(); i++){
                        String nombreEstacion = s.getEstaciones().get(i).getNombre()+" ("+s.getNombre()+")";    
                        conteoEstaciones.putIfAbsent(nombreEstacion, 0);
                    }
                }
            }
        }
        
        // Contar cada ficha una sola vez en su primera estación compatible según el filtro.
        for(Ficha f : fichas){
            String estacionAsignada = resolverClaveEstacionExacta(f, sucursal, claveEstacion);
            if(estacionAsignada != null && conteoEstaciones.containsKey(estacionAsignada)){
                conteoEstaciones.put(estacionAsignada, conteoEstaciones.get(estacionAsignada) + 1);
            }
        }
        
        // Crear series con TODAS las estaciones ordenadas por cantidad
        XYChart.Series<Number, String> series = new XYChart.Series<>();
        series.setName("Cantidad de trámites");
        
        // Agregar TODAS las categorías ordenadas por cantidad de mayor a menor
        List<Map.Entry<String, Integer>> listaOrdenada = conteoEstaciones.entrySet().stream()
            .sorted((a, b) -> b.getValue().compareTo(a.getValue()))
            .limit(10)
            .collect(Collectors.toList());
        
        for(Map.Entry<String, Integer> entry : listaOrdenada){
            yAxis.getCategories().add(entry.getKey());
            series.getData().add(new XYChart.Data<>(entry.getValue(), entry.getKey()));
        }
        
        barChartEstaciones.getData().add(series);
        
        // Ajustar tamaño del gráfico dinámicamente según número de estaciones
        if(listaOrdenada.size() > 0){
            double alturaCalculada = 100 + (listaOrdenada.size() * 40);
            barChartEstaciones.setPrefHeight(alturaCalculada);
        }
    }
}
