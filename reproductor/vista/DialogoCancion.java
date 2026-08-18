package vista;

import controlador.Biblioteca;
import modelo.Cancion;

import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.stage.FileChooser;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.File;

public class DialogoCancion {

    private final Stage escenario;

    private final TextField campoNombre = new TextField();
    private final TextField campoArtista = new TextField();
    private final TextField campoAlbum = new TextField();
    private final TextField campoGenero = new TextField();
    private final Spinner<Integer> campoMinutos = new Spinner<>(0, 999, 0);
    private final Spinner<Integer> campoSegundos = new Spinner<>(0, 59, 0);
    private final Spinner<Integer> campoAnio = new Spinner<>(1900, 2100, 2000);
    private final Label etiquetaPortada = new Label("(sin portada)");
    private final ImageView previewPortada = new ImageView();
    private final Label etiquetaAudio = new Label("(sin audio real — se usará barra simulada)");
    private final Label etiquetaDuracionFija = new Label();
    private final HBox filaDuracionEditable =
            new HBox(6, campoMinutos, new Label("min"), campoSegundos, new Label("seg"));
    private final HBox filaDuracionFija = new HBox(etiquetaDuracionFija);

    private final Biblioteca biblioteca;
    private final Cancion cancionExistente;

    private String rutaPortadaSeleccionada;
    private String rutaAudioSeleccionada;
    private boolean confirmado = false;

    public DialogoCancion(Stage propietario, String titulo, Cancion cancionExistente, Biblioteca biblioteca) {
        this.biblioteca = biblioteca;
        this.cancionExistente = cancionExistente;

        escenario = new Stage();
        escenario.initOwner(propietario);
        escenario.initModality(Modality.APPLICATION_MODAL);
        escenario.setTitle(titulo);
        escenario.setResizable(false);

        VBox raiz = construirFormulario();
        Scene escena = new Scene(raiz);
        escena.getStylesheets().addAll(propietario.getScene().getStylesheets());
        escenario.setScene(escena);

        if (cancionExistente != null) {
            cargarDatos(cancionExistente);
        }
    }

    private VBox construirFormulario() {
        GridPane grilla = new GridPane();
        grilla.setHgap(14);
        grilla.setVgap(12);

        ColumnConstraints columnaEtiquetas = new ColumnConstraints();
        columnaEtiquetas.setMinWidth(110);
        columnaEtiquetas.setPrefWidth(110);
        columnaEtiquetas.setHgrow(Priority.NEVER);

        ColumnConstraints columnaCampos = new ColumnConstraints();
        columnaCampos.setHgrow(Priority.ALWAYS);
        columnaCampos.setFillWidth(true);

        grilla.getColumnConstraints().addAll(columnaEtiquetas, columnaCampos);

        campoMinutos.setEditable(true);
        campoSegundos.setEditable(true);
        campoAnio.setEditable(true);

        int fila = 0;
        agregarFila(grilla, fila++, "Nombre", campoNombre);
        agregarFila(grilla, fila++, "Artista", campoArtista);
        agregarFila(grilla, fila++, "Álbum", campoAlbum);
        agregarFila(grilla, fila++, "Género", campoGenero);
        agregarFila(grilla, fila++, "Año", campoAnio);

        filaDuracionEditable.setAlignment(Pos.CENTER_LEFT);

        etiquetaDuracionFija.getStyleClass().add("song-meta");
        filaDuracionFija.setAlignment(Pos.CENTER_LEFT);
        filaDuracionFija.setVisible(false);
        filaDuracionFija.setManaged(false);

        StackPane contenedorDuracion = new StackPane(filaDuracionEditable, filaDuracionFija);
        contenedorDuracion.setAlignment(Pos.CENTER_LEFT);
        agregarFila(grilla, fila++, "Duración", contenedorDuracion);

        Button botonPortada = new Button("Elegir portada...");
        botonPortada.getStyleClass().add("btn-secondary");
        botonPortada.setMinWidth(Region.USE_PREF_SIZE);
        botonPortada.setOnAction(e -> elegirPortada());
        previewPortada.setFitWidth(44);
        previewPortada.setFitHeight(44);
        etiquetaPortada.setMaxWidth(150);
        HBox filaPortada = new HBox(10, previewPortada, botonPortada, etiquetaPortada);
        filaPortada.setAlignment(Pos.CENTER_LEFT);
        agregarFila(grilla, fila++, "Portada", filaPortada);

        Button botonAudio = new Button("Elegir audio...");
        botonAudio.getStyleClass().add("btn-secondary");
        botonAudio.setMinWidth(Region.USE_PREF_SIZE);
        botonAudio.setOnAction(e -> elegirAudio());
        Button botonQuitarAudio = new Button("Quitar");
        botonQuitarAudio.getStyleClass().add("btn-secondary");
        botonQuitarAudio.setMinWidth(Region.USE_PREF_SIZE);
        botonQuitarAudio.setOnAction(e -> quitarAudio());
        etiquetaAudio.setMaxWidth(150);
        HBox filaAudio = new HBox(10, botonAudio, botonQuitarAudio, etiquetaAudio);
        filaAudio.setAlignment(Pos.CENTER_LEFT);
        agregarFila(grilla, fila++, "Audio real", filaAudio);

        Button botonAceptar = new Button("Aceptar");
        botonAceptar.getStyleClass().add("btn-primary");
        botonAceptar.setOnAction(e -> aceptar());
        Button botonCancelar = new Button("Cancelar");
        botonCancelar.getStyleClass().add("btn-secondary");
        botonCancelar.setOnAction(e -> escenario.close());

        HBox filaBotones = new HBox(10, botonCancelar, botonAceptar);
        filaBotones.setAlignment(Pos.CENTER_RIGHT);

        VBox raiz = new VBox(22, grilla, filaBotones);
        raiz.getStyleClass().add("dialog-root");
        raiz.setPrefWidth(580);
        raiz.setMinWidth(560);
        return raiz;
    }

    private void agregarFila(GridPane grilla, int fila, String etiqueta, javafx.scene.Node campo) {
        Label label = new Label(etiqueta);
        label.getStyleClass().add("dialog-field-label");
        label.setMinWidth(Region.USE_PREF_SIZE);
        grilla.add(label, 0, fila);
        grilla.add(campo, 1, fila);
    }

    private void elegirPortada() {
        FileChooser selector = new FileChooser();
        selector.setTitle("Elegir portada");
        selector.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Imágenes (jpg, jpeg, png, gif)", "*.jpg", "*.jpeg", "*.png", "*.gif"));
        File archivo = selector.showOpenDialog(escenario);
        if (archivo != null) {
            rutaPortadaSeleccionada = archivo.getAbsolutePath();
            etiquetaPortada.setText(archivo.getName());
            etiquetaPortada.setTooltip(new Tooltip(archivo.getName()));
            mostrarPreview(rutaPortadaSeleccionada);
        }
    }

    private void mostrarPreview(String ruta) {
        if (ruta == null) {
            previewPortada.setImage(null);
            return;
        }
        File archivo = new File(ruta);
        if (!archivo.exists()) {
            previewPortada.setImage(null);
            return;
        }
        previewPortada.setImage(new Image(archivo.toURI().toString(), 44, 44, true, true, true));
    }

    private void elegirAudio() {
        FileChooser selector = new FileChooser();
        selector.setTitle("Elegir audio");
        selector.getExtensionFilters().add(new FileChooser.ExtensionFilter("Audio (mp3, wav)", "*.mp3", "*.wav"));
        File archivo = selector.showOpenDialog(escenario);
        if (archivo != null) {
            rutaAudioSeleccionada = archivo.getAbsolutePath();
            etiquetaAudio.setText(archivo.getName());
            etiquetaAudio.setTooltip(new Tooltip(archivo.getName()));
            bloquearDuracion(true);
            intentarDetectarDuracion(archivo);

            if (campoNombre.getText().trim().isEmpty()) {
                campoNombre.setText(quitarExtension(archivo.getName()));
            }
        }
    }

    private String quitarExtension(String nombreArchivo) {
        int posicionPunto = nombreArchivo.lastIndexOf('.');
        return posicionPunto > 0 ? nombreArchivo.substring(0, posicionPunto) : nombreArchivo;
    }

    private void quitarAudio() {
        rutaAudioSeleccionada = null;
        etiquetaAudio.setText("(sin audio real — se usará barra simulada)");
        bloquearDuracion(false);
    }

    private void bloquearDuracion(boolean bloquear) {
        filaDuracionEditable.setVisible(!bloquear);
        filaDuracionEditable.setManaged(!bloquear);
        filaDuracionFija.setVisible(bloquear);
        filaDuracionFija.setManaged(bloquear);
    }

    private void intentarDetectarDuracion(File archivo) {
        try {
            Media media = new Media(archivo.toURI().toString());
            MediaPlayer temporal = new MediaPlayer(media);
            temporal.setOnReady(() -> {
                javafx.util.Duration duracion = temporal.getTotalDuration();
                if (duracion != null && !duracion.isUnknown()) {
                    int segundosTotales = (int) Math.round(duracion.toSeconds());
                    campoMinutos.getValueFactory().setValue(segundosTotales / 60);
                    campoSegundos.getValueFactory().setValue(segundosTotales % 60);
                    etiquetaDuracionFija.setText(String.format(
                            "%d:%02d (fija, detectada del archivo de audio)",
                            segundosTotales / 60, segundosTotales % 60));
                }
                temporal.dispose();
            });
            temporal.setOnError(() -> {
                temporal.dispose();
                bloquearDuracion(false);
            });
        } catch (Exception ex) {
            bloquearDuracion(false);
        }
    }

    private void cargarDatos(Cancion c) {
        campoNombre.setText(c.getNombre());
        campoArtista.setText(c.getArtista());
        campoAlbum.setText(c.getAlbum());
        campoGenero.setText(c.getGenero());
        campoAnio.getValueFactory().setValue(c.getAnioLanzamiento());
        campoMinutos.getValueFactory().setValue(c.getDuracionSegundos() / 60);
        campoSegundos.getValueFactory().setValue(c.getDuracionSegundos() % 60);

        rutaPortadaSeleccionada = c.getRutaPortada();
        if (rutaPortadaSeleccionada != null) {
            String nombreArchivo = new File(rutaPortadaSeleccionada).getName();
            etiquetaPortada.setText(nombreArchivo);
            etiquetaPortada.setTooltip(new Tooltip(nombreArchivo));
            mostrarPreview(rutaPortadaSeleccionada);
        }
        rutaAudioSeleccionada = c.getRutaArchivo();
        if (rutaAudioSeleccionada != null) {
            File archivoAudio = new File(rutaAudioSeleccionada);
            String nombreArchivo = archivoAudio.getName();
            etiquetaAudio.setText(nombreArchivo);
            etiquetaAudio.setTooltip(new Tooltip(nombreArchivo));
            if (archivoAudio.exists()) {
                bloquearDuracion(true);
                intentarDetectarDuracion(archivoAudio);
            }
        }
    }

    private void aceptar() {
        if (campoNombre.getText().trim().isEmpty() || campoArtista.getText().trim().isEmpty()) {
            mostrarAdvertencia("Nombre y artista son obligatorios.");
            return;
        }
        if (existeOtraCancionConMismoNombreYArtista()) {
            mostrarAdvertencia("Ya existe una canción con ese mismo nombre y artista en la biblioteca.\n"
                    + "Cambia el nombre o el artista para diferenciarla.");
            return;
        }
        confirmado = true;
        escenario.close();
    }

    private boolean existeOtraCancionConMismoNombreYArtista() {
        Cancion candidata = construirCancion();
        for (Cancion c : biblioteca.listarTodas()) {
            boolean esLaMismaQueSeEstaEditando = cancionExistente != null && c.equals(cancionExistente);
            if (c.equals(candidata) && !esLaMismaQueSeEstaEditando) {
                return true;
            }
        }
        return false;
    }

    private void mostrarAdvertencia(String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.WARNING, mensaje);
        alerta.getDialogPane().getStylesheets().addAll(escenario.getScene().getStylesheets());
        alerta.showAndWait();
    }

    public void mostrarYEsperar() {
        escenario.showAndWait();
    }

    public boolean fueConfirmado() {
        return confirmado;
    }

    public Cancion construirCancion() {
        int duracionTotal = campoMinutos.getValue() * 60 + campoSegundos.getValue();
        Cancion c = new Cancion(
                campoNombre.getText().trim(),
                campoArtista.getText().trim(),
                campoAlbum.getText().trim(),
                duracionTotal,
                campoGenero.getText().trim(),
                campoAnio.getValue()
        );
        c.setRutaPortada(rutaPortadaSeleccionada);
        c.setRutaArchivo(rutaAudioSeleccionada);
        return c;
    }
}
