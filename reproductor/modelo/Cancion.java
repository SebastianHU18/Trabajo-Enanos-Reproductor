package modelo;

import java.io.Serializable;
import java.util.Objects;

public class Cancion implements Comparable<Cancion>, Serializable {

    private static final long serialVersionUID = 1L;

    private String nombre;
    private String artista;
    private String album;
    private int duracionSegundos;
    private String genero;
    private int anioLanzamiento;
    private int calificacion;
    private String rutaPortada;
    private String rutaArchivo;

    public Cancion(String nombre, String artista, String album, int duracionSegundos,
                   String genero, int anioLanzamiento) {
        this.nombre = nombre;
        this.artista = artista;
        this.album = album;
        this.duracionSegundos = duracionSegundos;
        this.genero = genero;
        this.anioLanzamiento = anioLanzamiento;
        this.calificacion = 0;
        this.rutaPortada = null;
        this.rutaArchivo = null;
    }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getArtista() { return artista; }
    public void setArtista(String artista) { this.artista = artista; }

    public String getAlbum() { return album; }
    public void setAlbum(String album) { this.album = album; }

    public int getDuracionSegundos() { return duracionSegundos; }
    public void setDuracionSegundos(int duracionSegundos) { this.duracionSegundos = duracionSegundos; }

    public String getGenero() { return genero; }
    public void setGenero(String genero) { this.genero = genero; }

    public int getAnioLanzamiento() { return anioLanzamiento; }
    public void setAnioLanzamiento(int anioLanzamiento) { this.anioLanzamiento = anioLanzamiento; }

    public int getCalificacion() { return calificacion; }

    public void setCalificacion(int calificacion) {
        if (calificacion < 0 || calificacion > 100) {
            throw new IllegalArgumentException("La calificación debe estar entre 0 y 100");
        }
        this.calificacion = calificacion;
    }

    public String getRutaPortada() { return rutaPortada; }
    public void setRutaPortada(String rutaPortada) { this.rutaPortada = rutaPortada; }

    public String getRutaArchivo() { return rutaArchivo; }
    public void setRutaArchivo(String rutaArchivo) { this.rutaArchivo = rutaArchivo; }

    public String getDuracionFormateada() {
        int minutos = duracionSegundos / 60;
        int segundos = duracionSegundos % 60;
        return String.format("%d:%02d", minutos, segundos);
    }

    @Override
    public int compareTo(Cancion otra) {
        return this.nombre.compareToIgnoreCase(otra.nombre);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof Cancion)) return false;
        Cancion otra = (Cancion) obj;
        return nombre.equalsIgnoreCase(otra.nombre) && artista.equalsIgnoreCase(otra.artista);
    }

    @Override
    public int hashCode() {
        return Objects.hash(nombre.toLowerCase(), artista.toLowerCase());
    }

    @Override
    public String toString() {
        return nombre + " - " + artista + " [" + getDuracionFormateada() + "]";
    }
}
