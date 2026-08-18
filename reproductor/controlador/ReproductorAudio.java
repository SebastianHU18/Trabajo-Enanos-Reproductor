package controlador;

import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.util.Duration;

import java.io.File;

/**
 * Reproductor de audio REAL (bonificación: reproducción real de archivos
 * MP3 o WAV), construido sobre javafx.scene.media.MediaPlayer.
 *
 * A diferencia de la versión anterior (basada en javax.sound.sampled.Clip),
 * JavaFX trae soporte NATIVO de MP3 en su motor de medios — no hace falta
 * ninguna librería de terceros para decodificarlo. Por eso esta clase es
 * más simple que su antecesora Swing y ya no depende de mp3spi/jlayer/
 * tritonus-share.
 *
 * Detalle importante de diseño: la carga de metadata de un Media (por
 * ejemplo, la duración real del archivo) es ASÍNCRONA en JavaFX, y sus
 * callbacks (onReady, onEndOfMedia, onError) siempre llegan en el hilo de
 * aplicación de JavaFX (el mismo hilo desde el que normalmente se llama a
 * cargar()). Por eso esta clase NUNCA bloquea esperando esos eventos —
 * bloquear ahí produciría un interbloqueo, porque el evento que se está
 * esperando solo puede llegar en ese mismo hilo. En su lugar, se exponen
 * callbacks (alListo, alFallar, alTerminar) para que quien la use
 * reaccione cuando corresponda, sin necesidad de SwingUtilities.invokeLater
 * ni nada equivalente: ya se está en el hilo correcto por diseño.
 */
public class ReproductorAudio {

    private MediaPlayer reproductor;
    private String rutaCargada;

    private Runnable alListo;
    private Runnable alFallar;
    private Runnable alTerminar;

    /**
     * Comienza a cargar un archivo de audio (MP3 o WAV). No bloquea: la
     * carga real ocurre en segundo plano y avisa por los callbacks
     * registrados con alListo()/alFallar().
     *
     * Complejidad: la construcción en sí es O(1); la decodificación real
     * ocurre de forma progresiva mientras suena (a diferencia del Clip de
     * Swing, MediaPlayer no necesita tener todo el archivo decodificado
     * en memoria de entrada).
     */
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
            // Archivo corrupto, formato no soportado, etc.: se libera y
            // se avisa mediante el callback, sin lanzar ninguna excepción
            // (el error llega de forma asíncrona, no hay a quién
            // devolvérsela con un throw en este punto).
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

    /** Posición actual de reproducción, en segundos (con decimales). 0 si aún no hay audio listo. */
    public double obtenerPosicionSegundos() {
        if (reproductor == null) {
            return 0;
        }
        Duration posicion = reproductor.getCurrentTime();
        return posicion == null ? 0 : posicion.toSeconds();
    }

    /** Duración total del audio cargado, en segundos. 0 si la metadata todavía no está lista. */
    public double obtenerDuracionSegundos() {
        if (reproductor == null) {
            return 0;
        }
        Duration duracion = reproductor.getTotalDuration();
        return (duracion == null || duracion.isUnknown()) ? 0 : duracion.toSeconds();
    }

    /**
     * Salta a una posición específica de la canción (bonificación extra:
     * barra de progreso ARRASTRABLE, no solo de lectura). Se usa cuando el
     * usuario suelta el slider de progreso tras arrastrarlo.
     */
    public void buscarPosicion(double segundos) {
        if (reproductor != null) {
            reproductor.seek(Duration.seconds(segundos));
        }
    }

    /** Volumen de 0.0 (silencio) a 1.0 (máximo). */
    public void establecerVolumen(double volumen) {
        if (reproductor != null) {
            reproductor.setVolume(Math.max(0, Math.min(1, volumen)));
        }
    }

    /**
     * Expone la propiedad observable de posición actual del MediaPlayer
     * subyacente, para que la interfaz pueda enlazar (bind) un Slider
     * directamente a ella en vez de sondear con un Timer — más idiomático
     * en JavaFX. Devuelve null si todavía no hay audio cargado.
     */
    public javafx.beans.property.ReadOnlyObjectProperty<Duration> posicionActualProperty() {
        return reproductor == null ? null : reproductor.currentTimeProperty();
    }

    /** Se ejecuta cuando la metadata (incluida la duración real) del audio cargado queda lista. */
    public void alListo(Runnable accion) {
        this.alListo = accion;
    }

    /** Se ejecuta si el archivo no se pudo cargar/decodificar (formato no soportado, archivo dañado, etc.). */
    public void alFallar(Runnable accion) {
        this.alFallar = accion;
    }

    /** Se ejecuta cuando el audio cargado termina de sonar por sí solo (llegó al final, no fue una pausa). */
    public void alTerminar(Runnable accion) {
        this.alTerminar = accion;
    }

    /** Libera los recursos del audio actual. Se llama antes de cargar uno nuevo, y al cerrar la aplicación. */
    public void liberar() {
        if (reproductor != null) {
            reproductor.stop();
            reproductor.dispose();
            reproductor = null;
        }
        rutaCargada = null;
    }
}
