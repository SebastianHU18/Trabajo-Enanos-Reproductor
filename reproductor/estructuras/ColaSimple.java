package estructuras;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

public class ColaSimple<T> {

    private NodoSimple<T> frente;
    private NodoSimple<T> fin;
    private int tamano;

    public ColaSimple() {
        this.frente = null;
        this.fin = null;
        this.tamano = 0;
    }

    public void encolar(T elemento) {
        NodoSimple<T> nuevoNodo = new NodoSimple<>(elemento);
        if (estaVacia()) {
            frente = nuevoNodo;
            fin = nuevoNodo;
        } else {
            fin.setSiguiente(nuevoNodo);
            fin = nuevoNodo;
        }
        tamano++;
    }

    public T decolar() {
        if (estaVacia()) {
            throw new NoSuchElementException("No se puede decolar: la cola está vacía");
        }
        T dato = frente.getDato();
        frente = frente.getSiguiente();
        if (frente == null) {
            fin = null;
        }
        tamano--;
        return dato;
    }

    public T frente() {
        if (estaVacia()) {
            throw new NoSuchElementException("No se puede consultar el frente: la cola está vacía");
        }
        return frente.getDato();
    }

    public boolean estaVacia() {
        return frente == null;
    }

    public int tamano() {
        return tamano;
    }

    public List<T> listarSinModificar() {
        List<T> resultado = new ArrayList<>();
        NodoSimple<T> auxiliar = frente;
        while (auxiliar != null) {
            resultado.add(auxiliar.getDato());
            auxiliar = auxiliar.getSiguiente();
        }
        return resultado;
    }
}
