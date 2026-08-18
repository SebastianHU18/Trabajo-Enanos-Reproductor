package estructuras;

import java.util.ArrayList;
import java.util.List;

/**
 * Implementación genérica de un Árbol Binario de Búsqueda (ABB).
 *
 * Los elementos almacenados deben implementar Comparable
 * para poder determinar su posición dentro del árbol.
 *
 * El árbol NO es auto-balanceado.
 *
 * Por esta razón:
 *
 * - En promedio, insertar, buscar y eliminar son O(log n).
 * - En el peor caso, insertar, buscar y eliminar son O(n).
 * - El recorrido inorden siempre es O(n).
 *
 * El peor caso ocurre cuando el árbol queda muy desbalanceado,
 * por ejemplo al insertar elementos que ya vienen ordenados.
 *
 * @param <T> tipo de elemento almacenado en el árbol.
 *            Debe implementar Comparable.
 */
public class ArbolBinarioBusqueda<T extends Comparable<T>> {

    private NodoArbol<T> raiz;
    private int tamano;

    /**
     * Crea un Árbol Binario de Búsqueda vacío.
     *
     * Complejidad temporal: O(1)
     */
    public ArbolBinarioBusqueda() {
        this.raiz = null;
        this.tamano = 0;
    }

    /**
     * Indica si el árbol está vacío.
     *
     * Complejidad temporal: O(1)
     *
     * @return true si el árbol está vacío
     */
    public boolean estaVacio() {
        return raiz == null;
    }

    /**
     * Devuelve la cantidad de elementos almacenados.
     *
     * Complejidad temporal: O(1)
     *
     * @return cantidad de elementos
     */
    public int tamano() {
        return tamano;
    }

    /**
     * Inserta un elemento en el Árbol Binario de Búsqueda.
     *
     * Complejidad promedio: O(log n)
     * Peor caso: O(n)
     *
     * @param elemento elemento que se desea insertar
     */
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

    /**
     * Método auxiliar recursivo para insertar un elemento.
     *
     * Si el elemento es menor que el nodo actual,
     * continúa por el subárbol izquierdo.
     *
     * Si es mayor o igual,
     * continúa por el subárbol derecho.
     *
     * Complejidad: O(h)
     *
     * donde h es la altura del árbol.
     *
     * En promedio:
     * h ≈ log n
     *
     * En el peor caso:
     * h = n
     */
    private NodoArbol<T> insertarRecursivo(
            NodoArbol<T> nodo,
            T elemento) {

        /*
         * Si llegamos a una posición vacía,
         * aquí debe crearse el nuevo nodo.
         */
        if (nodo == null) {
            return new NodoArbol<>(elemento);
        }

        /*
         * Menor que el nodo actual:
         * avanzamos por la izquierda.
         */
        if (elemento.compareTo(nodo.getValor()) < 0) {

            nodo.setIzquierdo(
                    insertarRecursivo(
                            nodo.getIzquierdo(),
                            elemento
                    )
            );

        } else {

            /*
             * Mayor o igual:
             * avanzamos por la derecha.
             */
            nodo.setDerecho(
                    insertarRecursivo(
                            nodo.getDerecho(),
                            elemento
                    )
            );
        }

        return nodo;
    }

    /**
     * Busca un elemento dentro del árbol.
     *
     * Complejidad promedio: O(log n)
     * Peor caso: O(n)
     *
     * @param elemento elemento que se desea buscar
     * @return true si existe, false si no existe
     */
    public boolean buscar(T elemento) {

        if (elemento == null) {
            return false;
        }

        return buscarRecursivo(
                raiz,
                elemento
        );
    }

    /**
     * Método auxiliar recursivo para realizar la búsqueda.
     *
     * Utiliza compareTo() para decidir si debe continuar
     * por el subárbol izquierdo o derecho.
     *
     * Complejidad: O(h)
     */
    private boolean buscarRecursivo(
            NodoArbol<T> nodo,
            T elemento) {

        /*
         * Si llegamos a null,
         * el elemento no existe.
         */
        if (nodo == null) {
            return false;
        }

        int comparacion =
                elemento.compareTo(
                        nodo.getValor()
                );

        /*
         * compareTo() == 0:
         * encontramos el elemento.
         */
        if (comparacion == 0) {
            return true;
        }

        /*
         * El elemento buscado es menor:
         * continuamos por la izquierda.
         */
        if (comparacion < 0) {

            return buscarRecursivo(
                    nodo.getIzquierdo(),
                    elemento
            );
        }

        /*
         * El elemento buscado es mayor:
         * continuamos por la derecha.
         */
        return buscarRecursivo(
                nodo.getDerecho(),
                elemento
        );
    }

    /**
     * Elimina un elemento del Árbol Binario de Búsqueda.
     *
     * Implementa los tres casos clásicos:
     *
     * 1. Nodo sin hijos.
     * 2. Nodo con un solo hijo.
     * 3. Nodo con dos hijos.
     *
     * Complejidad promedio: O(log n)
     * Peor caso: O(n)
     *
     * @param elemento elemento que se desea eliminar
     * @return true si fue eliminado, false si no existía
     */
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

    /**
     * Método auxiliar recursivo encargado
     * de eliminar el elemento.
     *
     * Complejidad: O(h)
     */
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

        /*
         * El elemento es menor:
         * continuamos por la izquierda.
         */
        if (comparacion < 0) {

            nodo.setIzquierdo(
                    eliminarRecursivo(
                            nodo.getIzquierdo(),
                            elemento
                    )
            );

            /*
             * El elemento es mayor:
             * continuamos por la derecha.
             */
        } else if (comparacion > 0) {

            nodo.setDerecho(
                    eliminarRecursivo(
                            nodo.getDerecho(),
                            elemento
                    )
            );

            /*
             * Encontramos el nodo que queremos eliminar.
             */
        } else {

            /*
             * CASO 1:
             *
             * Nodo sin hijos.
             *
             * Simplemente se elimina devolviendo null.
             */
            if (nodo.getIzquierdo() == null
                    && nodo.getDerecho() == null) {

                return null;
            }

            /*
             * CASO 2:
             *
             * El nodo solamente tiene hijo derecho.
             *
             * El hijo derecho ocupa su posición.
             */
            if (nodo.getIzquierdo() == null) {

                return nodo.getDerecho();
            }

            /*
             * CASO 2:
             *
             * El nodo solamente tiene hijo izquierdo.
             *
             * El hijo izquierdo ocupa su posición.
             */
            if (nodo.getDerecho() == null) {

                return nodo.getIzquierdo();
            }

            /*
             * CASO 3:
             *
             * El nodo tiene DOS hijos.
             *
             * Buscamos el sucesor inorden:
             * el elemento más pequeño del subárbol derecho.
             */
            NodoArbol<T> sucesor =
                    encontrarMinimo(
                            nodo.getDerecho()
                    );

            /*
             * El valor del sucesor reemplaza
             * al nodo que queremos eliminar.
             */
            nodo.setValor(
                    sucesor.getValor()
            );

            /*
             * Finalmente eliminamos el sucesor
             * de su ubicación original.
             */
            nodo.setDerecho(
                    eliminarRecursivo(
                            nodo.getDerecho(),
                            sucesor.getValor()
                    )
            );
        }

        return nodo;
    }

    /**
     * Encuentra el elemento mínimo de un subárbol.
     *
     * En un Árbol Binario de Búsqueda,
     * el elemento mínimo siempre se encuentra
     * avanzando todo lo posible hacia la izquierda.
     *
     * Complejidad: O(h)
     */
    private NodoArbol<T> encontrarMinimo(
            NodoArbol<T> nodo) {

        NodoArbol<T> actual = nodo;

        while (actual.getIzquierdo() != null) {

            actual =
                    actual.getIzquierdo();
        }

        return actual;
    }

    /**
     * Devuelve todos los elementos del árbol
     * siguiendo un recorrido inorden.
     *
     * Orden del recorrido:
     *
     * izquierda -> nodo -> derecha
     *
     * En un Árbol Binario de Búsqueda,
     * este recorrido devuelve los elementos ordenados.
     *
     * Complejidad temporal: O(n)
     *
     * porque se visita exactamente una vez
     * cada nodo del árbol.
     *
     * @return lista con los elementos ordenados
     */
    public List<T> recorridoInorden() {

        List<T> elementos =
                new ArrayList<>();

        recorridoInordenRecursivo(
                raiz,
                elementos
        );

        return elementos;
    }

    /**
     * Método auxiliar recursivo para realizar
     * el recorrido inorden.
     *
     * Complejidad temporal: O(n)
     */
    private void recorridoInordenRecursivo(
            NodoArbol<T> nodo,
            List<T> elementos) {

        if (nodo != null) {

            /*
             * 1. Recorrer subárbol izquierdo.
             */
            recorridoInordenRecursivo(
                    nodo.getIzquierdo(),
                    elementos
            );

            /*
             * 2. Visitar nodo actual.
             */
            elementos.add(
                    nodo.getValor()
            );

            /*
             * 3. Recorrer subárbol derecho.
             */
            recorridoInordenRecursivo(
                    nodo.getDerecho(),
                    elementos
            );
        }
    }
}