package estructuras;

/**
 * Representa un nodo de un Árbol Binario de Búsqueda.
 *
 * Cada nodo almacena un valor y puede tener
 * un hijo izquierdo y un hijo derecho.
 *
 * @param <T> tipo de dato almacenado en el nodo
 */
public class NodoArbol<T> {

    private T valor;
    private NodoArbol<T> izquierdo;
    private NodoArbol<T> derecho;

    public NodoArbol(T valor) {
        this.valor = valor;
        this.izquierdo = null;
        this.derecho = null;
    }

    public T getValor() {
        return valor;
    }

    public void setValor(T valor) {
        this.valor = valor;
    }

    public NodoArbol<T> getIzquierdo() {
        return izquierdo;
    }

    public void setIzquierdo(NodoArbol<T> izquierdo) {
        this.izquierdo = izquierdo;
    }

    public NodoArbol<T> getDerecho() {
        return derecho;
    }

    public void setDerecho(NodoArbol<T> derecho) {
        this.derecho = derecho;
    }
}