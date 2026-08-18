package _respaldo_swing;

import controlador.ReproductorMusical;
import modelo.Cancion;

import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.util.List;
import java.util.Map;

/**
 * Diálogo con dos pestañas: Historial de reproducción (bonificación:
 * Historial de reproducción, usando la Pila del Bloque A) y Estadísticas
 * de reproducción (bonificación: Estadísticas de reproducción).
 *
 * Es una "foto" del momento en que se abre: no se actualiza en vivo
 * mientras está abierto (para eso, se cierra y se vuelve a abrir desde
 * el menú "Ver"). Mantenerlo así de simple evita tener que sincronizar
 * un JList/JTable en vivo con cada siguiente()/anterior() del reproductor.
 */
public class DialogoHistorialEstadisticas extends JDialog {

    public DialogoHistorialEstadisticas(Frame propietario, ReproductorMusical reproductor) {
        super(propietario, "Historial y estadísticas", true);

        JTabbedPane pestanas = new JTabbedPane();
        pestanas.addTab("Historial (" + reproductor.cantidadReproducciones() + ")", construirPanelHistorial(reproductor));
        pestanas.addTab("Estadísticas", construirPanelEstadisticas(reproductor));

        setLayout(new BorderLayout());
        add(pestanas, BorderLayout.CENTER);

        JButton botonCerrar = new JButton("Cerrar");
        botonCerrar.addActionListener(e -> dispose());
        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        panelBotones.add(botonCerrar);
        add(panelBotones, BorderLayout.SOUTH);

        setSize(420, 420);
        setLocationRelativeTo(propietario);
    }

    private JComponent construirPanelHistorial(ReproductorMusical reproductor) {
        List<Cancion> historial = reproductor.obtenerHistorial();
        DefaultListModel<String> modelo = new DefaultListModel<>();
        if (historial.isEmpty()) {
            modelo.addElement("(todavía no se ha reproducido ninguna canción)");
        } else {
            for (Cancion c : historial) {
                modelo.addElement(c.toString());
            }
        }
        JList<String> lista = new JList<>(modelo);
        JLabel encabezado = new JLabel("Del más reciente al más antiguo:");
        encabezado.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));

        JPanel panel = new JPanel(new BorderLayout());
        panel.add(encabezado, BorderLayout.NORTH);
        panel.add(new JScrollPane(lista), BorderLayout.CENTER);
        return panel;
    }

    private JComponent construirPanelEstadisticas(ReproductorMusical reproductor) {
        Map<Cancion, Integer> estadisticas = reproductor.obtenerEstadisticas();
        String[] columnas = {"Canción", "Veces reproducida"};
        Object[][] filas = new Object[estadisticas.size()][2];
        int i = 0;
        for (Map.Entry<Cancion, Integer> entrada : estadisticas.entrySet()) {
            filas[i][0] = entrada.getKey().toString();
            filas[i][1] = entrada.getValue();
            i++;
        }
        JTable tabla = new JTable(filas, columnas);
        tabla.setEnabled(false); // de solo lectura

        JPanel panel = new JPanel(new BorderLayout());
        panel.add(new JScrollPane(tabla), BorderLayout.CENTER);

        Cancion masReproducida = reproductor.cancionMasReproducida();
        JLabel etiqueta = new JLabel(masReproducida == null
                ? "Aún no hay una canción más reproducida."
                : "Más reproducida: " + masReproducida);
        etiqueta.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));
        panel.add(etiqueta, BorderLayout.SOUTH);
        return panel;
    }
}
