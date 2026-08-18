package _respaldo_swing;

import javax.swing.JTable;
import javax.swing.table.JTableHeader;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;

public final class TemaVisual {

    private TemaVisual() {
    }

    public static final Color CLARO_FONDO_VENTANA = new Color(0xF2, 0xF2, 0xF2);
    public static final Color CLARO_FONDO_PANEL = Color.WHITE;
    public static final Color CLARO_TEXTO = new Color(0x20, 0x20, 0x20);

    public static final Color OSCURO_FONDO_VENTANA = new Color(0x1E, 0x1E, 0x1E);
    public static final Color OSCURO_FONDO_PANEL = new Color(0x2B, 0x2B, 0x2B);
    public static final Color OSCURO_TEXTO = new Color(0xE8, 0xE8, 0xE8);
    public static final Color OSCURO_GRILLA_TABLA = new Color(0x44, 0x44, 0x44);
    public static final Color CLARO_GRILLA_TABLA = new Color(0xDD, 0xDD, 0xDD);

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
