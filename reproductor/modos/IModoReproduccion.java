package modos;

import modelo.Cancion;
import java.util.List;

public interface IModoReproduccion {

    void agregarCancion(Cancion cancion);

    boolean eliminarCancion(Cancion cancion);

    Cancion obtenerCancionActual();

    Cancion siguiente();

    List<Cancion> listarTodas();

    int cantidadCanciones();

    boolean estaVacio();
}
