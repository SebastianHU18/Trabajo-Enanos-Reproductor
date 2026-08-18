package modos;

import modelo.Cancion;

import java.util.ArrayList;
import java.util.List;

/**
 * Clase de prueba manual para ModoAleatorio, SIN interfaz gráfica todavía.
 * Demuestra por consola:
 *   0. Que cargarCancionesAleatoriamente() efectivamente cambia el orden
 *      respecto al directorio original.
 *   1. Una vuelta completa hacia adelante (regresa a la primera canción
 *      DE LA LISTA, no del directorio original).
 *   2. Una vuelta completa hacia atrás (regresa a la última canción).
 *   3. Que eliminar la canción actual no rompe la navegación posterior.
 */
public class PruebaModoAleatorio {

    public static void main(String[] args) {
        ModoAleatorio modo = new ModoAleatorio();

        // --- Directorio de canciones de ejemplo (orden original, fijo) ---
        List<Cancion> directorio = new ArrayList<>();
        directorio.add(new Cancion("Bohemian Rhapsody", "Queen", "A Night at the Opera", 355, "Rock", 1975));
        directorio.add(new Cancion("Hotel California", "Eagles", "Hotel California", 391, "Rock", 1976));
        directorio.add(new Cancion("Billie Jean", "Michael Jackson", "Thriller", 294, "Pop", 1982));
        directorio.add(new Cancion("Smells Like Teen Spirit", "Nirvana", "Nevermind", 301, "Grunge", 1991));
        directorio.add(new Cancion("Sweet Child O' Mine", "Guns N' Roses", "Appetite for Destruction", 356, "Rock", 1987));

        System.out.println("=== Directorio ORIGINAL (orden de entrada) ===");
        directorio.forEach(System.out::println);

        // --- Carga aleatoria: esto es lo que cumple el requisito del enunciado ---
        modo.cargarCancionesAleatoriamente(directorio);

        System.out.println("\n=== Orden dentro de la lista circular (YA MEZCLADO) ===");
        modo.listarTodas().forEach(System.out::println);
        System.out.println("(vuelve a correr el programa varias veces: el orden debería cambiar cada vez)");

        System.out.println("\nCanción actual: " + modo.obtenerCancionActual());

        // --- 1. Vuelta completa hacia adelante ---
        System.out.println("\n=== Vuelta completa hacia ADELANTE ===");
        Cancion primeraCancion = modo.obtenerCancionActual();
        for (int i = 0; i < modo.cantidadCanciones(); i++) {
            System.out.println("siguiente() -> " + modo.siguiente());
        }
        // Como dimos exactamente "cantidadCanciones" pasos desde la primera,
        // debemos haber vuelto exactamente a ella (la lista es circular).
        System.out.println("¿Volvimos a la primera? " +
                modo.obtenerCancionActual().equals(primeraCancion));

        // --- 2. Vuelta completa hacia atrás desde la primera ---
        System.out.println("\n=== Vuelta completa hacia ATRÁS ===");
        for (int i = 0; i < modo.cantidadCanciones(); i++) {
            System.out.println("anterior() -> " + modo.anterior());
        }
        System.out.println("¿Volvimos a la primera otra vez? " +
                modo.obtenerCancionActual().equals(primeraCancion));

        // --- 3. Eliminar la canción actual y verificar que la navegación sigue viva ---
        System.out.println("\n=== Eliminar la canción actual ===");
        System.out.println("Canción actual antes de eliminar: " + modo.obtenerCancionActual());
        modo.eliminarCancion(modo.obtenerCancionActual());
        System.out.println("Canción actual después de eliminar (debe ser la siguiente): "
                + modo.obtenerCancionActual());
        System.out.println("Canciones restantes: " + modo.cantidadCanciones());

        System.out.println("\nNavegando después de eliminar:");
        System.out.println("siguiente() -> " + modo.siguiente());
        System.out.println("anterior()  -> " + modo.anterior());

        // --- Caso extra: reducir hasta dejar una sola canción ---
        System.out.println("\n=== Caso límite: una sola canción ===");
        while (modo.cantidadCanciones() > 1) {
            modo.eliminarCancion(modo.obtenerCancionActual());
        }
        System.out.println("Queda: " + modo.obtenerCancionActual() + " (total: " + modo.cantidadCanciones() + ")");
        System.out.println("siguiente() con una sola canción -> " + modo.siguiente());
        System.out.println("anterior() con una sola canción  -> " + modo.anterior());
        System.out.println("(No debe lanzar excepción, y debe devolver siempre la misma canción)");
    }
}