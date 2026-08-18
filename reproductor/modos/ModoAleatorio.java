package modos;

import estructuras.ListaCircularDoble;
import estructuras.NodoDoble;
import modelo.Cancion;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Modo 1: Reproducción Aleatoria.
 *
 * Usa una Lista Circular Doblemente Enlazada propia como estructura de
 * almacenamiento. El "orden aleatorio" se logra al CARGAR el directorio de
 * canciones: cargarCancionesAleatoriamente() baraja el orden antes de
 * insertarlas en la lista. Una vez cargada, la lista queda con ese orden
 * fijo, y siguiente()/anterior() navegan sobre él de forma predecible —
 * por eso al llegar a la última canción se regresa automáticamente a la
 * primera (la lista es circular).
 *
 * Implementa INavegableBidireccional (no solo IModoReproduccion) porque
 * este modo sí permite retroceder, a diferencia de la cola FIFO del Modo 2.
 */
public class ModoAleatorio implements INavegableBidireccional {

    private ListaCircularDoble<Cancion> lista;

    // El cursor es un NODO, no solo una Cancion. Guardarlo como nodo (y no
    // como índice o como objeto Cancion) es lo que nos da moverse en O(1):
    // siguiente()/anterior() son solo "seguir un puntero", sin recorrer nada.
    private NodoDoble<Cancion> cursor;

    public ModoAleatorio() {
        this.lista = new ListaCircularDoble<>();
        this.cursor = null; // no hay canción actual mientras la lista esté vacía
    }

    @Override
    public void agregarCancion(Cancion cancion) {
        lista.insertar(cancion);
        // Si la lista estaba vacía, el cursor no apuntaba a nada todavía.
        // Ahora que hay un primer nodo, lo inicializamos ahí.
        if (cursor == null) {
            cursor = lista.getCabeza();
        }
        // Si ya había canciones, el cursor se queda donde estaba: agregar
        // una canción nueva no debe interrumpir lo que se está reproduciendo.
    }

    /**
     * Carga un directorio/colección completa de canciones en orden
     * ALEATORIO dentro de la lista circular. Esta es la operación que
     * cumple el requisito de "reproducción aleatoria" del enunciado: el
     * orden en que las canciones quedan enlazadas es aleatorio, no el
     * orden en que venían en el directorio original.
     *
     * Usa Fisher-Yates shuffle sobre una COPIA de la lista recibida (no
     * modificamos la colección original que nos pasan). Fisher-Yates
     * garantiza que cada una de las n! permutaciones posibles es
     * igualmente probable — a diferencia de barajar "a mano" con
     * intercambios aleatorios sin este cuidado, que sesga el resultado.
     *
     * Reutiliza agregarCancion() para insertar, así no duplicamos la
     * lógica de inicializar el cursor en la primera canción cargada.
     */
    public void cargarCancionesAleatoriamente(List<Cancion> directorio) {
        List<Cancion> copia = new ArrayList<>(directorio);

        Random random = new Random();
        for (int i = copia.size() - 1; i > 0; i--) {
            int j = random.nextInt(i + 1);
            Cancion temp = copia.get(i);
            copia.set(i, copia.get(j));
            copia.set(j, temp);
        }

        for (Cancion cancion : copia) {
            agregarCancion(cancion);
        }
    }

    @Override
    public boolean eliminarCancion(Cancion cancion) {
        boolean seEliminoAlguna = false;
        NodoDoble<Cancion> eliminado;

        // ListaCircularDoble.eliminar() quita SOLO la primera coincidencia
        // que encuentra (buscando desde la cabeza) y nos devuelve ese nodo.
        // Repetimos hasta que ya no encuentre más coincidencias: así
        // cubrimos el caso de que haya varias canciones "iguales" según
        // equals() (mismo nombre + artista).
        while ((eliminado = lista.eliminar(cancion)) != null) {
            seEliminoAlguna = true;

            // ¿Justo eliminamos el nodo donde estaba el cursor? Comparamos
            // por REFERENCIA (==), no por equals: nos importa si es
            // exactamente el mismo nodo, no uno "equivalente".
            if (eliminado == cursor) {
                if (lista.estaVacia()) {
                    cursor = null;
                } else {
                    // Recordá: ListaCircularDoble.eliminar() a propósito NO
                    // limpia los punteros del nodo eliminado antes de
                    // devolverlo. Por eso "eliminado.getSiguiente()" todavía
                    // es válido aquí y nos da la canción que debe tomar el
                    // control del cursor (nuestra regla: pasa al siguiente).
                    cursor = eliminado.getSiguiente();
                }
            }
        }
        return seEliminoAlguna;
    }

    @Override
    public Cancion obtenerCancionActual() {
        return (cursor == null) ? null : cursor.getDato();
    }

    @Override
    public Cancion siguiente() {
        if (cursor == null) return null; // lista vacía
        cursor = cursor.getSiguiente();
        return cursor.getDato();
    }

    @Override
    public Cancion anterior() {
        if (cursor == null) return null; // lista vacía
        cursor = cursor.getAnterior();
        return cursor.getDato();
    }

    @Override
    public List<Cancion> listarTodas() {
        return lista.listar();
    }

    @Override
    public int cantidadCanciones() {
        return lista.tamano();
    }

    @Override
    public boolean estaVacio() {
        return lista.estaVacia();
    }
}