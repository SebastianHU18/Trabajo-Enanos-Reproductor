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

public class BarraLateral extends VBox {

    private final Button botonBiblioteca = new Button("📚  Biblioteca");
    private final Button botonFavoritas = new Button("♥  Favoritas");
    private final Button botonHistorial = new Button("🕑  Historial y estadísticas");
    private final ToggleButton botonTemaOscuro = new ToggleButton();

    private final Map<TipoModo, Button> botonesModo = new EnumMap<>(TipoModo.class);
    private TipoModo modoSeleccionado;
    private Consumer<Boolean> temaCallback = oscuro -> {};

    public BarraLateral() {
        getStyleClass().add("sidebar");
        setPrefWidth(240);
        setMinWidth(240);
        setSpacing(4);

        Label logo = new Label("🎵 El Enano Despechado");
        logo.getStyleClass().add("sidebar-logo");
        logo.setWrapText(true);
        logo.setMaxWidth(240 - 24);

        botonBiblioteca.getStyleClass().addAll("sidebar-nav-button", "selected");
        botonFavoritas.getStyleClass().add("sidebar-nav-button");
        botonHistorial.getStyleClass().add("sidebar-nav-button");
        for (Button boton : new Button[]{botonBiblioteca, botonFavoritas, botonHistorial}) {
            boton.setMaxWidth(Double.MAX_VALUE);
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
        botonTemaOscuro.setSelected(true);
        actualizarTextoTema();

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

    public void alternarTemaDesdeAtajo() {
        botonTemaOscuro.setSelected(!botonTemaOscuro.isSelected());
        actualizarTextoTema();
        temaCallback.accept(botonTemaOscuro.isSelected());
    }

    private void actualizarTextoTema() {
        botonTemaOscuro.setText(botonTemaOscuro.isSelected() ? "☀  Modo claro" : "🌙  Modo oscuro");
    }

    public void marcarModoSeleccionado(TipoModo tipo) {
        if (modoSeleccionado != null) {
            botonesModo.get(modoSeleccionado).getStyleClass().remove("selected");
        }
        botonesModo.get(tipo).getStyleClass().add("selected");
        modoSeleccionado = tipo;
    }
}
