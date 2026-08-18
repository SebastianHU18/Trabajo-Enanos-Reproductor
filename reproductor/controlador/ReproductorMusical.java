package controlador;

import estructuras.Pila;
import modelo.Cancion;
import modos.IModoReproduccion;
import modos.INavegableBidireccional;
import modos.ModoAleatorio;
import modos.ModoAlfabetico;
import modos.ModoOrdenLlegada;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Clase de integración del proyecto: conoce la Biblioteca y decide qué
 * modo de reproducción está activo en cada momento, delegando en él
 * ÚNICAMENTE a través de IModoReproduccion — nunca conoce ColaSimple,
 * ArbolBinarioBusqueda ni ListaCircularDoble directamente. Eso es lo que
 * permitió que Sebastián, Samuel y Tomás construyeran sus tres modos por
 * separado y encajaran aquí sin modificar nada de lo ya hecho.
 *
 * También es el ÚNICO punto por donde pasa "esta canción se reprodujo",
 * sin importar qué modo esté activo. Por eso es aquí —y no dentro de cada
 * modo individual— donde viven el Historial (Pila) y las Estadísticas de
 * reproducción: son propiedades de la SESIÓN de reproducción, no de un
 * modo en particular, y no tendría sentido duplicar esa lógica tres veces.
 */
public class ReproductorMusical {

    private final Biblioteca biblioteca;
    private IModoReproduccion modoActivo;
    private TipoModo tipoActivo;

    private final Pila<Cancion> historial;
    private final Map<Cancion, Integer> estadisticas;

    public ReproductorMusical(Biblioteca biblioteca) {
        this.biblioteca = biblioteca;
        this.historial = new Pila<>();
        this.estadisticas = new HashMap<>();
        // Arranca sin modo seleccionado a propósito: el usuario elige uno
        // explícitamente (selector de modo en la interfaz). Nada de asumir
        // un modo por defecto que el usuario no pidió.
        this.modoActivo = null;
        this.tipoActivo = null;
    }

    /**
     * Selecciona un modo de reproducción, CONSTRUYÉNDOLO DESDE CERO a
     * partir del contenido actual de la Biblioteca.
     *
     * Esto es la decisión de arquitectura del equipo puesta en código:
     * Biblioteca es la única fuente de verdad, y cada modo se reconstruye
     * al seleccionarse en vez de mantenerse sincronizado todo el tiempo.
     * El costo, O(n), es insignificante para el tamaño de este proyecto.
     *
     * El historial y las estadísticas NO se reinician al cambiar de modo:
     * son propiedades de la sesión completa de reproducción, no de un
     * modo específico — seguir cambiando de modo no debería borrar lo que
     * ya se reprodujo.
     *
     * Complejidad: O(n) (recorre la biblioteca para poblar el modo nuevo;
     * ModoAleatorio además hace un shuffle O(n) adicional).
     */
    public void cambiarModo(TipoModo tipo) {
        List<Cancion> canciones = biblioteca.listarTodas();

        switch (tipo) {
            case ORDEN_LLEGADA:
                ModoOrdenLlegada modoLlegada = new ModoOrdenLlegada();
                for (Cancion c : canciones) {
                    modoLlegada.agregarCancion(c);
                }
                modoActivo = modoLlegada;
                break;

            case ALEATORIO:
                ModoAleatorio modoAleatorio = new ModoAleatorio();
                // cargarCancionesAleatoriamente() (no un ciclo de
                // agregarCancion()) es el método que realmente cumple el
                // requisito de "orden aleatorio": mezcla con Fisher-Yates
                // antes de insertar.
                modoAleatorio.cargarCancionesAleatoriamente(canciones);
                modoActivo = modoAleatorio;
                break;

            case ALFABETICO:
                ModoAlfabetico modoAlfabetico = new ModoAlfabetico();
                for (Cancion c : canciones) {
                    modoAlfabetico.agregarCancion(c);
                }
                modoActivo = modoAlfabetico;
                break;

            default:
                throw new IllegalArgumentException("Tipo de modo no reconocido: " + tipo);
        }
        tipoActivo = tipo;
    }

    public TipoModo obtenerTipoActivo() {
        return tipoActivo;
    }

    /**
     * ¿El modo activo permite retroceder? Usa instanceof sobre la
     * interfaz, exactamente la comprobación que decide si el botón
     * "Anterior" de la interfaz gráfica debe estar habilitado o no.
     */
    public boolean puedeRetroceder() {
        return modoActivo instanceof INavegableBidireccional;
    }

    public Cancion obtenerCancionActual() {
        verificarModoSeleccionado();
        return modoActivo.obtenerCancionActual();
    }

    /**
     * Avanza a la siguiente canción en el modo activo. Si el modo
     * devuelve una canción real (no null, es decir, no estaba vacío),
     * se registra el evento de reproducción: se apila en el historial y
     * se incrementa su contador de reproducciones.
     */
    public Cancion siguiente() {
        verificarModoSeleccionado();
        Cancion cancion = modoActivo.siguiente();
        registrarReproduccion(cancion);
        return cancion;
    }

    /**
     * Retrocede en el modo activo, si lo permite, y registra el evento de
     * reproducción igual que siguiente().
     *
     * @throws UnsupportedOperationException si el modo activo no implementa INavegableBidireccional.
     */
    public Cancion anterior() {
        verificarModoSeleccionado();
        if (!(modoActivo instanceof INavegableBidireccional)) {
            throw new UnsupportedOperationException(
                    "El modo activo (" + tipoActivo + ") no permite retroceder.");
        }
        Cancion cancion = ((INavegableBidireccional) modoActivo).anterior();
        registrarReproduccion(cancion);
        return cancion;
    }

    /**
     * Registra que una canción se reprodujo: la apila en el historial y
     * suma uno a su contador de estadísticas.
     *
     * Decisión de diseño: se registra CADA llamada que devuelve una
     * canción no nula, incluidas las repeticiones en los límites del
     * Modo 3 (que no es circular y devuelve la misma canción si ya se
     * está en un extremo). Se trata como un evento de reproducción real
     * porque, desde la perspectiva del usuario, la canción sonó de nuevo.
     * No se registra nada si el modo está vacío (cancion == null).
     */
    private void registrarReproduccion(Cancion cancion) {
        if (cancion == null) {
            return;
        }
        historial.apilar(cancion);
        estadisticas.merge(cancion, 1, Integer::sum);
    }

    private void verificarModoSeleccionado() {
        if (modoActivo == null) {
            throw new IllegalStateException("No se ha seleccionado ningún modo de reproducción todavía.");
        }
    }

    // ----------------------- Historial -----------------------

    /**
     * Historial completo de reproducción, del más reciente al más
     * antiguo (así es como una Pila entrega sus elementos).
     */
    public List<Cancion> obtenerHistorial() {
        return historial.listarSinModificar();
    }

    /** Cantidad total de reproducciones registradas en esta sesión. */
    public int cantidadReproducciones() {
        return historial.tamano();
    }

    // ----------------------- Estadísticas -----------------------

    /**
     * Copia del conteo de reproducciones por canción (no expone el mapa
     * interno, mismo criterio de encapsulamiento que Biblioteca.listarTodas()).
     */
    public Map<Cancion, Integer> obtenerEstadisticas() {
        return new HashMap<>(estadisticas);
    }

    /**
     * Devuelve la canción más reproducida en esta sesión, o null si
     * todavía no se ha reproducido ninguna.
     * Complejidad: O(k), k = cantidad de canciones distintas reproducidas.
     */
    public Cancion cancionMasReproducida() {
        Cancion masReproducida = null;
        int maximo = 0;
        for (Map.Entry<Cancion, Integer> entrada : estadisticas.entrySet()) {
            if (entrada.getValue() > maximo) {
                maximo = entrada.getValue();
                masReproducida = entrada.getKey();
            }
        }
        return masReproducida;
    }

    public Biblioteca obtenerBiblioteca() {
        return biblioteca;
    }
}
