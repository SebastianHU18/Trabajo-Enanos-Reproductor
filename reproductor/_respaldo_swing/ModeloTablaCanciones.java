package _respaldo_swing;

import controlador.Biblioteca;
import modelo.Cancion;

import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;

public class ModeloTablaCanciones extends AbstractTableModel {

    private static final String[] COLUMNAS = {
            "★", "Nombre", "Artista", "Álbum", "Duración", "Género", "Año", "Calificación"
    };

    private final Biblioteca biblioteca;
    private List<Cancion> canciones;

    public ModeloTablaCanciones(Biblioteca biblioteca) {
        this.biblioteca = biblioteca;
        this.canciones = new ArrayList<>(biblioteca.listarTodas());
    }

    public void actualizar(List<Cancion> nuevaLista) {
        this.canciones = new ArrayList<>(nuevaLista);
        fireTableDataChanged();
    }

    public Cancion obtenerCancion(int filaDelModelo) {
        return canciones.get(filaDelModelo);
    }

    @Override
    public int getRowCount() {
        return canciones.size();
    }

    @Override
    public int getColumnCount() {
        return COLUMNAS.length;
    }

    @Override
    public String getColumnName(int columna) {
        return COLUMNAS[columna];
    }

    @Override
    public Class<?> getColumnClass(int columna) {
        return columna == 0 ? Boolean.class : String.class;
    }

    @Override
    public boolean isCellEditable(int fila, int columna) {
        return columna == 0;
    }

    @Override
    public Object getValueAt(int fila, int columna) {
        Cancion c = canciones.get(fila);
        switch (columna) {
            case 0: return biblioteca.esFavorita(c);
            case 1: return c.getNombre();
            case 2: return c.getArtista();
            case 3: return c.getAlbum();
            case 4: return c.getDuracionFormateada();
            case 5: return c.getGenero();
            case 6: return String.valueOf(c.getAnioLanzamiento());
            case 7: return c.getCalificacion() + "/100";
            default: return "";
        }
    }

    @Override
    public void setValueAt(Object valor, int fila, int columna) {
        if (columna != 0) {
            return;
        }
        Cancion c = canciones.get(fila);
        boolean marcar = Boolean.TRUE.equals(valor);
        if (marcar) {
            biblioteca.marcarFavorita(c);
        } else {
            biblioteca.desmarcarFavorita(c);
        }
        fireTableCellUpdated(fila, columna);
    }
}
