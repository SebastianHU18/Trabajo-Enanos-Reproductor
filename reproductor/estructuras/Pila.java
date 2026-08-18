package estructuras;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

/**
 * Pila genérica LIFO (Last In, First Out), construida con los mismos nodos
 * NodoSimple<T> que ya usa ColaSimple. La diferencia entre una cola y una
 * pila no está en el nodo (ambas son, por dentro, listas simplemente
 * enlazadas), sino en DE QUÉ EXTREMO se inserta y se retira: la cola usa
 * dos extremos distintos (frente para sacar, fin para meter), mientras que
 * la pila usa siempre el mismo extremo (el tope) tanto para apilar como
 * para desapilar.
 *
 * Se usa para el Historial de reproducción: cada canción reproducida se
 * apila, así que la más reciente siempre queda arriba.
 *
 * @param <T> tipo de dato que almacena la pila (en este proyecto, Cancion).
 */
public class Pila<T> {

    // Único extremo de la pila. A diferencia de ColaSimple, no hace falta
    // una segunda referencia (como "fin"), porque insertar y sacar ocurren
    // siempre en el mismo lugar.
    private NodoSimple<T> tope;
    private int tamano;

    public Pila() {
        this.tope = null;
        this.tamano = 0;
    }

    /**
     * Apila un elemento (lo pone en el tope).
     *
     * Lógica: el nuevo nodo pasa a apuntar hacia el que era el tope viejo,
     * y se convierte en el nuevo tope. Si la pila estaba vacía, "tope" era
     * null, así que el nuevo nodo simplemente queda apuntando a null (fin
     * de la pila), que es exactamente lo que se espera.
     *
     * Complejidad: O(1).
     */
    public void apilar(T elemento) {
        NodoSimple<T> nuevoNodo = new NodoSimple<>(elemento);
        nuevoNodo.setSiguiente(tope);
        tope = nuevoNodo;
        tamano++;
    }

    /**
     * Saca y devuelve el elemento del tope (el último que entró).
     *
     * Lógica: se guarda el dato del tope actual, y "tope" avanza hacia el
     * nodo de abajo (que pasa a ser el nuevo tope). El nodo viejo queda
     * sin referencias y Java lo recolecta solo.
     *
     * Complejidad: O(1).
     *
     * @throws NoSuchElementException si la pila está vacía.
     */
    public T desapilar() {
        if (estaVacia()) {
            throw new NoSuchElementException("No se puede desapilar: la pila está vacía");
        }
        T dato = tope.getDato();
        tope = tope.getSiguiente();
        tamano--;
        return dato;
    }

    /**
     * Consulta (sin sacar) el elemento del tope.
     * Complejidad: O(1).
     *
     * @throws NoSuchElementException si la pila está vacía.
     */
    public T verTope() {
        if (estaVacia()) {
            throw new NoSuchElementException("No se puede consultar el tope: la pila está vacía");
        }
        return tope.getDato();
    }

    /** Complejidad: O(1). */
    public boolean estaVacia() {
        return tope == null;
    }

    /** Complejidad: O(1), gracias al contador mantenido en apilar()/desapilar(). */
    public int tamano() {
        return tamano;
    }

    /**
     * Devuelve todos los elementos desde el tope hacia la base (del más
     * reciente al más antiguo), SIN alterar el estado real de la pila.
     *
     * Misma técnica que ColaSimple.listarSinModificar(): una referencia
     * AUXILIAR local que recorre nodo por nodo sin tocar el atributo
     * real "tope", así la pila queda intacta al terminar.
     *
     * Complejidad: O(n).
     */
    public List<T> listarSinModificar() {
        List<T> resultado = new ArrayList<>();
        NodoSimple<T> auxiliar = tope;
        while (auxiliar != null) {
            resultado.add(auxiliar.getDato());
            auxiliar = auxiliar.getSiguiente();
        }
        return resultado;
    }
}

/*
 * ==================== COMPLEJIDAD TEMPORAL (Big O) DE Pila ====================
 *
 * apilar(T)                -> O(1)  (solo reacomoda "tope", sin recorrer nada)
 * desapilar()              -> O(1)  (solo avanza "tope" al nodo de abajo)
 * verTope() / estaVacia() / tamano() -> O(1)  (lecturas directas)
 * listarSinModificar()     -> O(n)  (visita cada nodo una vez)
 *
 * Nota comparativa con ColaSimple (misma base, distinta semántica):
 * ColaSimple necesita DOS referencias (frente y fin) porque inserta en un
 * extremo y saca del otro. Pila necesita UNA sola referencia (tope) porque
 * inserta y saca siempre del mismo lado — por eso su código es incluso más
 * simple que el de la cola, aunque ambas sean O(1) en sus operaciones
 * principales.
 * ================================================================================
 */
