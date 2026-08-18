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
        cancionDirecta = null;
        reproductor.siguiente();
        segundosTranscurridos = 0;
        actualizarVista();
        notificarCambio();
    }

    void anterior() {
        if (!reproductor.puedeRetroceder()) {
            return;
        }
        cancionDirecta = null;
        reproductor.anterior();
        segundosTranscurridos = 0;
        actualizarVista();
        notificarCambio();
    }

    public void reproducirDirectamente(Cancion cancion) {
        if (cancion == null) {
            return;
        }
        cancionDirecta = cancion;
        segundosTranscurridos = 0;
        actualizarVista();
        if (!reproduciendo) {
            iniciarReproduccion();
        } else {
            notificarCambio();
        }
    }

    private Cancion cancionMostrada() {
        return cancionDirecta != null ? cancionDirecta : reproductor.obtenerCancionActual();
    }

    public Cancion obtenerCancionMostrada() {
        return cancionMostrada();
    }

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

    private void manejarFinDeAudioReal() {
        Cancion actual = cancionMostrada();
        if (actual != null) {
            segundosTranscurridos = actual.getDuracionSegundos();
        }
        detenerReproduccion();
        actualizarBarraProgreso();
    }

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

        if (reproduciendo && usandoAudioReal) {
            audio.reproducir();
        }
        actualizarBarraProgreso();
    }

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

    public boolean estaReproduciendoAhora() {
        return reproduciendo;
    }

    public void refrescar() {
        actualizarVista();
    }

    public void liberarRecursos() {
        temporizador.stop();
        audio.liberar();
    }
}
