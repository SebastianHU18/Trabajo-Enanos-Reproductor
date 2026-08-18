package modos;

import estructuras.ArbolBinarioBusqueda;
import modelo.Cancion;

import java.util.ArrayList;
import java.util.List;

/**
 * Modo de reproducción alfabético.
 *
 * Las canciones se almacenan en un Árbol Binario de Búsqueda
 * y la navegación se realiza sobre el resultado de su recorrido inorden.
 *
 * Este modo permite avanzar y retroceder, pero NO es circular.
 */
public class ModoAlfabetico implements INavegableBidireccional {

    private final ArbolBinarioBusqueda<Cancion> arbol;
    private List<Cancion> ordenActual;
    private int posicionActual;

    /**
     * Constructor del modo alfabético.
     */
    public ModoAlfabetico() {

        this.arbol = new ArbolBinarioBusqueda<>();
        this.ordenActual = new ArrayList<>();
        this.posicionActual = 0;
    }

    /**
     * Agrega una canción al Árbol Binario de Búsqueda
     * y recalcula el recorrido inorden.
     */
    @Override
    public void agregarCancion(Cancion cancion) {

        if (cancion == null) {
            throw new IllegalArgumentException(
                    "La canción no puede ser nula."
            );
        }

        arbol.insertar(cancion);

        actualizarOrden();

        /*
         * Si por alguna razón la posición queda fuera
         * del nuevo recorrido, la ajustamos.
         */
        if (posicionActual >= ordenActual.size()) {
            posicionActual = ordenActual.size() - 1;
        }

        if (posicionActual < 0) {
            posicionActual = 0;
        }
    }

    /**
     * Elimina una canción del árbol y recalcula
     * el recorrido inorden.
     */
    @Override
    public boolean eliminarCancion(Cancion cancion) {

        if (cancion == null) {
            return false;
        }

        /*
         * Guardamos la canción actual antes de eliminar
         * para saber si estamos borrando justamente
         * la canción donde está el cursor.
         */
        Cancion actualAntesDeEliminar =
                obtenerCancionActual();

        boolean seEliminaLaActual =
                actualAntesDeEliminar != null
                        && actualAntesDeEliminar.equals(cancion);

        boolean eliminada =
                arbol.eliminar(cancion);

        if (!eliminada) {
            return false;
        }

        actualizarOrden();

        /*
         * Si ya no quedan canciones,
         * obtenerCancionActual() devolverá null.
         */
        if (ordenActual.isEmpty()) {
            posicionActual = 0;
            return true;
        }

        /*
         * Si eliminamos la canción actual, intentamos
         * permanecer en la misma posición.
         *
         * Si esa posición ya no existe porque eliminamos
         * la última canción, retrocedemos una posición.
         */
        if (seEliminaLaActual
                && posicionActual >= ordenActual.size()) {

            posicionActual =
                    ordenActual.size() - 1;
        }

        /*
         * Protección adicional para evitar
         * que el índice quede fuera de rango.
         */
        if (posicionActual >= ordenActual.size()) {

            posicionActual =
                    ordenActual.size() - 1;
        }

        return true;
    }

    /**
     * Devuelve la canción que se encuentra
     * actualmente seleccionada.
     */
    @Override
    public Cancion obtenerCancionActual() {

        if (ordenActual.isEmpty()) {
            return null;
        }

        if (posicionActual < 0
                || posicionActual >= ordenActual.size()) {

            return null;
        }

        return ordenActual.get(posicionActual);
    }

    /**
     * Avanza una posición dentro del recorrido inorden.
     *
     * Si ya estamos en la última canción,
     * permanecemos en ella.
     */
    @Override
    public Cancion siguiente() {

        if (ordenActual.isEmpty()) {
            return null;
        }

        if (posicionActual
                < ordenActual.size() - 1) {

            posicionActual++;
        }

        return obtenerCancionActual();
    }

    /**
     * Retrocede una posición dentro del recorrido inorden.
     *
     * Si ya estamos en la primera canción,
     * permanecemos en ella.
     */
    @Override
    public Cancion anterior() {

        if (ordenActual.isEmpty()) {
            return null;
        }

        if (posicionActual > 0) {

            posicionActual--;
        }

        return obtenerCancionActual();
    }

    /**
     * Devuelve las canciones respetando
     * el recorrido inorden del árbol.
     */
    @Override
    public List<Cancion> listarTodas() {

        return new ArrayList<>(ordenActual);
    }

    /**
     * Devuelve la cantidad de canciones almacenadas.
     */
    @Override
    public int cantidadCanciones() {

        return arbol.tamano();
    }

    /**
     * Indica si el árbol está vacío.
     */
    @Override
    public boolean estaVacio() {

        return arbol.estaVacio();
    }

    /**
     * Recalcula el orden alfabético mediante
     * un nuevo recorrido inorden del ABB.
     */
    private void actualizarOrden() {

        ordenActual =
                arbol.recorridoInorden();
    }
}