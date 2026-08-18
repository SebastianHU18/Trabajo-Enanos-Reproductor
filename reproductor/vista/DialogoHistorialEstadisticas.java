package vista;

import controlador.ReproductorMusical;
import modelo.Cancion;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.util.List;
import java.util.Map;

/**
 * Diálogo con dos pestañas: Historial de reproducción (bonificación:
 * Historial con Pila) y Estadísticas de reproducción (bonificación:
 * Estadísticas). Es una "foto" del momento en que se abre — para
 * refrescar, se cierra y se vuelve a abrir desde el sidebar.
 */
public class DialogoHistorialEstadisticas {

    private final Stage escenario;

    public DialogoHistorialEstadisticas(Stage propietario, ReproductorMusical reproductor) {
        escenario = new Stage();
        escenario.initOwner(propietario);
        escenario.initModality(Modality.APPLICATION_MODAL);
        escenario.setTitle("Historial y estadísticas");

        TabPane pestanas = new TabPane();
        pestanas.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        pestanas.getTabs().add(construirPestanaHistorial(reproductor));
        pestanas.getTabs().add(construirPestanaEstadisticas(reproductor));
        VBox.setVgrow(pestanas, Priority.ALWAYS);

        Button botonCerrar = new Button("Cerrar");
        botonCerrar.getStyleClass().add("btn-secondary");
        botonCerrar.setOnAction(e -> escenario.close());
        HBox filaBotones = new HBox(botonCerrar);
        filaBotones.setAlignment(Pos.CENTER_RIGHT);
        filaBotones.setPadding(new Insets(10, 16, 16, 16));

        VBox raiz = new VBox(pestanas, filaBotones);
        raiz.getStyleClass().add("dialog-root");
        raiz.setPadding(Insets.EMPTY);
        raiz.setPrefSize(440, 460);

        Scene escena = new Scene(raiz);
        escena.getStylesheets().addAll(propietario.getScene().getStylesheets());
        escenario.setScene(escena);
    }

    private Tab construirPestanaHistorial(ReproductorMusical reproductor) {
        List<Cancion> historial = reproductor.obtenerHistorial();
        ListView<String> lista = new ListView<>();
        if (historial.isEmpty()) {
            lista.getItems().add("(todavía no se ha reproducido ninguna canción)");
        } else {
            for (Cancion c : historial) {
                lista.getItems().add(c.toString());
            }
        }

        Label encabezado = new Label("Del más reciente al más antiguo:");
        encabezado.getStyleClass().add("text-secondary");

        VBox contenido = new VBox(8, encabezado, lista);
        contenido.setPadding(new Insets(14));
        VBox.setVgrow(lista, Priority.ALWAYS);

        return new Tab("Historial (" + reproductor.cantidadReproducciones() + ")", contenido);
    }

    private Tab construirPestanaEstadisticas(ReproductorMusical reproductor) {
        Map<Cancion, Integer> estadisticas = reproductor.obtenerEstadisticas();
        ListView<String> lista = new ListView<>();
        for (Map.Entry<Cancion, Integer> entrada : estadisticas.entrySet()) {
            String veces = entrada.getValue() == 1 ? " vez" : " veces";
            lista.getItems().add(entrada.getKey() + "  —  " + entrada.getValue() + veces);
        }
        if (lista.getItems().isEmpty()) {
            lista.getItems().add("(sin reproducciones registradas todavía)");
        }

        Cancion masReproducida = reproductor.cancionMasReproducida();
        Label etiquetaMasReproducida = new Label(masReproducida == null
                ? "Aún no hay una canción más reproducida."
                : "⭐ Más reproducida: " + masReproducida);
        etiquetaMasReproducida.getStyleClass().add("heading-medium");
        etiquetaMasReproducida.setWrapText(true);

        VBox contenido = new VBox(10, etiquetaMasReproducida, lista);
        contenido.setPadding(new Insets(14));
        VBox.setVgrow(lista, Priority.ALWAYS);

        return new Tab("Estadísticas", contenido);
    }

    public void mostrar() {
        escenario.show();
    }
}
