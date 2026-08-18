package controlador;

import modelo.Cancion;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Colección maestra de canciones, INDEPENDIENTE del modo de reproducción
 * activo. Es la "fuente de verdad" del sistema: cuando el usuario elige
 * un modo (orden de llegada, aleatorio o alfabético), ese modo se
 * construye a partir de lo que haya en esta biblioteca en ese momento.
 *
 * Internamente usa un ArrayList<Cancion>, autorizado explícitamente por
 * el enunciado para esta clase (a diferencia de ColaSimple, que sí debía
 * construirse a mano con nodos).
 *
 * Implementa Serializable para la bonificación de persistencia (ver
 * controlador/PersistenciaBiblioteca.java): se guarda/carga el objeto
 * Biblioteca completo tal cual está en memoria. Todos sus campos
 * (ArrayList, LinkedHashSet, Cancion) son a su vez serializables, así que
 * no hace falta ningún método writeObject/readObject personalizado.
 */
public class Biblioteca implements Serializable {

    private static final long serialVersionUID = 1L;

    private List<Cancion> canciones;

    // Favoritas: un LinkedHashSet en vez de una lista porque el equals()/
    // hashCode() de Cancion (nombre+artista, ya definidos en el contrato)
    // permiten usarla como clave de un set con búsquedas O(1) en vez de
    // O(n) — y LinkedHashSet, a diferencia de HashSet, conserva el orden
    // en que se fueron marcando como favoritas (útil para mostrarlas en
    // la interfaz en un orden estable y predecible).
    private Set<Cancion> favoritas;

    public Biblioteca() {
        this.canciones = new ArrayList<>();
        this.favoritas = new LinkedHashSet<>();
    }

    /**
     * Agrega una canción a la biblioteca.
     * Complejidad: O(1) amortizado (así es como ArrayList.add funciona
     * internamente: de vez en cuando redimensiona su arreglo interno,
     * pero en promedio agregar al final es constante).
     */
    public void agregarCancion(Cancion cancion) {
        canciones.add(cancion);
    }

    /**
     * Elimina una canción de la biblioteca.
     *
     * Lógica: List.remove(Object) usa el equals() de Cancion por debajo,
     * que ya está definido (en el contrato compartido) como "mismo
     * nombre y mismo artista, sin distinguir mayúsculas/minúsculas". Por
     * eso no hace falta comparar campo por campo acá: basta con pedirle
     * a la lista que remueva el objeto "igual" al que se le pasa.
     *
     * Complejidad: O(n), porque hay que recorrer la lista comparando con
     * equals() hasta encontrar la coincidencia (o llegar al final sin
     * encontrarla).
     *
     * También se quita de favoritas si estaba marcada: una canción que ya
     * no existe en la biblioteca no debería poder seguir apareciendo en
     * la lista de favoritas (evita una referencia "huérfana").
     *
     * @return true si la canción existía y fue eliminada, false si no se encontró.
     */
    public boolean eliminarCancion(Cancion cancion) {
        boolean eliminada = canciones.remove(cancion);
        if (eliminada) {
            favoritas.remove(cancion);
        }
        return eliminada;
    }

    /**
     * Edita la información de una canción ya existente.
     *
     * Lógica: se localiza en la lista la canción que coincide (por
     * equals(), es decir, mismo nombre+artista que "original"), y se le
     * copian los campos editables de "actualizada" usando los setters
     * de Cancion (que además validan lo que haya que validar, como el
     * rango de calificación). Se actualiza el objeto que YA está dentro
     * de la lista, en vez de reemplazar la referencia, así cualquier
     * otro lugar del programa que ya tuviera una referencia a esa
     * canción ve los cambios reflejados.
     *
     * Decisión de diseño: la calificación NO se toca acá a propósito;
     * editar datos (nombre, artista, álbum, duración, género, año,
     * portada) y calificar son operaciones conceptualmente distintas del
     * enunciado, así que calificar sigue siendo responsabilidad exclusiva
     * de calificarCancion().
     *
     * Complejidad: O(n) para encontrarla (búsqueda lineal) + O(1) para
     * copiar los campos una vez encontrada.
     *
     * @return true si se encontró y editó, false si "original" no existe en la biblioteca.
     */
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

    /**
     * Busca canciones cuyo nombre CONTENGA el texto dado, sin distinguir
     * mayúsculas de minúsculas (búsqueda parcial, no exacta).
     *
     * Lógica: se recorre toda la biblioteca y se compara, en minúsculas,
     * si el nombre de cada canción contiene el texto buscado (también en
     * minúsculas). Pasar el texto a minúsculas en ambos lados es lo que
     * hace que la búsqueda ignore mayúsculas/minúsculas.
     *
     * Complejidad: O(n), hay que revisar cada canción una vez.
     *
     * @return lista con todas las coincidencias (vacía si no hay ninguna).
     */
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

    /**
     * Filtra canciones cuyo ARTISTA contenga el texto dado (parcial, sin
     * distinguir mayúsculas/minúsculas). Mismo patrón exacto que
     * buscarPorNombre(), cambiando el campo comparado.
     * Complejidad: O(n).
     */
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

    /**
     * Filtra canciones cuyo GÉNERO contenga el texto dado (parcial, sin
     * distinguir mayúsculas/minúsculas).
     * Complejidad: O(n).
     */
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

    /**
     * Filtra canciones cuyo ÁLBUM contenga el texto dado (parcial, sin
     * distinguir mayúsculas/minúsculas).
     * Complejidad: O(n).
     */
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

    /**
     * Marca una canción como favorita.
     *
     * Solo se puede marcar una canción que YA existe en la biblioteca
     * (integridad referencial: no tiene sentido tener una "favorita" que
     * no está en la colección). Si ya era favorita, no hace nada (la
     * operación es idempotente) y devuelve false porque no hubo cambio.
     *
     * Complejidad: O(n) por la verificación de existencia en canciones
     * (contains también usa equals()); el agregado al Set en sí es O(1).
     *
     * @return true si se marcó ahora (no lo era antes y existe en la biblioteca), false en otro caso.
     */
    public boolean marcarFavorita(Cancion cancion) {
        if (!canciones.contains(cancion)) {
            return false;
        }
        return favoritas.add(cancion);
    }

    /**
     * Quita la marca de favorita de una canción.
     * Complejidad: O(1) (Set.remove usa equals()/hashCode(), no recorre nada).
     *
     * @return true si estaba marcada y se desmarcó, false si no lo estaba.
     */
    public boolean desmarcarFavorita(Cancion cancion) {
        return favoritas.remove(cancion);
    }

    /**
     * Indica si una canción está marcada como favorita.
     * Complejidad: O(1) (Set.contains usa equals()/hashCode()).
     */
    public boolean esFavorita(Cancion cancion) {
        return favoritas.contains(cancion);
    }

    /**
     * Devuelve las canciones favoritas, en el orden en que se fueron
     * marcando (LinkedHashSet conserva orden de inserción). Se devuelve
     * una copia, por la misma razón de encapsulamiento que listarTodas().
     * Complejidad: O(k), con k = cantidad de favoritas.
     */
    public List<Cancion> listarFavoritas() {
        return new ArrayList<>(favoritas);
    }

    /**
     * Asigna una calificación (0 a 100) a una canción ya existente en la
     * biblioteca.
     *
     * Lógica: se busca la canción por equals() y se le delega la
     * validación del rango a Cancion.setCalificacion(), que ya lanza
     * IllegalArgumentException si el valor está fuera de 0-100 (así no
     * se duplica esa validación acá).
     *
     * Complejidad: O(n) por la búsqueda lineal.
     *
     * @return true si se encontró y se calificó, false si la canción no existe en la biblioteca.
     * @throws IllegalArgumentException si calificacion está fuera de 0-100 (propagada desde Cancion).
     */
    public boolean calificarCancion(Cancion cancion, int calificacion) {
        for (Cancion c : canciones) {
            if (c.equals(cancion)) {
                c.setCalificacion(calificacion);
                return true;
            }
        }
        return false;
    }

    /**
     * Devuelve todas las canciones de la biblioteca.
     *
     * Se devuelve una COPIA de la lista (no la referencia interna) para
     * que quien reciba el resultado no pueda agregar/quitar canciones
     * "por atrás" sin pasar por agregarCancion()/eliminarCancion(), lo
     * cual rompería el encapsulamiento de la biblioteca.
     *
     * Complejidad: O(n), por la copia.
     */
    public List<Cancion> listarTodas() {
        return new ArrayList<>(canciones);
    }

    /**
     * Cantidad de canciones en la biblioteca.
     * Complejidad: O(1) (ArrayList.size() ya lo tiene calculado).
     */
    public int tamano() {
        return canciones.size();
    }

    /**
     * Vacía por completo la biblioteca (canciones y favoritas).
     *
     * Se agregó para la interfaz gráfica: al "Cargar biblioteca" desde un
     * archivo, hay que reemplazar el contenido de ESTA MISMA instancia de
     * Biblioteca (no crear una nueva), porque ReproductorMusical y los
     * paneles de la GUI ya tienen una referencia a este objeto. vaciar()
     * dejar la biblioteca lista para repoblarse con agregarCancion() sin
     * romper esas referencias.
     *
     * Complejidad: O(1) (ArrayList.clear()/Set.clear() no recorren para liberar memoria, solo cortan la referencia interna).
     */
    public void vaciar() {
        canciones.clear();
        favoritas.clear();
    }
}
