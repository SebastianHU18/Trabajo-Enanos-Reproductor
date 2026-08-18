package vista;

import controlador.Biblioteca;
import controlador.PersistenciaBiblioteca;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.stage.Stage;

/**
 * Punto de entrada de la aplicación gráfica (JavaFX).
 *
 * Carga la Biblioteca guardada en datos/biblioteca.dat si existe (o
 * arranca con una vacía si es la primera vez), construye la ventana
 * principal, y guarda automáticamente al cerrar — mismo comportamiento
 * que tenía la versión Swing, sin ningún cambio en la lógica de
 * persistencia (PersistenciaBiblioteca no se tocó en esta migración).
 */
public class Lanzador extends Application {

    private static final String RUTA_BIBLIOTECA = "datos/biblioteca.dat";

    private VentanaPrincipal ventana;
    private Biblioteca biblioteca;

    @Override
    public void start(Stage stagePrincipal) {
        try {
            biblioteca = PersistenciaBiblioteca.cargar(RUTA_BIBLIOTECA);
        } catch (Exception e) {
            // Archivo corrupto o cualquier otro problema al leerlo: se
            // arranca con una biblioteca vacía en vez de impedir que la
            // aplicación abra.
            biblioteca = new Biblioteca();
        }

        ventana = new VentanaPrincipal(stagePrincipal, biblioteca);

        stagePrincipal.setOnCloseRequest(evento -> {
            guardarBibliotecaSilenciosamente();
            ventana.liberarRecursos();
            Platform.exit();
        });

        stagePrincipal.show();
    }

    private void guardarBibliotecaSilenciosamente() {
        try {
            new java.io.File("datos").mkdirs();
            PersistenciaBiblioteca.guardar(biblioteca, RUTA_BIBLIOTECA);
        } catch (Exception ignorado) {
            // No se pudo guardar automáticamente: no tiene sentido
            // bloquear el cierre de la aplicación por esto.
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
