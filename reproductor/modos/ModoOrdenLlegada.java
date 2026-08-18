package modos;

import estructuras.ColaSimple;
import modelo.Cancion;

import java.util.List;

public class ModoOrdenLlegada implements IModoReproduccion {

    private ColaSimple<Cancion> cola;

    private Cancion cancionActual;

    public ModoOrdenLlegada() {
        this.cola = new ColaSimple<>();
        this.cancionActual = null;
    }

    @Override
    public void agregarCancion(Cancion cancion) {
        cola.encolar(cancion);
    }

    @Override
    public boolean eliminarCancion(Cancion cancion) {
        ColaSimple<Cancion> colaReconstruida = new ColaSimple<>();
        boolean encontrada = false;

        while (!cola.estaVacia()) {
            Cancion actual = cola.decolar();
            if (!encontrada && actual.equals(cancion)) {
                encontrada = true;
            } else {
                colaReconstruida.encolar(actual);
            }
        }

        cola = colaReconstruida;
        return encontrada;
    }

    @Override
    public Cancion obtenerCancionActual() {
        if (cancionActual != null) {
            return cancionActual;
        }
        return cola.estaVacia() ? null : cola.frente();
    }

    @Override
    public Cancion siguiente() {
        if (cola.estaVacia()) {
            cancionActual = null;
            return null;
        }
        cancionActual = cola.decolar();
        return cancionActual;
    }

    @Override
    public List<Cancion> listarTodas() {
        return cola.listarSinModificar();
    }

    @Override
    public int cantidadCanciones() {
        return cola.tamano();
    }

    @Override
    public boolean estaVacio() {
        return cola.estaVacia();
    }
}
