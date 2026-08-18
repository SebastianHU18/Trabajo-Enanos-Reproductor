package estructuras;

import java.util.ArrayList;
import java.util.List;

/**
 * Lista doblemente enlazada circular genérica, construida con nodos propios
 * (sin usar java.util.LinkedList por dentro).
 *
 * Invariante que mantenemos SIEMPRE:
 *   - Si la lista está vacía: cabeza == null, tamano == 0.
 *   - Si tiene al menos un elemento: cabeza apunta a algún nodo, y siguiendo
 *     "siguiente" tamano veces desde cabeza se vuelve exactamente a cabeza.
 */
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

    /**
     * Inserta al final de la lista (justo antes de cabeza, ya que es circular).
     * Gracias al constructor de NodoDoble (que se autoapunta), el caso "lista
     * vacía" es trivial: el nuevo nodo YA es una lista circular válida de 1.
     */
    public void insertar(T dato) {
        NodoDoble<T> nuevo = new NodoDoble<>(dato);

        if (estaVacia()) {
            cabeza = nuevo;
        } else {
            // El "último" nodo de una lista circular es cabeza.anterior.
            NodoDoble<T> ultimo = cabeza.getAnterior();

            ultimo.setSiguiente(nuevo);
            nuevo.setAnterior(ultimo);
            nuevo.setSiguiente(cabeza);
            cabeza.setAnterior(nuevo);
        }
        tamano++;
    }

    /**
     * Busca y elimina la PRIMERA aparición de un dato (según equals).
     * Devuelve el nodo eliminado, o null si no se encontró.
     *
     * Detalle importante para quien use esta lista con un cursor externo
     * (como hace ModoAleatorio): a propósito NO limpiamos los punteros
     * siguiente/anterior del nodo eliminado antes de devolverlo. Así, quien
     * reciba el nodo todavía puede preguntar "¿quién era mi vecino?" para
     * reubicar su cursor, sin tener que volver a recorrer la lista.
     */
    public NodoDoble<T> eliminar(T dato) {
        if (estaVacia()) return null;

        NodoDoble<T> actual = cabeza;

        // Recorremos como máximo "tamano" pasos: así nunca damos más de una
        // vuelta completa, evitando el loop infinito típico de una lista circular.
        for (int i = 0; i < tamano; i++) {
            if (actual.getDato().equals(dato)) {
                if (tamano == 1) {
                    // Único nodo: la lista queda vacía.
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
        return null; // no se encontró
    }

    public NodoDoble<T> getCabeza() {
        return cabeza;
    }

    /**
     * Recorrido de EXACTAMENTE una vuelta (tamano pasos desde cabeza).
     * Como la lista es circular, si no contáramos los pasos, esto nunca
     * terminaría solo.
     */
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