package vista;

import controlador.Biblioteca;
import controlador.PersistenciaBiblioteca;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.stage.Stage;

public class Lanzador extends Application {

    private static final String RUTA_BIBLIOTECA = "datos/biblioteca.dat";

    private VentanaPrincipal ventana;
    private Biblioteca biblioteca;

    @Override
    public void start(Stage stagePrincipal) {
        try {
            biblioteca = PersistenciaBiblioteca.cargar(RUTA_BIBLIOTECA);
        } catch (Exception e) {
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
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
