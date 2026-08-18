package _respaldo_swing;

import controlador.Biblioteca;
import controlador.PersistenciaBiblioteca;

import javax.swing.SwingUtilities;

public class Lanzador {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Biblioteca biblioteca;
            try {
                biblioteca = PersistenciaBiblioteca.cargar(VentanaPrincipal.RUTA_BIBLIOTECA);
            } catch (Exception e) {
                biblioteca = new Biblioteca();
            }
            VentanaPrincipal ventana = new VentanaPrincipal(biblioteca);
            ventana.setVisible(true);
        });
    }
}
