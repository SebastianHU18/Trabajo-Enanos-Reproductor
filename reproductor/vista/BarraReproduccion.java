package vista;

import controlador.Biblioteca;
import controlador.ReproductorAudio;
import controlador.ReproductorMusical;
import controlador.TipoModo;
import modelo.Cancion;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;

import java.io.File;

/**
 * Barra de reproducción inferior, estilo Spotify: portada + info de la
 * canción actual a la izquierda, controles de reproducción y barra de
 * progreso al centro, volumen a la derecha.
 *
 * Combina DOS bonificaciones en una sola barra de progreso: si la canción
 * actual tiene un archivo de audio real (MP3/WAV) válido, la posición sale
 * de ReproductorAudio (audio real de verdad, con Reproducir/Pausar
 * controlando sonido); si no, se simula con un contador de segundos a
 * ritmo real, exactamente como en la primera versión — nunca se rompe
 * nada por no tener un archivo de audio asociado.
 *
 * El slider de progreso es ARRASTRABLE (elemento interactivo extra): al
 * soltar el clic en cualquier punto, salta ahí mismo en la canción.
 *
 * También soporta REPRODUCCIÓN DIRECTA (doble clic en una fila de la
 * biblioteca): reproduce esa canción puntual sin pasar por
 * reproductor.siguiente()/anterior(), es decir, sin tocar el estado real
 * de la cola/lista circular/árbol del modo activo. Es una vista previa
 * que convive con la navegación real: en cuanto se presiona Siguiente o
 * Anterior, se abandona la reproducción directa y se vuelve a mostrar la
 * navegación genuina del modo, exactamente donde se había quedado.
 */
public class BarraReproduccion extends HBox {

    private final Biblioteca biblioteca;
    private final ReproductorMusical reproductor;
    private final Runnable alCambiarEstado;
    private final ReproductorAudio audio = new ReproductorAudio();

    private final StackPane contenedorPortada = new StackPane();
    private final ImageView portada = new ImageView();
    private final Label etiquetaNombre = new Label();
    private final Label etiquetaArtista = new Label();
    private final Label corazon = new Label("♥");
    private final Button botonAnterior = new Button("⏮");
    private final Button botonReproducirPausar = new Button("▶");
    private final Button botonSiguiente = new Button("⏭");
    private final Slider sliderProgreso = new Slider(0, 100, 0);
    private final Label etiquetaTiempoActual = new Label("0:00");
    private final Label etiquetaTiempoTotal = new Label("0:00");
    private final Slider sliderVolumen = new Slider(0, 1, 0.7);
    private final Label etiquetaFuente = new Label();

    private final Timeline temporizador;
    private int segundosTranscurridos = 0;
    private boolean reproduciendo = false;
    private boolean usandoAudioReal = false;
    private boolean arrastrandoSlider = false;

    // Canción puesta a sonar por doble clic (reproducción directa), al
    // margen del modo activo. null cuando no hay ninguna reproducción
    // directa en curso y lo que se muestra es la navegación real del modo.
    private Cancion cancionDirecta;

    public BarraReproduccion(Biblioteca biblioteca, ReproductorMusical reproductor, Runnable alCambiarEstado) {
        this.biblioteca = biblioteca;
        this.reproductor = reproductor;
        this.alCambiarEstado = alCambiarEstado;
        this.temporizador = new Timeline(new KeyFrame(Duration.millis(500), e -> avanzarProgreso()));
        this.temporizador.setCycleCount(Timeline.INDEFINITE);

        construirInterfaz();
    }

    private void construirInterfaz() {
        getStyleClass().add("player-bar");
        setAlignment(Pos.CENTER);
        setSpacing(16);
        setPrefHeight(90);
        setMinHeight(90);

        // -------- izquierda: portada + info + favorita --------
        contenedorPortada.getStyleClass().add("player-cover");
        contenedorPortada.setPrefSize(56, 56);
        contenedorPortada.setMinSize(56, 56);
        portada.setFitWidth(56);
        portada.setFitHeight(56);
        Rectangle recorte = new Rectangle(56, 56);
        recorte.setArcWidth(6);
        recorte.setArcHeight(6);
        portada.setClip(recorte);
        contenedorPortada.getChildren().add(portada);

        etiquetaNombre.getStyleClass().add("player-song-title");
        etiquetaArtista.getStyleClass().add("player-song-artist");
        corazon.getStyleClass().add("favorite-icon");
        corazon.setOnMouseClicked(e -> alternarFavoritaActual());

        VBox infoCancion = new VBox(2, etiquetaNombre, etiquetaArtista);
        HBox seccionIzquierda = new HBox(10, contenedorPortada, infoCancion, corazon);
        seccionIzquierda.setAlignment(Pos.CENTER_LEFT);
        seccionIzquierda.setPrefWidth(280);
        seccionIzquierda.setMinWidth(220);

        // -------- centro: controles + progreso --------
        botonAnterior.getStyleClass().add("player-control-button");
        botonSiguiente.getStyleClass().add("player-control-button");
        botonReproducirPausar.getStyleClass().add("play-button");

        botonAnterior.setOnAction(e -> anterior());
        botonReproducirPausar.setOnAction(e -> alternarReproduccion());
        botonSiguiente.setOnAction(e -> siguiente());

        HBox filaBotones = new HBox(18, botonAnterior, botonReproducirPausar, botonSiguiente);
        filaBotones.setAlignment(Pos.CENTER);

        sliderProgreso.getStyleClass().add("progress-slider");
        etiquetaTiempoActual.getStyleClass().add("time-label");
        etiquetaTiempoTotal.getStyleClass().add("time-label");

        sliderProgreso.setOnMousePressed(e -> arrastrandoSlider = true);
        sliderProgreso.setOnMouseReleased(e -> {
            arrastrandoSlider = false;
            saltarAPosicion(sliderProgreso.getValue());
        });
        sliderProgreso.valueProperty().addListener((obs, viejo, nuevo) -> {
            if (arrastrandoSlider) {
                etiquetaTiempoActual.setText(formatoTiempo(nuevo.intValue()));
            }
        });

        HBox filaProgreso = new HBox(8, etiquetaTiempoActual, sliderProgreso, etiquetaTiempoTotal);
        filaProgreso.setAlignment(Pos.CENTER);
        HBox.setHgrow(sliderProgreso, Priority.ALWAYS);

        VBox centro = new VBox(6, filaBotones, filaProgreso);
        centro.setAlignment(Pos.CENTER);
        centro.setPrefWidth(480);
        HBox.setHgrow(centro, Priority.ALWAYS);

        // -------- derecha: fuente + volumen --------
        etiquetaFuente.getStyleClass().add("text-secondary");
        sliderVolumen.getStyleClass().add("volume-slider");
        sliderVolumen.setPrefWidth(90);
        sliderVolumen.valueProperty().addListener((obs, viejo, nuevo) -> audio.establecerVolumen(nuevo.doubleValue()));

        Label iconoVolumen = new Label("🔊");
        iconoVolumen.getStyleClass().add("text-secondary");

        HBox seccionDerecha = new HBox(8, etiquetaFuente, iconoVolumen, sliderVolumen);
        seccionDerecha.setAlignment(Pos.CENTER_RIGHT);
        seccionDerecha.setPrefWidth(260);
        seccionDerecha.setMinWidth(180);

        getChildren().addAll(seccionIzquierda, centro, seccionDerecha);
    }

    // ==================== selección de modo y navegación ====================

    public void seleccionarModoInicial(TipoModo tipo) {
        cambiarModo(tipo);
    }

    public void cambiarModo(TipoModo tipo) {
        cancionDirecta = null;
        detenerReproduccion();
        reproductor.cambiarModo(tipo);
        segundosTranscurridos = 0;
        actualizarVista();
    }

    // Sin "private": VentanaPrincipal las usa directamente para los atajos de teclado.
    void alternarReproduccion() {
        if (cancionMostrada() == null) {
            return;
        }
        if (reproduciendo) {
            detenerReproduccion();
        } else {
            iniciarReproduccion();
        }
    }

    void siguiente() {
        cancionDirecta = null; // Siguiente siempre retoma la navegación real del modo
        reproductor.siguiente();
        segundosTranscurridos = 0;
        actualizarVista();
        notificarCambio();
    }

    void anterior() {
        if (!reproductor.puedeRetroceder()) {
            return;
        }
        cancionDirecta = null; // Anterior siempre retoma la navegación real del modo
        reproductor.anterior();
        segundosTranscurridos = 0;
        actualizarVista();
        notificarCambio();
    }

    /**
     * Reproduce una canción directamente, sin pasar por el modo activo
     * (elemento interactivo: doble clic en cualquier fila de la
     * biblioteca la reproduce de inmediato, como una vista previa).
     *
     * A propósito NO llama a reproductor.siguiente()/anterior(): esos
     * métodos "avanzan" de verdad la cola FIFO, la lista circular o el
     * índice del árbol, y el objetivo aquí es justamente reproducir
     * CUALQUIER canción sin alterar la posición real de la estructura del
     * modo activo — así nunca se saca nada de la cola, ni se mueve el
     * cursor de la lista circular, ni el índice del árbol, solo por hacer
     * doble clic. Por eso tampoco se registra en el historial ni en las
     * estadísticas (esos solo se alimentan de siguiente()/anterior()
     * dentro de ReproductorMusical, que sí representan navegación real).
     */
    public void reproducirDirectamente(Cancion cancion) {
        if (cancion == null) {
            return;
        }
        cancionDirecta = cancion;
        segundosTranscurridos = 0;
        actualizarVista();
        if (!reproduciendo) {
            iniciarReproduccion(); // ya notifica el cambio por su cuenta
        } else {
            // Si ya se estaba reproduciendo otra canción, iniciarReproduccion()
            // no se llama (no hay que reiniciar el Timer, que ya está
            // corriendo) — pero igual hay que avisar que la canción "ahora
            // sonando" cambió, o la lista se queda mostrando el indicador
            // verde y el ecualizador sobre la canción vieja.
            notificarCambio();
        }
    }

    /** La canción que se debe mostrar/reproducir ahora mismo: la de reproducción directa si hay una, si no, la del modo activo. */
    private Cancion cancionMostrada() {
        return cancionDirecta != null ? cancionDirecta : reproductor.obtenerCancionActual();
    }

    /**
     * Versión pública de cancionMostrada(), para que otras partes de la
     * interfaz (la lista de canciones, para saber cuál fila resaltar como
     * "sonando") sepan cuál es la canción REALMENTE mostrada — incluyendo
     * una reproducción directa en curso, que reproductor.obtenerCancionActual()
     * por sí solo no reflejaría (a propósito: la reproducción directa no
     * toca el estado interno del modo activo, ver reproducirDirectamente()).
     * Sin este método, la fila resaltada como "sonando" en la lista se
     * quedaba mostrando la canción del modo activo en vez de la que
     * realmente se acaba de reproducir con doble clic.
     */
    public Cancion obtenerCancionMostrada() {
        return cancionMostrada();
    }

    // ==================== reproducción ====================

    private void iniciarReproduccion() {
        reproduciendo = true;
        botonReproducirPausar.setText("⏸");
        if (usandoAudioReal) {
            audio.reproducir();
        }
        temporizador.play();
        notificarCambio();
    }

    private void detenerReproduccion() {
        reproduciendo = false;
        botonReproducirPausar.setText("▶");
        if (usandoAudioReal) {
            audio.pausar();
        }
        temporizador.stop();
        notificarCambio();
    }

    private void avanzarProgreso() {
        Cancion actual = cancionMostrada();
        if (actual == null) {
            detenerReproduccion();
            return;
        }

        if (usandoAudioReal) {
            segundosTranscurridos = (int) Math.round(audio.obtenerPosicionSegundos());
        } else {
            segundosTranscurridos++;
            if (segundosTranscurridos >= actual.getDuracionSegundos()) {
                segundosTranscurridos = actual.getDuracionSegundos();
                detenerReproduccion();
            }
        }
        if (!arrastrandoSlider) {
            actualizarBarraProgreso();
        }
    }

    /** Se dispara (en el hilo de JavaFX, sin necesitar Platform.runLater) cuando el audio real termina solo. */
    private void manejarFinDeAudioReal() {
        Cancion actual = cancionMostrada();
        if (actual != null) {
            segundosTranscurridos = actual.getDuracionSegundos();
        }
        detenerReproduccion();
        actualizarBarraProgreso();
    }

    /** Salta a una posición específica (arrastrar el slider de progreso). */
    private void saltarAPosicion(double segundos) {
        segundosTranscurridos = (int) segundos;
        if (usandoAudioReal) {
            audio.buscarPosicion(segundos);
        }
        actualizarBarraProgreso();
    }

    private void actualizarVista() {
        Cancion actual = cancionMostrada();
        botonAnterior.setDisable(!(reproductor.puedeRetroceder() && actual != null));

        if (actual == null) {
            audio.liberar();
            usandoAudioReal = false;
            etiquetaNombre.setText("Presiona Siguiente ⏭");
            etiquetaArtista.setText("");
            etiquetaFuente.setText("");
            portada.setImage(null);
            sliderProgreso.setValue(0);
            etiquetaTiempoActual.setText("0:00");
            etiquetaTiempoTotal.setText("0:00");
            botonReproducirPausar.setDisable(true);
            corazon.setVisible(false);
            detenerReproduccion();
            return;
        }

        botonReproducirPausar.setDisable(false);
        corazon.setVisible(true);
        etiquetaNombre.setText(actual.getNombre());
        etiquetaArtista.setText(actual.getArtista() + " — " + actual.getAlbum());
        actualizarCorazon(actual);
        actualizarPortada(actual);

        sliderProgreso.setMax(Math.max(actual.getDuracionSegundos(), 1));
        etiquetaTiempoTotal.setText(actual.getDuracionFormateada());

        cargarAudioSiCorresponde(actual);
        etiquetaFuente.setText(usandoAudioReal ? "🔊 Real" : "Simulado");

        // Si ya se estaba reproduciendo, la nueva canción continúa sola
        // (igual que cualquier reproductor real), sin que el usuario
        // tenga que volver a presionar Reproducir.
        if (reproduciendo && usandoAudioReal) {
            audio.reproducir();
        }
        actualizarBarraProgreso();
    }

    /**
     * Intenta cargar el archivo de audio real de la canción actual. Si no
     * tiene archivo asociado, o no existe en esa ruta, se queda en modo
     * simulado. Si existe pero falla al decodificarlo (formato dañado,
     * etc.), ReproductorAudio avisa de forma asíncrona por alFallar() y
     * se cae a modo simulado en ese momento — nunca se interrumpe la
     * experiencia del usuario por un archivo de audio problemático.
     */
    private void cargarAudioSiCorresponde(Cancion actual) {
        audio.liberar();
        usandoAudioReal = false;

        String rutaAudio = actual.getRutaArchivo();
        if (rutaAudio == null || !new File(rutaAudio).exists()) {
            return;
        }

        audio.cargar(rutaAudio);
        audio.alListo(() -> {
            double duracionReal = audio.obtenerDuracionSegundos();
            if (duracionReal > 0) {
                sliderProgreso.setMax(duracionReal);
                etiquetaTiempoTotal.setText(formatoTiempo((int) Math.round(duracionReal)));
            }
        });
        audio.alFallar(() -> {
            usandoAudioReal = false;
            etiquetaFuente.setText("Simulado");
            etiquetaFuente.setTooltip(new javafx.scene.control.Tooltip(
                    "No se pudo leer el archivo de audio: se usa la barra simulada."));
        });
        audio.alTerminar(this::manejarFinDeAudioReal);
        usandoAudioReal = true;
    }

    private void actualizarBarraProgreso() {
        sliderProgreso.setValue(segundosTranscurridos);
        etiquetaTiempoActual.setText(formatoTiempo(segundosTranscurridos));
    }

    private void actualizarPortada(Cancion actual) {
        String ruta = actual.getRutaPortada();
        if (ruta != null && new File(ruta).exists()) {
            portada.setImage(new Image(new File(ruta).toURI().toString(), 56, 56, true, true, true));
        } else {
            portada.setImage(null);
        }
    }

    private void actualizarCorazon(Cancion actual) {
        corazon.getStyleClass().removeAll("activo");
        if (biblioteca.esFavorita(actual)) {
            corazon.getStyleClass().add("activo");
        }
    }

    private void alternarFavoritaActual() {
        Cancion actual = cancionMostrada();
        if (actual == null) {
            return;
        }
        if (biblioteca.esFavorita(actual)) {
            biblioteca.desmarcarFavorita(actual);
        } else {
            biblioteca.marcarFavorita(actual);
        }
        actualizarCorazon(actual);
        notificarCambio();
    }

    private String formatoTiempo(int segundos) {
        return String.format("%d:%02d", segundos / 60, segundos % 60);
    }

    private void notificarCambio() {
        if (alCambiarEstado != null) {
            alCambiarEstado.run();
        }
    }

    /** ¿Hay algo sonando (real o simulado) en este momento? Lo consulta CeldaCancion para el ecualizador animado. */
    public boolean estaReproduciendoAhora() {
        return reproduciendo;
    }

    /** Refresca la vista sin cambiar de modo (por ejemplo, tras editar la canción que está sonando). */
    public void refrescar() {
        actualizarVista();
    }

    /** Libera los recursos de audio real. Se llama al cerrar la aplicación. */
    public void liberarRecursos() {
        temporizador.stop();
        audio.liberar();
    }
}
