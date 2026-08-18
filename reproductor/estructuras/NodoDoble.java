package estructuras;

public class NodoDoble<T> {

    private T dato;
    private NodoDoble<T> siguiente;
    private NodoDoble<T> anterior;

    public NodoDoble(T dato) {
        this.dato = dato;
        this.siguiente = this;
        this.anterior = this;
    }

    public T getDato() { return dato; }

    public NodoDoble<T> getSiguiente() { return siguiente; }
    void setSiguiente(NodoDoble<T> siguiente) { this.siguiente = siguiente; }

    public NodoDoble<T> getAnterior() { return anterior; }
    void setAnterior(NodoDoble<T> anterior) { this.anterior = anterior; }
}