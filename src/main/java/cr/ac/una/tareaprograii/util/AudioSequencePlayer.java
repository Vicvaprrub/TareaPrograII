package cr.ac.una.tareaprograii.util;

import cr.ac.una.tareaprograii.App;
import cr.ac.una.tareaprograii.model.Ficha;
import cr.ac.una.tareaprograii.util.GeneradorPDFs;
import java.net.URL;
import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Deque;
import java.util.List;
import javafx.application.Platform;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;

public final class AudioSequencePlayer {

    private static final String AUDIO_BASE = "/cr/ac/una/tareaprograii/resource/Audios/";
    private static final String NUMEROS = AUDIO_BASE + "Numeros/";
    private static final String LETRAS = AUDIO_BASE + "Letras/";
    private static final String AUDIO_FICHA = LETRAS + "Pasar_a_la_estacion.wav";
    private static final String AUDIO_PASAR_A_LA_ESTACION = LETRAS + "Ficha.wav";

    private final Deque<String> colasAudios = new ArrayDeque<>();
    private MediaPlayer reproductorActual;

    public void reproducirCodigoFicha(String codigoFicha) {
        if (codigoFicha == null || codigoFicha.isBlank()) {
            return;
        }
        reproducirSecuencia(construirSecuenciaDesdeCodigo(codigoFicha));
    }

    // Metodo que reproduce el anuncio completo al llamar una ficha.
    public void reproducirAnuncioLlamada(Ficha ficha) {
        if (ficha == null) {
            return;
        }
        List<String> secuencia = new java.util.ArrayList<>();
        secuencia.add(AUDIO_FICHA);
        secuencia.addAll(construirSecuenciaDesdeCodigo(GeneradorPDFs.obtenerCodigoFicha(ficha)));
        secuencia.add(AUDIO_PASAR_A_LA_ESTACION);

        String estacionAtencion = ficha.getEstacionAtencion();
        String numeroEstacion = extraerNumeroDesdeTexto(estacionAtencion);
        if (numeroEstacion != null) {
            secuencia.addAll(construirSecuenciaNumeros(numeroEstacion));
        }

        reproducirSecuencia(secuencia);
    }

    public void reproducirSecuencia(List<String> rutasAudio) {
        if (rutasAudio == null || rutasAudio.isEmpty()) {
            return;
        }
        Runnable iniciarReproduccion = () -> {
            detener();
            colasAudios.clear();
            colasAudios.addAll(rutasAudio);
            reproducirSiguiente();
        };

        if (Platform.isFxApplicationThread()) {
            iniciarReproduccion.run();
        } else {
            Platform.runLater(iniciarReproduccion);
        }
    }

    public void detener() {
        if (reproductorActual != null) {
            reproductorActual.stop();
            reproductorActual.dispose();
            reproductorActual = null;
        }
        colasAudios.clear();
    }

    private void reproducirSiguiente() {
        String ruta = colasAudios.pollFirst();
        if (ruta == null) {
            return;
        }

        URL recurso = App.class.getResource(ruta);
        if (recurso == null) {
            reproducirSiguiente();
            return;
        }

        Media media = new Media(recurso.toExternalForm());
        reproductorActual = new MediaPlayer(media);
        reproductorActual.setOnEndOfMedia(() -> {
            reproductorActual.dispose();
            reproductorActual = null;
            reproducirSiguiente();
        });
        reproductorActual.setOnError(() -> {
            if (reproductorActual != null) {
                reproductorActual.dispose();
                reproductorActual = null;
            }
            reproducirSiguiente();
        });
        reproductorActual.play();
    }

    private List<String> construirSecuenciaDesdeCodigo(String codigoFicha) {
        String limpio = codigoFicha.trim();
        Deque<String> secuencia = new ArrayDeque<>();

        int indice = 0;
        while (indice < limpio.length()) {
            char actual = limpio.charAt(indice);
            if (Character.isLetter(actual)) {
                secuencia.add(rutaLetra(actual));
                indice++;
                continue;
            }

            if (Character.isDigit(actual)) {
                int inicio = indice;
                while (indice < limpio.length() && Character.isDigit(limpio.charAt(indice))) {
                    indice++;
                }
                String bloqueNumerico = limpio.substring(inicio, indice);
                secuencia.addAll(construirSecuenciaNumeros(bloqueNumerico));
                continue;
            }

            indice++;
        }

        return List.copyOf(secuencia);
    }

    private List<String> construirSecuenciaNumeros(String bloqueNumerico) {
        int valor;
        try {
            valor = Integer.parseInt(bloqueNumerico);
        } catch (NumberFormatException e) {
            return List.of();
        }

        if (bloqueNumerico.startsWith("0") && bloqueNumerico.length() > 1) {
            return bloqueNumerico.chars()
                    .mapToObj(digito -> rutaNumero(Character.getNumericValue(digito)))
                    .toList();
        }

        if (bloqueNumerico.length() == 1) {
            return List.of(rutaNumero(valor));
        }

        if (valor < 10) {
            return List.of(rutaNumero(valor));
        }

        if (valor < 20 || valor % 10 == 0) {
            return List.of(rutaNumero(valor));
        }

        int decenas = (valor / 10) * 10;
        int unidades = valor % 10;
        return Arrays.asList(rutaNumero(decenas), rutaY(), rutaNumero(unidades));
    }

    private String rutaLetra(char letra) {
        char normalizada = Character.toLowerCase(letra);
        if (normalizada == 'y') {
            return LETRAS + "ye.wav";
        }
        return LETRAS + normalizada + ".wav";
    }

    private String rutaNumero(int numero) {
        return NUMEROS + numero + ".wav";
    }

    private String rutaY() {
        return NUMEROS + "Y.wav";
    }

    // Metodo que extrae el numero final de un texto como "Estacion 2".
    private String extraerNumeroDesdeTexto(String texto) {
        if (texto == null || texto.isBlank()) {
            return null;
        }

        StringBuilder ultimoBloqueNumerico = new StringBuilder();
        StringBuilder bloqueActual = new StringBuilder();
        for (int i = 0; i < texto.length(); i++) {
            char caracter = texto.charAt(i);
            if (Character.isDigit(caracter)) {
                bloqueActual.append(caracter);
            } else if (bloqueActual.length() > 0) {
                ultimoBloqueNumerico.setLength(0);
                ultimoBloqueNumerico.append(bloqueActual);
                bloqueActual.setLength(0);
            }
        }

        if (bloqueActual.length() > 0) {
            ultimoBloqueNumerico.setLength(0);
            ultimoBloqueNumerico.append(bloqueActual);
        }

        return ultimoBloqueNumerico.length() > 0 ? ultimoBloqueNumerico.toString() : null;
    }
}