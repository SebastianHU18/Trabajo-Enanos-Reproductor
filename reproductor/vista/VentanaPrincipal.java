package vista;

import controlador.Biblioteca;
import controlador.ReproductorMusical;
import controlador.TipoModo;
import modelo.Cancion;

import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCodeCombination;
import javafx.scene.input.KeyCombination;
import javafx.scene.layout.BorderPane;
import javafx.scene.text.Font;
import javafx.stage.Stage;

import java.io.File;

public class VentanaPrincipal {

    private static final String RUTA_TEMA_OSCURO = "reproductor/estilos/tema-oscuro.css";
    private static final String RUTA_TEMA_CLARO = "reproductor/estilos/tema-claro.css";
    private static final String RUTA_FUENTE_REGULAR = "reproductor/fuentes/Inter-Regular.ttf";
    private static final String RUTA_FUENTE_BOLD = "reproductor/fuentes/Inter-Bold.ttf";

    private final Stage stage;
    private final Biblioteca biblioteca;
    private final ReproductorMusical reproductor;
    private final Scene escena;

    private final BarraLateral sidebar;
    private final VistaBiblioteca vistaBiblioteca;
    private final BarraReproduccion barraReproduccion;

    public VentanaPrincipal(Stage stage, Biblioteca biblioteca) {
        this.stage = stage;
        this.biblioteca = biblioteca;
        this.reproductor = new ReproductorMusical(biblioteca);

        cargarFuentes();

        barraReproduccion = new BarraReproduccion(biblioteca, reproductor, this::alCambiarEstadoReproduccion);

        vistaBiblioteca = new VistaBiblioteca(biblioteca, reproductor);
        vistaBiblioteca.establecerConsultaSiSuena(barraReproduccion::estaReproduciendoAhora);
        vistaBiblioteca.establecerConsultaCancionMostrada(barraReproduccion::obtenerCancionMostrada);
        vistaBiblioteca.alAgregar(this::agregarCancion);
        vistaBiblioteca.alEditar(this::editarCancion);
        vistaBiblioteca.alEliminar(this::eliminarCancion);
        vistaBiblioteca.alReproducirDirecto(barraReproduccion::reproducirDirectamente);

        sidebar = new BarraLateral();
        sidebar.alHacerClicBiblioteca(() -> vistaBiblioteca.mostrarSoloFavoritas(false));
        sidebar.alHacerClicFavoritas(() -> vistaBiblioteca.mostrarSoloFavoritas(true));
        sidebar.alHacerClicHistorial(() -> new DialogoHistorialEstadisticas(stage, reproductor).mostrar());
        sidebar.alCambiarModo(tipo -> {
            barraReproduccion.cambiarModo(tipo);
            vistaBiblioteca.refrescarVisual();
        });
        sidebar.alCambiarTema(this::alternarTema);

        BorderPane raiz = new BorderPane();
        raiz.setLeft(sidebar);
        raiz.setCenter(vistaBiblioteca);
        raiz.setBottom(barraReproduccion);

        escena = new Scene(raiz, 1240, 760);
        escena.getStylesheets().add(rutaCss(RUTA_TEMA_OSCURO));

        configurarAtajosTeclado();

        sidebar.marcarModoSeleccionado(TipoModo.ORDEN_LLEGADA);
        barraReproduccion.seleccionarModoInicial(TipoModo.ORDEN_LLEGADA);

        stage.setScene(escena);
        stage.setTitle("Reproductor Musical — Lenguajes y Compiladores");
        stage.setMinWidth(940);
        stage.setMinHeight(580);
    }

    private void cargarFuentes() {
        try {
            Font.loadFont(new File(RUTA_FUENTE_REGULAR).toURI().toString(), 13);
            Font.loadFont(new File(RUTA_FUENTE_BOLD).toURI().toString(), 13);
        } catch (Exception ex) {
        }
    }

    private String rutaCss(String ruta) {
        return new File(ruta).toURI().toString();
    }

    private void alCambiarEstadoReproduccion() {
        vistaBiblioteca.refrescarVisual();
    }

    private void agregarCancion() {
        DialogoCancion dialogo = new DialogoCancion(stage, "Agregar canción", null, biblioteca);
        dialogo.mostrarYEsperar();
        if (dialogo.fueConfirmado()) {
            biblioteca.agregarCancion(dialogo.construirCancion());
            vistaBiblioteca.refiltrar();
        }
    }

    private void editarCancion(Cancion seleccionada) {
        if (seleccionada == null) {
            mostrarAviso("Selecciona una canción de la lista primero (o haz clic derecho sobre ella).");
            return;
        }
        DialogoCancion dialogo = new DialogoCancion(stage, "Editar canción", seleccionada, biblioteca);
        dialogo.mostrarYEsperar();
        if (dialogo.fueConfirmado()) {
            biblioteca.editarCancion(seleccionada, dialogo.construirCancion());
            vistaBiblioteca.refiltrar();
            barraReproduccion.refrescar();
        }
    }

    private void eliminarCancion(Cancion seleccionada) {
        if (seleccionada == null) {
            mostrarAviso("Selecciona una canción de la lista primero (o haz clic derecho sobre ella).");
            return;
        }
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION,
                "¿Eliminar \"" + seleccionada.getNombre() + "\" de la biblioteca?", ButtonType.YES, ButtonType.NO);
        confirmacion.getDialogPane().getStylesheets().addAll(escena.getStylesheets());
        confirmacion.setHeaderText(null);
        confirmacion.showAndWait().filter(boton -> boton == ButtonType.YES).ifPresent(boton -> {
            biblioteca.eliminarCancion(seleccionada);
            vistaBiblioteca.refiltrar();
            barraReproduccion.refrescar();
        });
    }

    private void mostrarAviso(String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.INFORMATION, mensaje);
        alerta.getDialogPane().getStylesheets().addAll(escena.getStylesheets());
        alerta.setHeaderText(null);
        alerta.showAndWait();
    }

    private void alternarTema(boolean oscuro) {
        escena.getStylesheets().setAll(rutaCss(oscuro ? RUTA_TEMA_OSCURO : RUTA_TEMA_CLARO));
    }

    private void configurarAtajosTeclado() {
        escena.getAccelerators().put(
                new KeyCodeCombination(KeyCode.SPACE), barraReproduccion::alternarReproduccion);
        escena.getAccelerators().put(
                new KeyCodeCombination(KeyCode.RIGHT), barraReproduccion::siguiente);
        escena.getAccelerators().put(
                new KeyCodeCombination(KeyCode.LEFT), barraReproduccion::anterior);
        escena.getAccelerators().put(
                new KeyCodeCombination(KeyCode.DELETE),
                () -> eliminarCancion(vistaBiblioteca.obtenerCancionSeleccionada()));
        escena.getAccelerators().put(
                new KeyCodeCombination(KeyCode.F, KeyCombination.CONTROL_DOWN),
                vistaBiblioteca::enfocarBusqueda);
        escena.getAccelerators().put(
                new KeyCodeCombination(KeyCode.D, KeyCombination.CONTROL_DOWN),
                sidebar::alternarTemaDesdeAtajo);
    }

    public void liberarRecursos() {
        barraReproduccion.liberarRecursos();
    }
}
