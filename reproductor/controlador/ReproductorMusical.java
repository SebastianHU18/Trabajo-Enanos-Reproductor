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
        this.modoActivo = null;
        this.tipoActivo = null;
    }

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

    public boolean puedeRetroceder() {
        return modoActivo instanceof INavegableBidireccional;
    }

    public Cancion obtenerCancionActual() {
        verificarModoSeleccionado();
        return modoActivo.obtenerCancionActual();
    }

    public Cancion siguiente() {
        verificarModoSeleccionado();
        Cancion cancion = modoActivo.siguiente();
        registrarReproduccion(cancion);
        return cancion;
    }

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

    public List<Cancion> obtenerHistorial() {
        return historial.listarSinModificar();
    }

    public int cantidadReproducciones() {
        return historial.tamano();
    }

    public Map<Cancion, Integer> obtenerEstadisticas() {
        return new HashMap<>(estadisticas);
    }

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
