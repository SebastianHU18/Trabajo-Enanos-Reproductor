package estructuras;

import java.util.ArrayList;
import java.util.List;

public class ArbolBinarioBusqueda<T extends Comparable<T>> {

    private NodoArbol<T> raiz;
    private int tamano;

    public ArbolBinarioBusqueda() {
        this.raiz = null;
        this.tamano = 0;
    }

    public boolean estaVacio() {
        return raiz == null;
    }

    public int tamano() {
        return tamano;
    }

    public void insertar(T elemento) {

        if (elemento == null) {
            throw new IllegalArgumentException(
                    "No se puede insertar un elemento nulo."
            );
        }

        raiz = insertarRecursivo(
                raiz,
                elemento
        );

        tamano++;
    }

    private NodoArbol<T> insertarRecursivo(
            NodoArbol<T> nodo,
            T elemento) {

        if (nodo == null) {
            return new NodoArbol<>(elemento);
        }

        if (elemento.compareTo(nodo.getValor()) < 0) {

            nodo.setIzquierdo(
                    insertarRecursivo(
                            nodo.getIzquierdo(),
                            elemento
                    )
            );

        } else {

            nodo.setDerecho(
                    insertarRecursivo(
                            nodo.getDerecho(),
                            elemento
                    )
            );
        }

        return nodo;
    }

    public boolean buscar(T elemento) {

        if (elemento == null) {
            return false;
        }

        return buscarRecursivo(
                raiz,
                elemento
        );
    }

    private boolean buscarRecursivo(
            NodoArbol<T> nodo,
            T elemento) {

        if (nodo == null) {
            return false;
        }

        int comparacion =
                elemento.compareTo(
                        nodo.getValor()
                );

        if (comparacion == 0) {
            return true;
        }

        if (comparacion < 0) {

            return buscarRecursivo(
                    nodo.getIzquierdo(),
                    elemento
            );
        }

        return buscarRecursivo(
                nodo.getDerecho(),
                elemento
        );
    }

    public boolean eliminar(T elemento) {

        if (elemento == null
                || !buscar(elemento)) {

            return false;
        }

        raiz = eliminarRecursivo(
                raiz,
                elemento
        );

        tamano--;

        return true;
    }

    private NodoArbol<T> eliminarRecursivo(
            NodoArbol<T> nodo,
            T elemento) {

        if (nodo == null) {
            return null;
        }

        int comparacion =
                elemento.compareTo(
                        nodo.getValor()
                );

        if (comparacion < 0) {

            nodo.setIzquierdo(
                    eliminarRecursivo(
                            nodo.getIzquierdo(),
                            elemento
                    )
            );

        } else if (comparacion > 0) {

            nodo.setDerecho(
                    eliminarRecursivo(
                            nodo.getDerecho(),
                            elemento
                    )
            );

        } else {

            if (nodo.getIzquierdo() == null
                    && nodo.getDerecho() == null) {

                return null;
            }

            if (nodo.getIzquierdo() == null) {

                return nodo.getDerecho();
            }

            if (nodo.getDerecho() == null) {

                return nodo.getIzquierdo();
            }

            NodoArbol<T> sucesor =
                    encontrarMinimo(
                            nodo.getDerecho()
                    );

            nodo.setValor(
                    sucesor.getValor()
            );

            nodo.setDerecho(
                    eliminarRecursivo(
                            nodo.getDerecho(),
                            sucesor.getValor()
                    )
            );
        }

        return nodo;
    }

    private NodoArbol<T> encontrarMinimo(
            NodoArbol<T> nodo) {

        NodoArbol<T> actual = nodo;

        while (actual.getIzquierdo() != null) {

            actual =
                    actual.getIzquierdo();
        }

        return actual;
    }

    public List<T> recorridoInorden() {

        List<T> elementos =
                new ArrayList<>();

        recorridoInordenRecursivo(
                raiz,
                elementos
        );

        return elementos;
    }

    private void recorridoInordenRecursivo(
            NodoArbol<T> nodo,
            List<T> elementos) {

        if (nodo != null) {

            recorridoInordenRecursivo(
                    nodo.getIzquierdo(),
                    elementos
            );

            elementos.add(
                    nodo.getValor()
            );

            recorridoInordenRecursivo(
                    nodo.getDerecho(),
                    elementos
            );
        }
    }
}