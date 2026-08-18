package vista;

import controlador.Biblioteca;
import controlador.ReproductorMusical;
import modelo.Cancion;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * Vista principal de la biblioteca: búsqueda EN VIVO (bonificación:
 * Filtros, mejorada respecto a la versión Swing que necesitaba un botón
 * "Buscar" — acá filtra mientras se escribe), filtro "solo favoritas"
 * (bonificación: Lista de favoritas) y la lista de canciones en sí,
 * usando CeldaCancion como celda personalizada.
 */
public class VistaBiblioteca extends BorderPane {

    private final Biblioteca biblioteca;
    private final ReproductorMusical reproductor;

    private final TextField campoBusqueda = new TextField();
    private final ComboBox<String> selectorCampo = new ComboBox<>(
            FXCollections.observableArrayList("Nombre", "Artista", "Género", "Álbum"));
    private final CheckBox soloFavoritas = new CheckBox("Solo favoritas");
    private final Button botonAgregar = new Button("+  Agregar canción");
    private final Label contador = new Label();

    private final ObservableList<Cancion> cancionesMostradas = FXCollections.observableArrayList();
    private final ListView<Cancion> listaCanciones = new ListView<>(cancionesMostradas);

    private Consumer<Cancion> alEditar = c -> {};
    private Consumer<Cancion> alEliminar = c -> {};
    private Runnable alAgregar = () -> {};
    private Consumer<Cancion> alReproducirDirecto = c -> {};
    private BooleanSupplier estaSonando = () -> false;
    // Por defecto cae en la canción del modo activo; VentanaPrincipal lo
    // reemplaza por BarraReproduccion::obtenerCancionMostrada, que además
    // tiene en cuenta la reproducción directa (doble clic) en curso.
    private Supplier<Cancion> cancionMostrada;

    public VistaBiblioteca(Biblioteca biblioteca, ReproductorMusical reproductor) {
        this.biblioteca = biblioteca;
        this.reproductor = reproductor;
        this.cancionMostrada = reproductor::obtenerCancionActual;

        getStyleClass().add("main-content");
        setPadding(new Insets(20, 24, 0, 24));

        setTop(construirEncabezado());
        setCenter(construirLista());

        refiltrar();
    }

    private VBox construirEncabezado() {
        Label titulo = new Label("Tu biblioteca");
        titulo.getStyleClass().add("heading-large");

        selectorCampo.getStyleClass().add("filter-combo");
        selectorCampo.getSelectionModel().selectFirst();
        selectorCampo.setOnAction(e -> refiltrar());

        campoBusqueda.getStyleClass().add("search-field");
        campoBusqueda.setPromptText("Buscar en tu biblioteca...");
        campoBusqueda.setPrefWidth(280);
        // Búsqueda en vivo: se refiltra en cada tecla, sin necesitar un botón.
        campoBusqueda.textProperty().addListener((obs, viejo, nuevo) -> refiltrar());

        soloFavoritas.getStyleClass().add("check-favoritas");
        soloFavoritas.setTextFill(javafx.scene.paint.Color.web("#B3B3B3"));
        soloFavoritas.setOnAction(e -> refiltrar());

        botonAgregar.getStyleClass().add("btn-primary");
        botonAgregar.setMinWidth(javafx.scene.layout.Region.USE_PREF_SIZE);
        botonAgregar.setOnAction(e -> alAgregar.run());

        Region espaciador = new Region();
        HBox.setHgrow(espaciador, Priority.ALWAYS);

        HBox filaControles = new HBox(10, selectorCampo, campoBusqueda, soloFavoritas, espaciador, botonAgregar);
        filaControles.setAlignment(Pos.CENTER_LEFT);
        filaControles.setPadding(new Insets(14, 0, 10, 0));

        contador.getStyleClass().add("text-secondary");

        VBox encabezado = new VBox(6, titulo, filaControles, contador);
        return encabezado;
    }

    private ListView<Cancion> construirLista() {
        listaCanciones.getStyleClass().add("song-list");
        listaCanciones.setCellFactory(lv -> new CeldaCancion(
                biblioteca, () -> cancionMostrada.get(),
                this::consultarSiSuena,
                c -> alEditar.accept(c),
                c -> alEliminar.accept(c),
                this::refiltrar,
                c -> alReproducirDirecto.accept(c)
        ));
        return listaCanciones;
    }

    private boolean consultarSiSuena() {
        return estaSonando.getAsBoolean();
    }

    /**
     * Recalcula qué canciones se muestran, a partir del texto de
     * búsqueda, el campo seleccionado y el checkbox de favoritas. Se
     * llama tanto por cambios de filtro como después de cualquier
     * operación CRUD (agregar/editar/eliminar) o de marcar/desmarcar una
     * favorita, para que la lista quede siempre consistente con
     * Biblioteca.
     */
    public void refiltrar() {
        String texto = campoBusqueda.getText() == null ? "" : campoBusqueda.getText().trim();
        List<Cancion> resultado;

        if (texto.isEmpty()) {
            resultado = biblioteca.listarTodas();
        } else {
            String campo = selectorCampo.getValue();
            if ("Artista".equals(campo)) {
                resultado = biblioteca.buscarPorArtista(texto);
            } else if ("Género".equals(campo)) {
                resultado = biblioteca.buscarPorGenero(texto);
            } else if ("Álbum".equals(campo)) {
                resultado = biblioteca.buscarPorAlbum(texto);
            } else {
                resultado = biblioteca.buscarPorNombre(texto);
            }
        }

        if (soloFavoritas.isSelected()) {
            resultado.removeIf(c -> !biblioteca.esFavorita(c));
        }

        cancionesMostradas.setAll(resultado);
        contador.setText(resultado.size() + (resultado.size() == 1 ? " canción" : " canciones"));
    }

    /** Refresca solo la apariencia de las celdas visibles (para el indicador de "sonando ahora"), sin recalcular el filtro. */
    public void refrescarVisual() {
        listaCanciones.refresh();
    }

    /** Activa/desactiva el filtro de favoritas desde fuera (usado por el botón "Favoritas" del sidebar). */
    public void mostrarSoloFavoritas(boolean activar) {
        soloFavoritas.setSelected(activar);
        refiltrar();
    }

    public void enfocarBusqueda() {
        campoBusqueda.requestFocus();
    }

    public Cancion obtenerCancionSeleccionada() {
        return listaCanciones.getSelectionModel().getSelectedItem();
    }

    public void alEditar(Consumer<Cancion> accion) {
        this.alEditar = accion;
    }

    public void alEliminar(Consumer<Cancion> accion) {
        this.alEliminar = accion;
    }

    public void alAgregar(Runnable accion) {
        this.alAgregar = accion;
    }

    public void alReproducirDirecto(Consumer<Cancion> accion) {
        this.alReproducirDirecto = accion;
    }

    public void establecerConsultaSiSuena(BooleanSupplier estaSonando) {
        this.estaSonando = estaSonando;
    }

    /** Reemplaza cómo se determina "cuál es la canción mostrada/sonando ahora" (ver BarraReproduccion.obtenerCancionMostrada). */
    public void establecerConsultaCancionMostrada(Supplier<Cancion> cancionMostrada) {
        this.cancionMostrada = cancionMostrada;
    }
}
