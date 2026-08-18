package vista;

import controlador.TipoModo;

import javafx.geometry.Insets;
import javafx.geometry.Orientation;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.control.ToggleButton;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Sidebar oscuro estilo Spotify: navegación de la app, selector de modo de
 * reproducción (aquí es donde vive el requisito obligatorio del enunciado
 * de "selector de modo", integrado al lenguaje visual de la barra lateral
 * en vez de un JComboBox suelto), y el toggle de modo oscuro/claro.
 *
 * No conoce Biblioteca ni ReproductorMusical directamente: solo expone
 * callbacks (Runnable/Consumer) que VentanaPrincipal conecta con la lógica
 * real — así esta clase se queda enfocada únicamente en construir y
 * actualizar su propia apariencia.
 */
public class BarraLateral extends VBox {

    private final Button botonBiblioteca = new Button("📚  Biblioteca");
    private final Button botonFavoritas = new Button("♥  Favoritas");
    private final Button botonHistorial = new Button("🕑  Historial y estadísticas");
    // El texto de este botón muestra el modo AL QUE SE CAMBIA (el destino),
    // no el modo actual — ver actualizarTextoTema().
    private final ToggleButton botonTemaOscuro = new ToggleButton();

    private final Map<TipoModo, Button> botonesModo = new EnumMap<>(TipoModo.class);
    private TipoModo modoSeleccionado;
    private Consumer<Boolean> temaCallback = oscuro -> {};

    public BarraLateral() {
        getStyleClass().add("sidebar");
        // "🕑  Historial y estadísticas" es el texto más largo del sidebar;
        // 240 le da margen suficiente para no recortarse.
        setPrefWidth(240);
        setMinWidth(240);
        setSpacing(4);

        Label logo = new Label("🎵 El Enano Despechado");
        logo.getStyleClass().add("sidebar-logo");
        // El nombre es más largo que el ancho fijo del sidebar (240px).
        // En vez de ensancharlo o recortarlo con "...", se deja pasar a
        // una segunda línea (wrapText) — el sidebar mantiene su ancho.
        logo.setWrapText(true);
        logo.setMaxWidth(240 - 24); // ancho del sidebar menos su padding horizontal (12+12)

        botonBiblioteca.getStyleClass().addAll("sidebar-nav-button", "selected");
        botonFavoritas.getStyleClass().add("sidebar-nav-button");
        botonHistorial.getStyleClass().add("sidebar-nav-button");
        for (Button boton : new Button[]{botonBiblioteca, botonFavoritas, botonHistorial}) {
            boton.setMaxWidth(Double.MAX_VALUE);
            // Mismo fix que en DialogoCancion: sin esto, si alguna vez el
            // ancho disponible queda por debajo del texto completo, JavaFX
            // lo recorta a "..." en vez de simplemente no crecer más.
            boton.setMinWidth(Region.USE_PREF_SIZE);
        }

        Separator separador1 = new Separator(Orientation.HORIZONTAL);
        separador1.getStyleClass().add("sidebar-separator");
        separador1.setPadding(new Insets(12, 0, 8, 0));

        Label etiquetaModo = new Label("MODO DE REPRODUCCIÓN");
        etiquetaModo.getStyleClass().add("text-secondary");
        etiquetaModo.setPadding(new Insets(4, 0, 6, 8));

        VBox contenedorModos = new VBox(4);
        for (TipoModo tipo : TipoModo.values()) {
            Button botonModo = new Button(tipo.toString());
            botonModo.getStyleClass().add("sidebar-mode-button");
            botonModo.setMaxWidth(Double.MAX_VALUE);
            botonModo.setMinWidth(Region.USE_PREF_SIZE);
            botonesModo.put(tipo, botonModo);
            contenedorModos.getChildren().add(botonModo);
        }

        Separator separador2 = new Separator(Orientation.HORIZONTAL);
        separador2.getStyleClass().add("sidebar-separator");
        separador2.setPadding(new Insets(12, 0, 8, 0));

        botonTemaOscuro.getStyleClass().add("sidebar-nav-button");
        botonTemaOscuro.setMaxWidth(Double.MAX_VALUE);
        botonTemaOscuro.setMinWidth(Region.USE_PREF_SIZE);
        botonTemaOscuro.setSelected(true); // oscuro es el tema inicial
        actualizarTextoTema();

        // Empuja el toggle de tema hasta el fondo del sidebar.
        VBox espaciador = new VBox();
        VBox.setVgrow(espaciador, Priority.ALWAYS);

        getChildren().addAll(
                logo,
                botonBiblioteca, botonFavoritas, botonHistorial,
                separador1, etiquetaModo, contenedorModos,
                espaciador,
                separador2, botonTemaOscuro
        );
    }

    // ---------------- conexión con la lógica (VentanaPrincipal) ----------------

    public void alHacerClicBiblioteca(Runnable accion) {
        botonBiblioteca.setOnAction(e -> accion.run());
    }

    public void alHacerClicFavoritas(Runnable accion) {
        botonFavoritas.setOnAction(e -> accion.run());
    }

    public void alHacerClicHistorial(Runnable accion) {
        botonHistorial.setOnAction(e -> accion.run());
    }

    public void alCambiarModo(Consumer<TipoModo> accion) {
        for (Map.Entry<TipoModo, Button> entrada : botonesModo.entrySet()) {
            entrada.getValue().setOnAction(e -> {
                marcarModoSeleccionado(entrada.getKey());
                accion.accept(entrada.getKey());
            });
        }
    }

    public void alCambiarTema(Consumer<Boolean> accion) {
        this.temaCallback = accion;
        botonTemaOscuro.setOnAction(e -> {
            actualizarTextoTema();
            temaCallback.accept(botonTemaOscuro.isSelected());
        });
    }

    /** Invertir el tema desde el atajo de teclado (Ctrl+D), manteniendo sincronizado el estado visual del botón. */
    public void alternarTemaDesdeAtajo() {
        botonTemaOscuro.setSelected(!botonTemaOscuro.isSelected());
        actualizarTextoTema();
        temaCallback.accept(botonTemaOscuro.isSelected());
    }

    /**
     * El texto del botón muestra el modo AL QUE SE VA A CAMBIAR si se hace
     * clic (el destino), no el modo en el que ya se está — así el usuario
     * sabe qué va a pasar antes de presionarlo, en vez de tener que
     * adivinar si "Modo oscuro" significa "estoy en oscuro" o "cambiar a
     * oscuro". Si el tema activo es el oscuro (selected == true), se
     * ofrece pasar a claro, y viceversa.
     */
    private void actualizarTextoTema() {
        botonTemaOscuro.setText(botonTemaOscuro.isSelected() ? "☀  Modo claro" : "🌙  Modo oscuro");
    }

    /** Refleja visualmente cuál modo está activo (se llama también al seleccionar el modo inicial). */
    public void marcarModoSeleccionado(TipoModo tipo) {
        if (modoSeleccionado != null) {
            botonesModo.get(modoSeleccionado).getStyleClass().remove("selected");
        }
        botonesModo.get(tipo).getStyleClass().add("selected");
        modoSeleccionado = tipo;
    }
}
