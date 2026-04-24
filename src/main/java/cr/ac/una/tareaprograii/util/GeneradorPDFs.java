/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cr.ac.una.tareaprograii.util;

import com.itextpdf.io.image.ImageData;
import com.itextpdf.io.image.ImageDataFactory;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Image;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import cr.ac.una.tareaprograii.model.Cliente;
import cr.ac.una.tareaprograii.model.Ficha;
import cr.ac.una.tareaprograii.model.ListaTramites;
import cr.ac.una.tareaprograii.model.ParametrosEmpresa;
import cr.ac.una.tareaprograii.model.Tramite;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
/**
 *
 * @author vicda
 */
public class GeneradorPDFs {
    private static final String CONTADOR_FILE = "fichas_contador.json";

    // Metodo que obtiene el codigo mostrado de una ficha.
    public static String obtenerCodigoFicha(Ficha ficha){
        if(ficha == null){
            return "--";
        }
        String nombreTramite = ficha.getTramite() != null ? ficha.getTramite().getNombre() : null;
        return formatearCodigoFicha(nombreTramite, ficha.getNumero());
    }

    // Metodo que arma el codigo de ficha con prefijo y numero de dos digitos.
    public static String formatearCodigoFicha(String nombreTramite, int numero){
        String prefijo = "F";
        String nombreNormalizado = nombreTramite != null ? nombreTramite.trim() : null;
        if(nombreNormalizado != null && !nombreNormalizado.isEmpty()){
            try {
                prefijo = obtenerPrefijo(nombreNormalizado);
            } catch (Exception e) {
                prefijo = nombreNormalizado.substring(0, 1).toUpperCase();
            }
        }
        int numeroNormalizado = Math.floorMod(numero, 100);
        return String.format("%s%02d", prefijo, numeroNormalizado);
    }

    // Metodo que genera el PDF de ficha y devuelve la ficha creada.
    public static Ficha generarFichaPreferencial(String cedula, String nombreCliente, String nombreTramite, boolean preferencial) throws IOException{
        ParametrosEmpresa parametros = cargarParametros();
        if(parametros == null){
            throw new IOException("No se pudieron cargar los parametros de la empresa");
        }
        File dirPdfs = new File("fichas");
        if(!dirPdfs.exists()){
            dirPdfs.mkdir();
    }
        String codigoFicha = generarCodigoFicha(nombreTramite);
        String nombreArchivo = "fichas/Ficha_"+ codigoFicha + "_" + cedula+"_"+System.currentTimeMillis()+".pdf";
        PdfWriter writer = new PdfWriter(nombreArchivo);
        PdfDocument pdfDoc = new PdfDocument(writer);
        Document doc = new Document(pdfDoc);
        try{
            if(parametros.getRutaLogo() != null && !parametros.getRutaLogo().isEmpty()){
                try {
                    ImageData imageData = ImageDataFactory.create(parametros.getRutaLogo());
                    Image logo = new Image(imageData).scaleToFit(100, 100);
                    doc.add(logo);
                } catch (Exception e) {
                    System.out.println("Error al cargar el logo: " + e.getMessage());
                }
            }
            Paragraph titulo = new Paragraph(parametros.getNombre()).setFontSize(18).setTextAlignment(TextAlignment.CENTER);
            doc.add(titulo);
            Paragraph subtitulo = new Paragraph("FICHA DE ATENCION").setFontSize(14).setTextAlignment(TextAlignment.CENTER);
            doc.add(subtitulo);
            Paragraph numeroFicha = new Paragraph("Numero de ficha: " + codigoFicha).setFontSize(16).setTextAlignment(TextAlignment.CENTER);
            doc.add(numeroFicha);
            doc.add(new Paragraph("\n"));
            Table tabla = new Table(2);
            tabla.setWidth(UnitValue.createPercentValue(100));
            tabla.addCell("Cedula del cliente:");
            tabla.addCell(cedula != null ? cedula : "N/A");
            tabla.addCell("Nombre del cliente:");
            tabla.addCell(nombreCliente != null ? nombreCliente : "Sin nombre");
            tabla.addCell("Tramite");
            tabla.addCell(nombreTramite != null ? nombreTramite : "Sin tramite seleccionado");
            tabla.addCell("Tipo de ficha:");
            tabla.addCell(preferencial ? "PREFERENCIAL" : "NORMAL");
            tabla.addCell("Fecha y hora:");
            String fechaHora = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yy HH:mm:ss"));
            tabla.addCell(fechaHora);
            doc.add(tabla);
            doc.add(new Paragraph("\n"));
            String mensaje = preferencial ? "Esta es una FICHA PREFERENCIAL" : "Esta es una FICHA NORMAL";
            Paragraph tipoFicha = new Paragraph(mensaje).setFontSize(12).setTextAlignment(TextAlignment.CENTER);
            doc.add(tipoFicha);
        }finally{
            doc.close();
        }
        int numeroFicha = Integer.parseInt(codigoFicha.replaceAll("[^0-9]", ""));
        Tramite tramite = new Tramite(nombreTramite, true);
        Cliente cliente = new Cliente(cedula,nombreCliente, "", "");
        Ficha ficha = new Ficha(numeroFicha, tramite, cliente, preferencial, "ESPERA");
        abrirPdf(nombreArchivo);
        return ficha;
    }
    
    // Metodo que crea el codigo final de ficha para un tramite.
    private static String generarCodigoFicha(String nombreTramite) throws IOException{
        String prefijo = obtenerPrefijo(nombreTramite);
        int numero = obtenerYActualizarContador(prefijo);
        return String.format("%s%02d", prefijo, numero);
    }
    
    // Metodo que define el prefijo del codigo segun el nombre del tramite.
    private static String obtenerPrefijo(String nombreTramite) throws IOException{
        if(nombreTramite == null || nombreTramite.isBlank()){
            return "F";
        }
        try {
            String content = Files.readString(Path.of("tramites.json"));
            Gson gson = new Gson();
            ListaTramites listaTramites = gson.fromJson(content, ListaTramites.class);
            if(listaTramites == null || listaTramites.ListaTramites == null || listaTramites.ListaTramites.isEmpty()){
                return nombreTramite.substring(0,1).toUpperCase();
            }
            List<Tramite> tramites = listaTramites.ListaTramites;
            Map<Character, List<String>> tramitesPorLetra = new TreeMap<>();
            for(Tramite t : tramites){
                char inicial = Character.toUpperCase(t.getNombre().charAt(0));
                tramitesPorLetra.computeIfAbsent(inicial, k->new java.util.ArrayList<>()).add(t.getNombre().toLowerCase());
            }
            char inicialActual = Character.toUpperCase(nombreTramite.charAt(0));
            List<String> tramitesConMismaInicial = tramitesPorLetra.get(inicialActual);
            if(tramitesConMismaInicial == null || tramitesConMismaInicial.size() == 1){
            return String.valueOf(inicialActual);
            }
            java.util.Collections.sort(tramitesConMismaInicial);
            String nombreTramiteNormalizado = nombreTramite.toLowerCase();
            if(nombreTramiteNormalizado.equals(tramitesConMismaInicial.get(0))){
                return String.valueOf(inicialActual);
            }
            char segundaLetra = Character.toUpperCase(nombreTramiteNormalizado.charAt(1));
            return String.valueOf(inicialActual) + segundaLetra;
        } catch (Exception e) {
            System.out.println("Error al obtener prefijo: " + e.getMessage());
            return nombreTramite.substring(0,1).toUpperCase();
        }
    }
    
    // Metodo que incrementa y guarda el contador por prefijo.
    private static int obtenerYActualizarContador(String prefijo) throws IOException{
        try {
            Map<String, Integer> contadores = new java.util.HashMap<>();
            if(Files.exists(Path.of(CONTADOR_FILE))){
                String content = Files.readString(Path.of(CONTADOR_FILE));
                Gson gson = new Gson();
                JsonObject obj = gson.fromJson(content, JsonObject.class);
                for(String key : obj.keySet()){
                    contadores.put(key, obj.get(key).getAsInt());
                }
            }
            int numeroActual = contadores.getOrDefault(prefijo, -1)+1;
            if(numeroActual >= 100){
                numeroActual = 0;
            }
            contadores.put(prefijo, numeroActual);
            Gson gson = new Gson();
            String json = gson.toJson(contadores);
            Files.writeString(Path.of(CONTADOR_FILE), json);
            return numeroActual;
        } catch (Exception e) {
            System.out.println("Error al obtener/actualizar contador: " + e.getMessage());
            return 1;
        }
    }
    
    // Metodo que carga los parametros generales de la empresa.
    private static ParametrosEmpresa cargarParametros(){
        try {
            String content = Files.readString(Path.of("parametros.json"));
            Gson gson = new Gson();
            return gson.fromJson(content, ParametrosEmpresa.class);
        } catch (Exception e) {
            System.out.println("Error al cargar parametros: " + e.getMessage());
            return null;
        }
    }
    
    // Metodo que abre el PDF generado con el visor del sistema operativo.
    private static void abrirPdf(String rutaPdf){
        try {
            File file = new File(rutaPdf);
            if(file.exists()){
                if(System.getProperty("os.name").contains("Windows")){
                    Runtime.getRuntime().exec(new String[]{"cmd", "/c", "start", rutaPdf});
                }
                else if(System.getProperty("os.name").contains("Mac")){
                    Runtime.getRuntime().exec(new String []{"open", rutaPdf});
                }
                else{
                    Runtime.getRuntime().exec(new String []{"xdg-open", rutaPdf});
                }
            }
        } catch (Exception e) {
            System.out.println("Error al abrir el PDF: " + e.getMessage());
        }
    }
}
