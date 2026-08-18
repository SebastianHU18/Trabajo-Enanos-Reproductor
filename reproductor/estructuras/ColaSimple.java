package estructuras;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

/**
 * Cola genérica FIFO (First In, First Out) construida desde cero con
 * nodos enlazados a mano. No usa java.util.Queue ni java.util.LinkedList
 * por dentro: la única estructura auxiliar propia de Java es el
 * ArrayList que devuelve listarSinModificar(), que es solo la forma en
 * que se ENTREGA una copia de los datos hacia afuera, no la forma en la
 * que la cola los guarda internamente.
 *
 * Decisión de diseño (documentada para la sustentación):
 * decolar() y frente() LANZAN NoSuchElementException si la cola está
 * vacía, en vez de devolver null. Se eligió así porque, a nivel de
 * estructura de datos pura, sacar o consultar el frente de una cola
 * vacía es un error de uso del programador (igual que remove()/element()
 * en java.util.Queue), y una excepción lo deja en evidencia de inmediato
 * en vez de propagar un null silencioso que podría fallar más adelante
 * en otro punto del programa. La capa que sí necesita un comportamiento
 * "silencioso" para el usuario final (ModoOrdenLlegada) se encarga de
 * llamar primero a estaVacia() y manejar ese caso devolviendo null,
 * así la excepción nunca se dispara en el uso normal del reproductor.
 *
 * @param <T> tipo de dato que almacena la cola (en este proyecto, Cancion).
 */
public class ColaSimple<T> {

    // Referencia al primer nodo de la cola (el próximo en salir).
    private NodoSimple<T> frente;
    // Referencia al último nodo de la cola (donde se agrega el siguiente).
    // Mantener esta referencia es lo que permite que encolar() sea O(1):
    // sin ella, habría que recorrer toda la cola cada vez para llegar al final.
    private NodoSimple<T> fin;
    // Contador de elementos, para que tamano() no tenga que recorrer la cola.
    private int tamano;

    public ColaSimple() {
        this.frente = null;
        this.fin = null;
        this.tamano = 0;
    }

    /**
     * Agrega un elemento al final de la cola.
     *
     * Lógica: se crea un nodo nuevo. Si la cola estaba vacía, ese nodo
     * pasa a ser frente y fin a la vez (es el único elemento). Si ya
     * había elementos, el nodo que antes era "fin" ahora apunta hacia
     * el nuevo nodo (siguiente = nuevoNodo), y el nuevo nodo pasa a ser
     * el nuevo "fin". El frente nunca se toca en esta operación.
     *
     * Complejidad: O(1), porque gracias a la referencia "fin" no hace
     * falta recorrer la cola para saber dónde insertar.
     */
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

    /**
     * Saca y devuelve el elemento del frente de la cola (el que más
     * tiempo lleva esperando, principio FIFO).
     *
     * Lógica: se guarda el dato del nodo frente para devolverlo al
     * final, y "frente" avanza hacia el siguiente nodo, dejando el
     * nodo viejo sin referencias (Java lo recolecta como basura solo).
     * Caso especial: si al decolar el frente queda en null (la cola
     * se vació con este decolar), también hay que poner "fin" en null;
     * si no se hiciera, "fin" quedaría apuntando a un nodo fantasma que
     * ya no pertenece a la cola, y el próximo encolar() fallaría.
     *
     * Complejidad: O(1), un único reacomodo de referencias.
     *
     * @throws NoSuchElementException si la cola está vacía.
     */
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

    /**
     * Consulta (sin sacar) el elemento que está en el frente de la cola.
     *
     * Complejidad: O(1).
     *
     * @throws NoSuchElementException si la cola está vacía.
     */
    public T frente() {
        if (estaVacia()) {
            throw new NoSuchElementException("No se puede consultar el frente: la cola está vacía");
        }
        return frente.getDato();
    }

    /**
     * Indica si la cola no tiene elementos.
     * Complejidad: O(1).
     */
    public boolean estaVacia() {
        return frente == null;
    }

    /**
     * Cantidad de elementos actualmente en la cola.
     * Complejidad: O(1), gracias al contador que se mantiene en
     * encolar()/decolar() (evita tener que recorrer para contar).
     */
    public int tamano() {
        return tamano;
    }

    /**
     * Devuelve una lista con todos los elementos de la cola, en el mismo
     * orden en que saldrían con decolar() (del frente hacia el final),
     * SIN alterar el estado real de la cola.
     *
     * Lógica: una cola enlazada no se puede recorrer con un simple "for"
     * como un arreglo, pero sí se puede recorrer con una referencia
     * AUXILIAR que avanza nodo por nodo empezando en "frente", sin
     * tocar nunca los atributos reales frente/fin de la cola. Esa
     * referencia auxiliar es una variable local: al terminar el método
     * se descarta y la cola queda exactamente como estaba.
     *
     * Complejidad: O(n), porque hay que visitar cada nodo una vez para
     * copiar su dato a la lista de salida.
     */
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

/*
 * ================== COMPLEJIDAD TEMPORAL (Big O) DE ColaSimple ==================
 *
 * encolar(T)              -> O(1)
 *   Se mantiene una referencia directa a "fin", así que agregar un
 *   elemento nuevo es simplemente reacomodar dos o tres referencias,
 *   sin importar cuántos elementos tenga ya la cola.
 *
 * decolar()                -> O(1)
 *   Se mantiene una referencia directa a "frente", así que sacar el
 *   primer elemento también es un reacomodo de referencias constante,
 *   sin recorrer nada.
 *
 * frente() / estaVacia() / tamano() -> O(1)
 *   Son solo lecturas de atributos ya calculados (frente, y el
 *   contador tamano que se actualiza en encolar/decolar).
 *
 * listarSinModificar()     -> O(n)
 *   Hay que visitar los n nodos uno por uno para copiar sus datos a la
 *   lista de salida.
 *
 * buscar / eliminar un elemento intermedio (usado por ModoOrdenLlegada
 * y explicado también en ese archivo) -> O(n)
 *   Una cola pura no ofrece "buscar" porque solo se accede por el
 *   frente, pero para poder eliminar una canción cualquiera (requisito
 *   general del sistema, no del modo FIFO) no queda otra que recorrer
 *   la cola completa comparando con equals() hasta encontrarla, lo cual
 *   es lineal respecto a la cantidad de elementos.
 * ===================================================================
 */
