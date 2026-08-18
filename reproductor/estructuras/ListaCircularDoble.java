package estructuras;

import java.util.ArrayList;
import java.util.List;

public class ListaCircularDoble<T> {

    private NodoDoble<T> cabeza;
    private int tamano;

    public ListaCircularDoble() {
        this.cabeza = null;
        this.tamano = 0;
    }

    public boolean estaVacia() {
        return tamano == 0;
    }

    public int tamano() {
        return tamano;
    }

    public void insertar(T dato) {
        NodoDoble<T> nuevo = new NodoDoble<>(dato);

        if (estaVacia()) {
            cabeza = nuevo;
        } else {
            NodoDoble<T> ultimo = cabeza.getAnterior();

            ultimo.setSiguiente(nuevo);
            nuevo.setAnterior(ultimo);
            nuevo.setSiguiente(cabeza);
            cabeza.setAnterior(nuevo);
        }
        tamano++;
    }

    public NodoDoble<T> eliminar(T dato) {
        if (estaVacia()) return null;

        NodoDoble<T> actual = cabeza;

        for (int i = 0; i < tamano; i++) {
            if (actual.getDato().equals(dato)) {
                if (tamano == 1) {
                    cabeza = null;
                } else {
                    NodoDoble<T> anterior = actual.getAnterior();
                    NodoDoble<T> siguiente = actual.getSiguiente();
                    anterior.setSiguiente(siguiente);
                    siguiente.setAnterior(anterior);

                    if (actual == cabeza) {
                        cabeza = siguiente;
                    }
                }
                tamano--;
                return actual;
            }
            actual = actual.getSiguiente();
        }
        return null;
    }

    public NodoDoble<T> getCabeza() {
        return cabeza;
    }

    public List<T> listar() {
        List<T> resultado = new ArrayList<>();
        if (!estaVacia()) {
            NodoDoble<T> actual = cabeza;
            for (int i = 0; i < tamano; i++) {
                resultado.add(actual.getDato());
                actual = actual.getSiguiente();
            }
        }
        return resultado;
    }
}