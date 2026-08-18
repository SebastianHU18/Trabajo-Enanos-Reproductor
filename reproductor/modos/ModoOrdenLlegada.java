package modos;

import estructuras.ColaSimple;
import modelo.Cancion;

import java.util.List;

/**
 * Modo 2: Reproducción por orden de llegada.
 *
 * Envuelve una ColaSimple<Cancion> y respeta el principio FIFO (First In,
 * First Out): la primera canción que se agrega es la primera en
 * reproducirse. Una vez que una canción se reproduce con siguiente(),
 * sale definitivamente de la cola y no hay forma de volver a ella; por
 * eso esta clase NO implementa INavegableBidireccional (no tiene
 * anterior()) — es una decisión de diseño intencional, no un olvido:
 * un modo "orden de llegada" que permitiera retroceder dejaría de ser
 * una cola FIFO.
 *
 * Esta clase solo implementa los métodos que exige IModoReproduccion,
 * sin agregarle métodos nuevos a la interfaz compartida.
 */
public class ModoOrdenLlegada implements IModoReproduccion {

    // Estructura interna: la cola FIFO construida a mano en estructuras/.
    private ColaSimple<Cancion> cola;

    // Guarda la última canción que salió con siguiente(), para que
    // obtenerCancionActual() la pueda devolver sin sacarla otra vez de
    // la cola. Es null si todavía no se ha llamado a siguiente(), o si
    // ya se llegó al final y la cola se vació.
    private Cancion cancionActual;

    public ModoOrdenLlegada() {
        this.cola = new ColaSimple<>();
        this.cancionActual = null;
    }

    /**
     * Agrega una canción al final de la cola de reproducción.
     * Delega directamente en encolar(), que es O(1).
     */
    @Override
    public void agregarCancion(Cancion cancion) {
        cola.encolar(cancion);
    }

    /**
     * Elimina una canción específica de la cola, sin importar en qué
     * posición esté.
     *
     * Advertencia conceptual para la sustentación: esto NO es una
     * operación nuclear de una cola FIFO pura (una cola "de verdad" solo
     * debería dejar sacar el frente). Se implementa igual porque el
     * enunciado pide una funcionalidad general de "eliminar canciones"
     * disponible sin importar el modo activo. La forma de lograrlo sin
     * violar el encapsulamiento de ColaSimple (que no expone sus nodos
     * internos) es reconstruirla: se van decolando todos los elementos
     * uno por uno, y se vuelven a encolar en una cola temporal todos
     * excepto la primera coincidencia con equals(). Al final, esa cola
     * temporal reemplaza a la original, con el mismo orden relativo que
     * tenía y sin el elemento eliminado.
     *
     * Si la canción actual (la que se está "reproduciendo") es la que se
     * elimina, se deja tal cual en cancionActual: ya salió formalmente de
     * la cola con un siguiente() anterior, así que eliminarla de la cola
     * en este momento no tiene efecto sobre lo que ya se reprodujo.
     *
     * Complejidad: O(n), porque en el peor caso hay que decolar y
     * volver a encolar los n elementos para encontrar y descartar uno.
     *
     * @return true si la canción existía y fue eliminada, false si no se encontró.
     */
    @Override
    public boolean eliminarCancion(Cancion cancion) {
        ColaSimple<Cancion> colaReconstruida = new ColaSimple<>();
        boolean encontrada = false;

        while (!cola.estaVacia()) {
            Cancion actual = cola.decolar();
            if (!encontrada && actual.equals(cancion)) {
                // Es la que buscamos: se descarta (no se vuelve a encolar).
                encontrada = true;
            } else {
                colaReconstruida.encolar(actual);
            }
        }

        cola = colaReconstruida;
        return encontrada;
    }

    /**
     * Devuelve la última canción que salió con siguiente(); si todavía no
     * se ha llamado a siguiente() ni una sola vez, muestra la canción que
     * está en el FRENTE de la cola usando frente() — una consulta que NO
     * la saca — para que la interfaz pueda mostrar "qué sigue" desde el
     * momento en que se selecciona el modo, igual que hacen Aleatorio y
     * Alfabético con su cursor inicial. Esto sigue siendo 100% fiel al
     * FIFO: la canción no se considera "reproducida" (no se registra en
     * historial ni estadísticas) hasta que de verdad se llame a
     * siguiente(), que es lo único que la saca de la cola de verdad.
     *
     * Complejidad: O(1) en ambos casos (cancionActual ya calculado, o
     * frente() que es una lectura directa de la cola).
     */
    @Override
    public Cancion obtenerCancionActual() {
        if (cancionActual != null) {
            return cancionActual;
        }
        return cola.estaVacia() ? null : cola.frente();
    }

    /**
     * Avanza a la siguiente canción: la saca del frente de la cola
     * (decolar), la guarda como cancionActual y la devuelve.
     *
     * Caso borde: si la cola ya está vacía (no quedan canciones por
     * reproducir), no tiene sentido llamar a decolar() directamente
     * porque lanzaría una excepción a nivel de estructura de datos; en
     * su lugar, este método (la capa de "modo", pensada para el usuario
     * final) maneja el caso de forma silenciosa: pone cancionActual en
     * null y devuelve null, indicando "no hay nada más que reproducir".
     */
    @Override
    public Cancion siguiente() {
        if (cola.estaVacia()) {
            cancionActual = null;
            return null;
        }
        cancionActual = cola.decolar();
        return cancionActual;
    }

    /**
     * Devuelve todas las canciones que quedan en la cola, en orden de
     * reproducción (frente -> final), sin alterar la cola real.
     */
    @Override
    public List<Cancion> listarTodas() {
        return cola.listarSinModificar();
    }

    @Override
    public int cantidadCanciones() {
        return cola.tamano();
    }

    @Override
    public boolean estaVacio() {
        return cola.estaVacia();
    }
}

/*
 * ============ COMPLEJIDAD TEMPORAL (Big O) DE ModoOrdenLlegada ============
 *
 * agregarCancion(c)  -> O(1)   (delega en encolar, que es O(1))
 * siguiente()        -> O(1)   (delega en decolar, que es O(1))
 * obtenerCancionActual() -> O(1) (lee cancionActual, o consulta frente()
 *                                 de la cola si todavía no se ha
 *                                 reproducido nada — ambas son O(1))
 * cantidadCanciones() / estaVacio() -> O(1)
 * listarTodas()       -> O(n)  (delega en listarSinModificar, recorre todo)
 * eliminarCancion(c)  -> O(n)  (hay que recorrer/reconstruir la cola
 *                               completa para encontrar la coincidencia)
 *
 * Por qué el principio FIFO es el correcto para "orden de llegada":
 * el enunciado pide que las canciones se reproduzcan en el mismo orden
 * en que el usuario las fue agregando, sin poder saltar hacia atrás.
 * Eso es exactamente la semántica de una cola: el primer elemento que
 * entra es el primero en salir, y una vez que sale, desaparece. Es la
 * misma lógica de una fila de personas esperando un turno.
 * ===========================================================================
 */
