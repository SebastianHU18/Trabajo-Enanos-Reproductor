package estructuras;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

public class Pila<T> {

    private NodoSimple<T> tope;
    private int tamano;

    public Pila() {
        this.tope = null;
        this.tamano = 0;
    }

    public void apilar(T elemento) {
        NodoSimple<T> nuevoNodo = new NodoSimple<>(elemento);
        nuevoNodo.setSiguiente(tope);
        tope = nuevoNodo;
        tamano++;
    }

    public T desapilar() {
        if (estaVacia()) {
            throw new NoSuchElementException("No se puede desapilar: la pila está vacía");
        }
        T dato = tope.getDato();
        tope = tope.getSiguiente();
        tamano--;
        return dato;
    }

    public T verTope() {
        if (estaVacia()) {
            throw new NoSuchElementException("No se puede consultar el tope: la pila está vacía");
        }
        return tope.getDato();
    }

    public boolean estaVacia() {
        return tope == null;
    }

    public int tamano() {
        return tamano;
    }

    public List<T> listarSinModificar() {
        List<T> resultado = new ArrayList<>();
        NodoSimple<T> auxiliar = tope;
        while (auxiliar != null) {
            resultado.add(auxiliar.getDato());
            auxiliar = auxiliar.getSiguiente();
        }
        return resultado;
    }
}
