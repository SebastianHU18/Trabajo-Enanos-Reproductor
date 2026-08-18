package controlador;

import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.util.Duration;

import java.io.File;

public class ReproductorAudio {

    private MediaPlayer reproductor;
    private String rutaCargada;

    private Runnable alListo;
    private Runnable alFallar;
    private Runnable alTerminar;

    public void cargar(String rutaArchivo) {
        liberar();

        File archivo = new File(rutaArchivo);
        Media media = new Media(archivo.toURI().toString());
        MediaPlayer nuevo = new MediaPlayer(media);

        nuevo.setOnReady(() -> {
            if (alListo != null) {
                alListo.run();
            }
        });
        nuevo.setOnError(() -> {
            liberar();
            if (alFallar != null) {
                alFallar.run();
            }
        });
        nuevo.setOnEndOfMedia(() -> {
            if (alTerminar != null) {
                alTerminar.run();
            }
        });

        this.reproductor = nuevo;
        this.rutaCargada = rutaArchivo;
    }

    public void reproducir() {
        if (reproductor != null) {
            reproductor.play();
        }
    }

    public void pausar() {
        if (reproductor != null) {
            reproductor.pause();
        }
    }

    public boolean estaReproduciendo() {
        return reproductor != null && reproductor.getStatus() == MediaPlayer.Status.PLAYING;
    }

    public boolean hayAudioCargado() {
        return reproductor != null;
    }

    public String obtenerRutaCargada() {
        return rutaCargada;
    }

    public double obtenerPosicionSegundos() {
        if (reproductor == null) {
            return 0;
        }
        Duration posicion = reproductor.getCurrentTime();
        return posicion == null ? 0 : posicion.toSeconds();
    }

    public double obtenerDuracionSegundos() {
        if (reproductor == null) {
            return 0;
        }
        Duration duracion = reproductor.getTotalDuration();
        return (duracion == null || duracion.isUnknown()) ? 0 : duracion.toSeconds();
    }

    public void buscarPosicion(double segundos) {
        if (reproductor != null) {
            reproductor.seek(Duration.seconds(segundos));
        }
    }

    public void establecerVolumen(double volumen) {
        if (reproductor != null) {
            reproductor.setVolume(Math.max(0, Math.min(1, volumen)));
        }
    }

    public javafx.beans.property.ReadOnlyObjectProperty<Duration> posicionActualProperty() {
        return reproductor == null ? null : reproductor.currentTimeProperty();
    }

    public void alListo(Runnable accion) {
        this.alListo = accion;
    }

    public void alFallar(Runnable accion) {
        this.alFallar = accion;
    }

    public void alTerminar(Runnable accion) {
        this.alTerminar = accion;
    }

    public void liberar() {
        if (reproductor != null) {
            reproductor.stop();
            reproductor.dispose();
            reproductor = null;
        }
        rutaCargada = null;
    }
}
