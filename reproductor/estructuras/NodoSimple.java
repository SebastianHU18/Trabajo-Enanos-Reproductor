package estructuras;

/**
 * Nodo individual de una cola simple enlazada.
 *
 * Cada nodo guarda un dato genérico y una referencia al siguiente nodo
 * de la cola. Al ser una lista SIMPLEMENTE enlazada (a diferencia de la
 * lista doble de Tomás), un nodo no sabe quién es su anterior: solo
 * conoce "quién viene después de él". Eso es suficiente para una cola,
 * porque una cola FIFO solo necesita avanzar en un sentido (del frente
 * hacia el final).
 *
 * @param <T> tipo de dato que guarda el nodo (en este proyecto, Cancion).
 */
public class NodoSimple<T> {

    private T dato;
    private NodoSimple<T> siguiente;

    public NodoSimple(T dato) {
        this.dato = dato;
        this.siguiente = null;
    }

    public T getDato() {
        return dato;
    }

    public void setDato(T dato) {
        this.dato = dato;
    }

    public NodoSimple<T> getSiguiente() {
        return siguiente;
    }

    public void setSiguiente(NodoSimple<T> siguiente) {
        this.siguiente = siguiente;
    }
}
