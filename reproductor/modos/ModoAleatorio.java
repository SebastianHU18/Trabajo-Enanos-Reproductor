package modos;

import estructuras.ListaCircularDoble;
import estructuras.NodoDoble;
import modelo.Cancion;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class ModoAleatorio implements INavegableBidireccional {

    private ListaCircularDoble<Cancion> lista;

    private NodoDoble<Cancion> cursor;

    public ModoAleatorio() {
        this.lista = new ListaCircularDoble<>();
        this.cursor = null;
    }

    @Override
    public void agregarCancion(Cancion cancion) {
        lista.insertar(cancion);
        if (cursor == null) {
            cursor = lista.getCabeza();
        }
    }

    public void cargarCancionesAleatoriamente(List<Cancion> directorio) {
        List<Cancion> copia = new ArrayList<>(directorio);

        Random random = new Random();
        for (int i = copia.size() - 1; i > 0; i--) {
            int j = random.nextInt(i + 1);
            Cancion temp = copia.get(i);
            copia.set(i, copia.get(j));
            copia.set(j, temp);
        }

        for (Cancion cancion : copia) {
            agregarCancion(cancion);
        }
    }

    @Override
    public boolean eliminarCancion(Cancion cancion) {
        boolean seEliminoAlguna = false;
        NodoDoble<Cancion> eliminado;

        while ((eliminado = lista.eliminar(cancion)) != null) {
            seEliminoAlguna = true;

            if (eliminado == cursor) {
                if (lista.estaVacia()) {
                    cursor = null;
                } else {
                    cursor = eliminado.getSiguiente();
                }
            }
        }
        return seEliminoAlguna;
    }

    @Override
    public Cancion obtenerCancionActual() {
        return (cursor == null) ? null : cursor.getDato();
    }

    @Override
    public Cancion siguiente() {
        if (cursor == null) return null;
        cursor = cursor.getSiguiente();
        return cursor.getDato();
    }

    @Override
    public Cancion anterior() {
        if (cursor == null) return null;
        cursor = cursor.getAnterior();
        return cursor.getDato();
    }

    @Override
    public List<Cancion> listarTodas() {
        return lista.listar();
    }

    @Override
    public int cantidadCanciones() {
        return lista.tamano();
    }

    @Override
    public boolean estaVacio() {
        return lista.estaVacia();
    }
}