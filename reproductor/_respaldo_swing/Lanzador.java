package _respaldo_swing;

import controlador.Biblioteca;
import controlador.PersistenciaBiblioteca;

import javax.swing.SwingUtilities;

/**
 * Punto de entrada de la aplicación gráfica.
 *
 * Carga la Biblioteca guardada en datos/biblioteca.dat si existe (o
 * arranca con una vacía si es la primera vez — mismo comportamiento que
 * PersistenciaBiblioteca.cargar() ya garantiza), y construye la ventana
 * principal en el hilo de eventos de Swing (Event Dispatch Thread), como
 * corresponde para cualquier aplicación Swing: toda construcción y
 * modificación de componentes debe ocurrir en ese hilo, no en el hilo
 * main() directamente.
 */
public class Lanzador {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Biblioteca biblioteca;
            try {
                biblioteca = PersistenciaBiblioteca.cargar(VentanaPrincipal.RUTA_BIBLIOTECA);
            } catch (Exception e) {
                // Si el archivo está corrupto o hay cualquier otro
                // problema al leerlo, se arranca con una biblioteca vacía
                // en vez de impedir que la aplicación abra.
                biblioteca = new Biblioteca();
            }
            VentanaPrincipal ventana = new VentanaPrincipal(biblioteca);
            ventana.setVisible(true);
        });
    }
}
