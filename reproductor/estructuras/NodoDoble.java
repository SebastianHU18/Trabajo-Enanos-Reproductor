package estructuras;

/**
 * Nodo de una lista doblemente enlazada circular.
 *
 * Los atributos son privados y se exponen solo por getters: el nodo no debe
 * poder "romperse" desde afuera modificando sus enlaces directamente.
 * Los setters de siguiente/anterior son package-private (sin modificador)
 * a propósito: solo ListaCircularDoble, que vive en el mismo paquete, tiene
 * permiso de reconectar nodos. Nadie desde modos/ debería poder hacerlo.
 */
public class NodoDoble<T> {

    private T dato;
    private NodoDoble<T> siguiente;
    private NodoDoble<T> anterior;

    public NodoDoble(T dato) {
        this.dato = dato;
        // Al crearse, un nodo aislado se apunta a sí mismo. Esto es clave:
        // así, si es el único nodo de la lista, ya es "circular" por definición.
        this.siguiente = this;
        this.anterior = this;
    }

    public T getDato() { return dato; }

    public NodoDoble<T> getSiguiente() { return siguiente; }
    void setSiguiente(NodoDoble<T> siguiente) { this.siguiente = siguiente; }

    public NodoDoble<T> getAnterior() { return anterior; }
    void setAnterior(NodoDoble<T> anterior) { this.anterior = anterior; }
}