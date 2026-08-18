package controlador;

import modelo.Cancion;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class Biblioteca implements Serializable {

    private static final long serialVersionUID = 1L;

    private List<Cancion> canciones;

    private Set<Cancion> favoritas;

    public Biblioteca() {
        this.canciones = new ArrayList<>();
        this.favoritas = new LinkedHashSet<>();
    }

    public void agregarCancion(Cancion cancion) {
        canciones.add(cancion);
    }

    public boolean eliminarCancion(Cancion cancion) {
        boolean eliminada = canciones.remove(cancion);
        if (eliminada) {
            favoritas.remove(cancion);
        }
        return eliminada;
    }

    public boolean editarCancion(Cancion original, Cancion actualizada) {
        for (Cancion c : canciones) {
            if (c.equals(original)) {
                c.setNombre(actualizada.getNombre());
                c.setArtista(actualizada.getArtista());
                c.setAlbum(actualizada.getAlbum());
                c.setDuracionSegundos(actualizada.getDuracionSegundos());
                c.setGenero(actualizada.getGenero());
                c.setAnioLanzamiento(actualizada.getAnioLanzamiento());
                c.setRutaPortada(actualizada.getRutaPortada());
                return true;
            }
        }
        return false;
    }

    public List<Cancion> buscarPorNombre(String texto) {
        List<Cancion> resultado = new ArrayList<>();
        String textoBusqueda = texto.toLowerCase();
        for (Cancion c : canciones) {
            if (c.getNombre().toLowerCase().contains(textoBusqueda)) {
                resultado.add(c);
            }
        }
        return resultado;
    }

    public List<Cancion> buscarPorArtista(String texto) {
        List<Cancion> resultado = new ArrayList<>();
        String textoBusqueda = texto.toLowerCase();
        for (Cancion c : canciones) {
            if (c.getArtista().toLowerCase().contains(textoBusqueda)) {
                resultado.add(c);
            }
        }
        return resultado;
    }

    public List<Cancion> buscarPorGenero(String texto) {
        List<Cancion> resultado = new ArrayList<>();
        String textoBusqueda = texto.toLowerCase();
        for (Cancion c : canciones) {
            if (c.getGenero().toLowerCase().contains(textoBusqueda)) {
                resultado.add(c);
            }
        }
        return resultado;
    }

    public List<Cancion> buscarPorAlbum(String texto) {
        List<Cancion> resultado = new ArrayList<>();
        String textoBusqueda = texto.toLowerCase();
        for (Cancion c : canciones) {
            if (c.getAlbum().toLowerCase().contains(textoBusqueda)) {
                resultado.add(c);
            }
        }
        return resultado;
    }

    public boolean marcarFavorita(Cancion cancion) {
        if (!canciones.contains(cancion)) {
            return false;
        }
        return favoritas.add(cancion);
    }

    public boolean desmarcarFavorita(Cancion cancion) {
        return favoritas.remove(cancion);
    }

    public boolean esFavorita(Cancion cancion) {
        return favoritas.contains(cancion);
    }

    public List<Cancion> listarFavoritas() {
        return new ArrayList<>(favoritas);
    }

    public boolean calificarCancion(Cancion cancion, int calificacion) {
        for (Cancion c : canciones) {
            if (c.equals(cancion)) {
                c.setCalificacion(calificacion);
                return true;
            }
        }
        return false;
    }

    public List<Cancion> listarTodas() {
        return new ArrayList<>(canciones);
    }

    public int tamano() {
        return canciones.size();
    }

    public void vaciar() {
        canciones.clear();
        favoritas.clear();
    }
}
