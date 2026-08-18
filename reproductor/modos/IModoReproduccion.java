package modos;

import modelo.Cancion;
import java.util.List;

/**
 * Contrato común que deben cumplir los tres modos de reproducción.
 *
 * ReproductorMusical (la clase que integrará todo el proyecto) solo va a
 * conocer esta interfaz, nunca los detalles internos de cada estructura
 * de datos. Eso es lo que permite que las tres partes del equipo se
 * desarrollen por separado y encajen sin ajustes al final.
 *
 * Ningún integrante debe modificar esta interfaz sin acordarlo con el
 * resto del equipo primero.
 */
public interface IModoReproduccion {

    void agregarCancion(Cancion cancion);

    boolean eliminarCancion(Cancion cancion);

    Cancion obtenerCancionActual();

    /** Avanza a la siguiente canción según la lógica propia del modo y la devuelve. */
    Cancion siguiente();

    /** Devuelve todas las canciones del modo en el orden que le corresponde, sin alterar su estado interno. */
    List<Cancion> listarTodas();

    int cantidadCanciones();

    boolean estaVacio();
}
