package pruebas;

import controlador.Biblioteca;
import modelo.Cancion;
import modos.ModoOrdenLlegada;

import java.util.List;

/**
 * Prueba aislada (sin interfaz gráfica) de la parte de Sebastián:
 * Biblioteca + ColaSimple/ModoOrdenLlegada.
 *
 * Se ejecuta con un main() normal y corriente; todo se verifica leyendo
 * los prints en consola. Cubre el camino feliz de cada operación y
 * también los casos borde pedidos: cola vacía, canción que no existe al
 * buscar/eliminar/calificar, y calificación fuera de rango.
 */
public class PruebaSebastian {

    public static void main(String[] args) {

        // ---------------------------------------------------------------
        // 0. Datos de ejemplo: 6 canciones
        // ---------------------------------------------------------------
        Cancion c1 = new Cancion("Bohemian Rhapsody", "Queen", "A Night at the Opera", 355, "Rock", 1975);
        Cancion c2 = new Cancion("Blinding Lights", "The Weeknd", "After Hours", 200, "Synth-pop", 2020);
        Cancion c3 = new Cancion("Come As You Are", "Nirvana", "Nevermind", 219, "Grunge", 1991);
        Cancion c4 = new Cancion("Idioteque", "Radiohead", "Kid A", 259, "Electronic", 2000);
        Cancion c5 = new Cancion("La Vida Es Un Carnaval", "Celia Cruz", "Mi Vida Es Cantar", 240, "Salsa", 1998);
        Cancion c6 = new Cancion("No Woman No Cry", "Bob Marley", "Natty Dread", 259, "Reggae", 1974);

        System.out.println("=========================================================");
        System.out.println(" PARTE 1: PRUEBA DE Biblioteca (CRUD general)");
        System.out.println("=========================================================");

        Biblioteca biblioteca = new Biblioteca();
        biblioteca.agregarCancion(c1);
        biblioteca.agregarCancion(c2);
        biblioteca.agregarCancion(c3);
        biblioteca.agregarCancion(c4);
        biblioteca.agregarCancion(c5);
        biblioteca.agregarCancion(c6);

        System.out.println("\n-- Agregar --");
        System.out.println("Canciones agregadas: " + biblioteca.tamano() + " (esperado: 6)");
        imprimirLista("Biblioteca completa", biblioteca.listarTodas());

        System.out.println("\n-- Buscar por nombre (parcial, sin distinguir mayúsculas) --");
        imprimirLista("Buscar 'a' (debe encontrar varias)", biblioteca.buscarPorNombre("a"));
        imprimirLista("Buscar 'BLINDING' en mayúsculas", biblioteca.buscarPorNombre("BLINDING"));
        imprimirLista("[CASO BORDE] Buscar 'zzz_no_existe'", biblioteca.buscarPorNombre("zzz_no_existe"));

        System.out.println("\n-- Calificar --");
        boolean calificoOk = biblioteca.calificarCancion(c1, 95);
        System.out.println("Calificar c1 (Bohemian Rhapsody) con 95 -> " + calificoOk
                + " | calificación actual: " + c1.getCalificacion());

        Cancion inexistente = new Cancion("No Existe", "Nadie", "Ninguno", 100, "N/A", 2000);
        boolean calificoInexistente = biblioteca.calificarCancion(inexistente, 50);
        System.out.println("[CASO BORDE] Calificar canción que no existe -> " + calificoInexistente
                + " (esperado: false)");

        System.out.println("[CASO BORDE] Calificar con valor fuera de rango (150):");
        try {
            biblioteca.calificarCancion(c2, 150);
            System.out.println("  ERROR: no debería llegar aquí");
        } catch (IllegalArgumentException e) {
            System.out.println("  Se lanzó IllegalArgumentException correctamente -> " + e.getMessage());
        }

        System.out.println("\n-- Editar --");
        Cancion c3Actualizada = new Cancion("Come As You Are (Remasterizado)", "Nirvana", "Nevermind (Deluxe)", 220, "Grunge", 1991);
        boolean editoOk = biblioteca.editarCancion(c3, c3Actualizada);
        System.out.println("Editar c3 -> " + editoOk + " | nuevo nombre en biblioteca: "
                + buscarPrimeraPorArtista(biblioteca, "Nirvana"));

        boolean editoInexistente = biblioteca.editarCancion(inexistente, c3Actualizada);
        System.out.println("[CASO BORDE] Editar canción que no existe -> " + editoInexistente
                + " (esperado: false)");

        System.out.println("\n-- Eliminar --");
        boolean eliminoOk = biblioteca.eliminarCancion(c6); // No Woman No Cry
        System.out.println("Eliminar c6 (No Woman No Cry) -> " + eliminoOk
                + " | tamaño biblioteca ahora: " + biblioteca.tamano() + " (esperado: 5)");

        boolean eliminoInexistente = biblioteca.eliminarCancion(inexistente);
        System.out.println("[CASO BORDE] Eliminar canción que no existe -> " + eliminoInexistente
                + " (esperado: false)");

        imprimirLista("Biblioteca final", biblioteca.listarTodas());

        // ---------------------------------------------------------------
        // PARTE 2: ModoOrdenLlegada (cola FIFO)
        // ---------------------------------------------------------------
        System.out.println("\n=========================================================");
        System.out.println(" PARTE 2: PRUEBA DE ModoOrdenLlegada (ColaSimple FIFO)");
        System.out.println("=========================================================");

        // Se usan canciones nuevas e independientes de la biblioteca de
        // arriba, para dejar claro que el modo es una estructura separada
        // (recordar: la decisión de arquitectura del equipo es que cada
        // modo se reconstruye a partir de la biblioteca al seleccionarlo;
        // acá se prueba el modo de forma aislada, como pide el enunciado).
        ModoOrdenLlegada modo = new ModoOrdenLlegada();

        System.out.println("\n-- Estado inicial --");
        System.out.println("[CASO BORDE] ¿Está vacío antes de agregar algo? " + modo.estaVacio() + " (esperado: true)");
        System.out.println("[CASO BORDE] obtenerCancionActual() antes de reproducir nada: "
                + modo.obtenerCancionActual() + " (esperado: null)");

        System.out.println("\n-- Agregar canciones en un orden específico --");
        Cancion o1 = new Cancion("Primera en llegar", "Artista A", "Album A", 180, "Pop", 2010);
        Cancion o2 = new Cancion("Segunda en llegar", "Artista B", "Album B", 200, "Rock", 2015);
        Cancion o3 = new Cancion("Tercera en llegar", "Artista C", "Album C", 190, "Jazz", 2018);
        Cancion o4 = new Cancion("Cuarta en llegar", "Artista D", "Album D", 210, "Blues", 2020);
        modo.agregarCancion(o1);
        modo.agregarCancion(o2);
        modo.agregarCancion(o3);
        modo.agregarCancion(o4);
        System.out.println("Cantidad en cola: " + modo.cantidadCanciones() + " (esperado: 4)");
        imprimirLista("Orden de la cola (listarTodas, sin modificarla)", modo.listarTodas());
        System.out.println("Cantidad tras listarTodas (debe seguir igual): " + modo.cantidadCanciones() + " (esperado: 4)");

        System.out.println("\n-- Reproducir con siguiente() y verificar orden FIFO --");
        Cancion actual1 = modo.siguiente();
        System.out.println("siguiente() #1 -> " + actual1 + " (esperado: Primera en llegar)");
        System.out.println("obtenerCancionActual() -> " + modo.obtenerCancionActual());

        Cancion actual2 = modo.siguiente();
        System.out.println("siguiente() #2 -> " + actual2 + " (esperado: Segunda en llegar)");

        System.out.println("Cantidad restante en cola: " + modo.cantidadCanciones() + " (esperado: 2)");

        System.out.println("\n-- Eliminar una canción que aún no se ha reproducido --");
        boolean elimino = modo.eliminarCancion(o4); // "Cuarta en llegar"
        System.out.println("Eliminar 'Cuarta en llegar' -> " + elimino + " (esperado: true)");
        imprimirLista("Cola tras eliminar", modo.listarTodas());

        System.out.println("\n[CASO BORDE] Eliminar una canción que no existe en la cola:");
        boolean eliminoNoExiste = modo.eliminarCancion(inexistente);
        System.out.println("  -> " + eliminoNoExiste + " (esperado: false)");

        System.out.println("\n-- Vaciar la cola completamente --");
        Cancion actual3 = modo.siguiente();
        System.out.println("siguiente() #3 -> " + actual3 + " (esperado: Tercera en llegar)");
        System.out.println("¿Cola vacía ahora? " + modo.estaVacio() + " (esperado: true)");

        System.out.println("\n[CASO BORDE] Llamar siguiente() con la cola ya vacía:");
        Cancion actual4 = modo.siguiente();
        System.out.println("  siguiente() -> " + actual4 + " (esperado: null)");
        System.out.println("  obtenerCancionActual() -> " + modo.obtenerCancionActual() + " (esperado: null)");
        System.out.println("  ¿Sigue vacía? " + modo.estaVacio() + " (esperado: true)");

        System.out.println("\n=========================================================");
        System.out.println(" FIN DE LA PRUEBA — revisar que todos los valores obtenidos");
        System.out.println(" coincidan con los valores esperados anotados en cada línea.");
        System.out.println("=========================================================");
    }

    private static void imprimirLista(String titulo, List<Cancion> lista) {
        System.out.println(titulo + " (" + lista.size() + "):");
        if (lista.isEmpty()) {
            System.out.println("  (vacía)");
        }
        for (Cancion c : lista) {
            System.out.println("  - " + c);
        }
    }

    private static Cancion buscarPrimeraPorArtista(Biblioteca biblioteca, String artista) {
        for (Cancion c : biblioteca.listarTodas()) {
            if (c.getArtista().equalsIgnoreCase(artista)) {
                return c;
            }
        }
        return null;
    }
}
