package vista;

import controlador.Biblioteca;
import modelo.Cancion;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.geometry.Pos;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.MenuItem;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;

import java.io.File;
import java.util.Random;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * Fila de canción estilo Spotify, usada como celda personalizada de la
 * ListView de la biblioteca: portada en miniatura, nombre + artista,
 * duración, corazón de favorita (bonificación: Lista de favoritas) y un
 * mini ecualizador animado cuando es la canción que está sonando en ese
 * momento — un detalle interactivo pequeño pero muy reconocible de
 * cualquier reproductor real.
 *
 * Decisión de diseño importante sobre el doble clic ("reproducción
 * directa"): un DOBLE clic en una fila SÍ reproduce esa canción de
 * inmediato (como en Spotify real), pero sin tocar el estado interno del
 * modo activo — no llama a reproductor.siguiente()/anterior(), así que no
 * saca nada de la cola FIFO, no mueve el cursor de la lista circular, ni
 * el índice del árbol. Es una vista previa que convive con la navegación
 * real: en cuanto se presiona Siguiente/Anterior en la barra inferior, se
 * retoma la navegación genuina del modo activo (ver BarraReproduccion).
 * Esto evita el problema real que sí existiría con un solo "saltar a
 * cualquier posición" dentro de la estructura del modo (una cola FIFO no
 * debería permitir saltar al medio, por ejemplo) sin renunciar a la
 * comodidad de poder escuchar cualquier canción con un doble clic. Un
 * clic SENCILLO en la fila solo la selecciona (para Editar/Eliminar), y
 * el corazón marca/desmarca favorita.
 */
public class CeldaCancion extends ListCell<Cancion> {

    private final Biblioteca biblioteca;
    private final Supplier<Cancion> cancionMostradaSupplier;
    private final BooleanSupplier estaSonando;
    private final Consumer<Cancion> alEditar;
    private final Consumer<Cancion> alEliminar;
    private final Runnable alCambiarFavorita;
    private final Consumer<Cancion> alReproducirDirecto;

    private final StackPane contenedorPortada = new StackPane();
    private final ImageView portada = new ImageView();
    private final Label nombre = new Label();
    private final Label artista = new Label();
    private final Label duracion = new Label();
    private final Label corazon = new Label("♥");
    private final HBox contenedorEcualizador = new HBox(2);
    private final Rectangle[] barritas = new Rectangle[3];
    private final Timeline animacionEcualizador;
    private final Random random = new Random();
    private final HBox raiz;

    public CeldaCancion(Biblioteca biblioteca, Supplier<Cancion> cancionMostradaSupplier, BooleanSupplier estaSonando,
                         Consumer<Cancion> alEditar, Consumer<Cancion> alEliminar, Runnable alCambiarFavorita,
                         Consumer<Cancion> alReproducirDirecto) {
        this.biblioteca = biblioteca;
        this.cancionMostradaSupplier = cancionMostradaSupplier;
        this.estaSonando = estaSonando;
        this.alEditar = alEditar;
        this.alEliminar = alEliminar;
        this.alCambiarFavorita = alCambiarFavorita;
        this.alReproducirDirecto = alReproducirDirecto;

        getStyleClass().add("song-cell");

        contenedorPortada.getStyleClass().add("song-cover");
        contenedorPortada.setPrefSize(40, 40);
        contenedorPortada.setMinSize(40, 40);
        portada.setFitWidth(40);
        portada.setFitHeight(40);
        Rectangle recorte = new Rectangle(40, 40);
        recorte.setArcWidth(8);
        recorte.setArcHeight(8);
        portada.setClip(recorte);
        contenedorPortada.getChildren().add(portada);

        for (int i = 0; i < barritas.length; i++) {
            Rectangle barra = new Rectangle(3, 6);
            barra.getStyleClass().add("eq-bar");
            barritas[i] = barra;
        }
        contenedorEcualizador.getChildren().addAll(barritas);
        contenedorEcualizador.getStyleClass().add("eq-container");
        contenedorEcualizador.setPrefWidth(18);
        contenedorEcualizador.setVisible(false);

        nombre.getStyleClass().add("song-title");
        artista.getStyleClass().add("song-artist");
        duracion.getStyleClass().add("song-meta");
        corazon.getStyleClass().add("favorite-icon");
        corazon.setOnMouseClicked(e -> alternarFavorita());

        VBox info = new VBox(2, nombre, artista);
        HBox.setHgrow(info, Priority.ALWAYS);

        Region espaciador = new Region();
        HBox.setHgrow(espaciador, Priority.ALWAYS);

        raiz = new HBox(10, contenedorEcualizador, contenedorPortada, info, espaciador, duracion, corazon);
        raiz.setAlignment(Pos.CENTER_LEFT);

        animacionEcualizador = new Timeline(new KeyFrame(Duration.millis(220), e -> pulsarBarritas()));
        animacionEcualizador.setCycleCount(Timeline.INDEFINITE);

        setOnContextMenuRequested(evento -> {
            if (getItem() != null) {
                construirMenuContextual().show(this, evento.getScreenX(), evento.getScreenY());
            }
        });

        // Doble clic = reproducción directa (ver explicación de la clase).
        setOnMouseClicked(evento -> {
            if (evento.getClickCount() == 2 && getItem() != null && alReproducirDirecto != null) {
                alReproducirDirecto.accept(getItem());
            }
        });
    }

    @Override
    protected void updateItem(Cancion cancion, boolean vacio) {
        super.updateItem(cancion, vacio);

        if (vacio || cancion == null) {
            setText(null);
            setGraphic(null);
            detenerEcualizador();
            return;
        }

        nombre.setText(cancion.getNombre());
        artista.setText(cancion.getArtista());
        duracion.setText(cancion.getDuracionFormateada());

        corazon.getStyleClass().removeAll("activo");
        if (biblioteca.esFavorita(cancion)) {
            corazon.getStyleClass().add("activo");
        }

        actualizarPortada(cancion);

        boolean esLaActual = cancion.equals(cancionMostradaSupplier.get());
        getStyleClass().removeAll("playing");
        nombre.getStyleClass().removeAll("playing");

        if (esLaActual) {
            getStyleClass().add("playing");
            nombre.getStyleClass().add("playing");
            contenedorEcualizador.setVisible(true);
            if (estaSonando.getAsBoolean()) {
                iniciarEcualizador();
            } else {
                detenerEcualizador(); // es la actual pero está en pausa: barras quietas, sin animar
            }
        } else {
            contenedorEcualizador.setVisible(false);
            detenerEcualizador();
        }

        setText(null);
        setGraphic(raiz);
    }

    private void pulsarBarritas() {
        for (Rectangle barra : barritas) {
            barra.setHeight(4 + random.nextDouble() * 12);
        }
    }

    private void iniciarEcualizador() {
        if (animacionEcualizador.getStatus() != Timeline.Status.RUNNING) {
            animacionEcualizador.play();
        }
    }

    private void detenerEcualizador() {
        animacionEcualizador.stop();
        for (Rectangle barra : barritas) {
            barra.setHeight(6);
        }
    }

    private void actualizarPortada(Cancion cancion) {
        String ruta = cancion.getRutaPortada();
        if (ruta != null && new File(ruta).exists()) {
            portada.setImage(new Image(new File(ruta).toURI().toString(), 40, 40, true, true, true));
        } else {
            portada.setImage(null);
        }
    }

    private void alternarFavorita() {
        Cancion cancion = getItem();
        if (cancion == null) {
            return;
        }
        if (biblioteca.esFavorita(cancion)) {
            biblioteca.desmarcarFavorita(cancion);
        } else {
            biblioteca.marcarFavorita(cancion);
        }
        if (alCambiarFavorita != null) {
            alCambiarFavorita.run();
        }
    }

    private ContextMenu construirMenuContextual() {
        Cancion cancion = getItem();
        ContextMenu menu = new ContextMenu();

        MenuItem itemEditar = new MenuItem("Editar");
        itemEditar.setOnAction(e -> alEditar.accept(cancion));

        MenuItem itemFavorita = new MenuItem(biblioteca.esFavorita(cancion) ? "Quitar de favoritas" : "Marcar como favorita");
        itemFavorita.setOnAction(e -> alternarFavorita());

        MenuItem itemEliminar = new MenuItem("Eliminar");
        itemEliminar.setOnAction(e -> alEliminar.accept(cancion));

        menu.getItems().addAll(itemEditar, itemFavorita, itemEliminar);
        return menu;
    }
}
