package modelo;

import java.io.Serializable;
import java.util.Objects;

/**
 * Representa una canción dentro de la biblioteca del reproductor.
 *
 * Esta clase es COMPARTIDA por todo el equipo. Ningún integrante debe
 * modificar sus atributos, constructor o firmas de métodos por su cuenta,
 * porque las tres estructuras de datos (lista circular doble, cola simple
 * y árbol binario de búsqueda) dependen exactamente de este contrato.
 *
 * Si durante el desarrollo alguien necesita un atributo adicional,
 * se acuerda entre los tres antes de modificarla y se vuelve a repartir
 * el archivo actualizado.
 *
 * MODIFICACIÓN AL CONTRATO (bonificación "Persistencia en archivo", ver
 * documentación de funcionalidades adicionales): se agregó
 * "implements Serializable" para poder guardar la Biblioteca en disco con
 * ObjectOutputStream/ObjectInputStream de Java. Es un cambio aditivo y no
 * rompe nada: Serializable es una interfaz "marcadora" sin métodos, no se
 * tocó ningún atributo, constructor ni firma existente. Aun así, avisar
 * al equipo, porque es este mismo archivo el que todos comparten.
 *
 * SEGUNDA MODIFICACIÓN AL CONTRATO (bonificación "Reproducción real de
 * MP3/WAV"): se agregó el atributo rutaArchivo (con su getter/setter),
 * opcional y nulo por defecto — mismo patrón que rutaPortada. También es
 * un cambio aditivo: ningún atributo, constructor ni firma existente se
 * modificó. Una Cancion sin rutaArchivo simplemente sigue funcionando con
 * la barra de progreso simulada, como antes de esta bonificación.
 */
public class Cancion implements Comparable<Cancion>, Serializable {

    private static final long serialVersionUID = 1L;

    private String nombre;
    private String artista;
    private String album;
    private int duracionSegundos;
    private String genero;
    private int anioLanzamiento;
    private int calificacion;   // 0 a 100
    private String rutaPortada; // opcional, puede quedar en null
    private String rutaArchivo; // opcional, puede quedar en null — audio real (MP3/WAV)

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

    /** Devuelve la duración en formato m:ss, útil para mostrar en la interfaz. */
    public String getDuracionFormateada() {
        int minutos = duracionSegundos / 60;
        int segundos = duracionSegundos % 60;
        return String.format("%d:%02d", minutos, segundos);
    }

    /**
     * Orden natural: alfabético por nombre, ignorando mayúsculas/minúsculas.
     * Es el que usará el Árbol Binario de Búsqueda del Modo 3.
     */
    @Override
    public int compareTo(Cancion otra) {
        return this.nombre.compareToIgnoreCase(otra.nombre);
    }

    /**
     * Dos canciones se consideran la misma si coinciden nombre y artista.
     * Las estructuras usan este equals() para localizar y eliminar canciones.
     */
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
