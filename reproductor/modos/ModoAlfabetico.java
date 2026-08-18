package modos;

import estructuras.ArbolBinarioBusqueda;
import modelo.Cancion;

import java.util.ArrayList;
import java.util.List;

public class ModoAlfabetico implements INavegableBidireccional {

    private final ArbolBinarioBusqueda<Cancion> arbol;
    private List<Cancion> ordenActual;
    private int posicionActual;

    public ModoAlfabetico() {

        this.arbol = new ArbolBinarioBusqueda<>();
        this.ordenActual = new ArrayList<>();
        this.posicionActual = 0;
    }

    @Override
    public void agregarCancion(Cancion cancion) {

        if (cancion == null) {
            throw new IllegalArgumentException(
                    "La canción no puede ser nula."
            );
        }

        arbol.insertar(cancion);

        actualizarOrden();

        if (posicionActual >= ordenActual.size()) {
            posicionActual = ordenActual.size() - 1;
        }

        if (posicionActual < 0) {
            posicionActual = 0;
        }
    }

    @Override
    public boolean eliminarCancion(Cancion cancion) {

        if (cancion == null) {
            return false;
        }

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

        if (ordenActual.isEmpty()) {
            posicionActual = 0;
            return true;
        }

        if (seEliminaLaActual
                && posicionActual >= ordenActual.size()) {

            posicionActual =
                    ordenActual.size() - 1;
        }

        if (posicionActual >= ordenActual.size()) {

            posicionActual =
                    ordenActual.size() - 1;
        }

        return true;
    }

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

    @Override
    public List<Cancion> listarTodas() {

        return new ArrayList<>(ordenActual);
    }

    @Override
    public int cantidadCanciones() {

        return arbol.tamano();
    }

    @Override
    public boolean estaVacio() {

        return arbol.estaVacio();
    }

    private void actualizarOrden() {

        ordenActual =
                arbol.recorridoInorden();
    }
}