package cr.ac.una.tareaprograii.util;

import cr.ac.una.tareaprograii.App;
import java.net.URL;
import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Deque;
import java.util.List;
import java.util.Objects;
import javafx.application.Platform;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;

public final class AudioSequencePlayer {

    private static final String AUDIO_BASE = "/cr/ac/una/tareaprograii/resource/Audios/";
    private static final String NUMEROS = AUDIO_BASE + "Numeros/";
    private static final String LETRAS = AUDIO_BASE + "Letras/";

    private final Deque<String> colasAudios = new ArrayDeque<>();
    private MediaPlayer reproductorActual;

    public void reproducirCodigoFicha(String codigoFicha) {
        if (codigoFicha == null || codigoFicha.isBlank()) {
            return;
        }
        reproducirSecuencia(construirSecuenciaDesdeCodigo(codigoFicha));
    }

    public void reproducirSecuencia(List<String> rutasAudio) {
        if (rutasAudio == null || rutasAudio.isEmpty()) {
            return;
        }
        Platform.runLater(() -> {
            detener();
            colasAudios.clear();
            colasAudios.addAll(rutasAudio);
            reproducirSiguiente();
        });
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
}