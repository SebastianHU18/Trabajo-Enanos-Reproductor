package _respaldo_swing;

import javax.swing.JTable;
import javax.swing.table.JTableHeader;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;

/**
 * Modo oscuro / modo claro para toda la interfaz.
 *
 * En vez de reemplazar el Look &amp; Feel completo de Swing (lo que
 * implicaría más código de configuración y menos control fino), se
 * aplican dos paletas de colores propias RECORRIENDO el árbol de
 * componentes de la ventana y pintando fondo/texto en cada uno. Es una
 * técnica simple, 100% Swing estándar (sin librerías externas), y fácil
 * de explicar en la sustentación: "se camina el árbol de componentes
 * como un árbol genérico y se repinta cada nodo".
 */
public final class TemaVisual {

    private TemaVisual() {
    }

    // Paleta clara (por defecto)
    public static final Color CLARO_FONDO_VENTANA = new Color(0xF2, 0xF2, 0xF2);
    public static final Color CLARO_FONDO_PANEL = Color.WHITE;
    public static final Color CLARO_TEXTO = new Color(0x20, 0x20, 0x20);

    // Paleta oscura
    public static final Color OSCURO_FONDO_VENTANA = new Color(0x1E, 0x1E, 0x1E);
    public static final Color OSCURO_FONDO_PANEL = new Color(0x2B, 0x2B, 0x2B);
    public static final Color OSCURO_TEXTO = new Color(0xE8, 0xE8, 0xE8);
    public static final Color OSCURO_GRILLA_TABLA = new Color(0x44, 0x44, 0x44);
    public static final Color CLARO_GRILLA_TABLA = new Color(0xDD, 0xDD, 0xDD);

    /**
     * Aplica recursivamente la paleta oscura o clara a un componente y a
     * todos sus hijos.
     *
     * Lógica: se pinta el componente actual, y si además es un
     * Container (tiene hijos, como cualquier JPanel/JFrame/JDialog), se
     * repite la misma operación en cada uno de sus hijos — es un
     * recorrido en profundidad (parecido a un recorrido de árbol), donde
     * cada componente Swing es un "nodo" con cero o más hijos.
     *
     * Caso especial: JTable necesita repintar también su cabecera
     * (JTableHeader) y el color de la grilla, que no son "hijos" en el
     * sentido de Container.getComponents(), así que se tratan aparte.
     */
    public static void aplicar(Component componente, boolean oscuro) {
        Color fondo = oscuro ? OSCURO_FONDO_PANEL : CLARO_FONDO_PANEL;
        Color texto = oscuro ? OSCURO_TEXTO : CLARO_TEXTO;

        componente.setBackground(fondo);
        componente.setForeground(texto);

        if (componente instanceof JTable) {
            JTable tabla = (JTable) componente;
            tabla.setGridColor(oscuro ? OSCURO_GRILLA_TABLA : CLARO_GRILLA_TABLA);
            tabla.setSelectionBackground(oscuro ? new Color(0x3A, 0x5A, 0x8A) : new Color(0xCC, 0xE0, 0xFF));
            tabla.setSelectionForeground(texto);
            JTableHeader encabezado = tabla.getTableHeader();
            if (encabezado != null) {
                encabezado.setBackground(oscuro ? OSCURO_FONDO_VENTANA : CLARO_FONDO_VENTANA);
                encabezado.setForeground(texto);
            }
        }

        if (componente instanceof Container) {
            for (Component hijo : ((Container) componente).getComponents()) {
                aplicar(hijo, oscuro);
            }
        }
    }
}
