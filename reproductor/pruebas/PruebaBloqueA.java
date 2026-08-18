package pruebas;

import controlador.Biblioteca;
import controlador.PersistenciaBiblioteca;
import controlador.ReproductorMusical;
import controlador.TipoModo;
import estructuras.Pila;
import modelo.Cancion;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

/**
 * Prueba del Bloque A (Fases 1+2+3 de las funcionalidades adicionales):
 * Filtros, Favoritas, Pila, Persistencia y ReproductorMusical (con
 * Historial y Estadísticas). Cada pieza se prueba primero AISLADA y
 * luego en conjunto, con casos borde, igual que se hizo con Biblioteca
 * y ModoOrdenLlegada al principio del proyecto.
 */
public class PruebaBloqueA {

    public static void main(String[] args) throws IOException, ClassNotFoundException {

        probarFiltros();
        probarFavoritas();
        probarPila();
        probarPersistencia();
        probarReproductorMusical();

        System.out.println("\n=========================================================");
        System.out.println(" FIN DE LA PRUEBA DEL BLOQUE A — revisar que todos los");
        System.out.println(" valores coincidan con lo anotado como esperado.");
        System.out.println("=========================================================");
    }

    // =========================================================
    // FILTROS
    // =========================================================
    private static void probarFiltros() {
        System.out.println("=========================================================");
        System.out.println(" FILTROS (Biblioteca.buscarPorArtista/Genero/Album)");
        System.out.println("=========================================================");

        Biblioteca biblioteca = new Biblioteca();
        biblioteca.agregarCancion(new Cancion("Bohemian Rhapsody", "Queen", "A Night at the Opera", 355, "Rock", 1975));
        biblioteca.agregarCancion(new Cancion("Don't Stop Me Now", "Queen", "Jazz", 210, "Rock", 1978));
        biblioteca.agregarCancion(new Cancion("Billie Jean", "Michael Jackson", "Thriller", 294, "Pop", 1982));
        biblioteca.agregarCancion(new Cancion("Blinding Lights", "The Weeknd", "After Hours", 200, "Synth-pop", 2020));

        System.out.println("Buscar por artista 'queen' (minúsculas): " + biblioteca.buscarPorArtista("queen").size() + " (esperado: 2)");
        System.out.println("Buscar por género 'pop' (parcial): " + biblioteca.buscarPorGenero("pop").size() + " (esperado: 3, incluye Pop y Synth-pop)");
        System.out.println("Buscar por álbum 'Jazz': " + biblioteca.buscarPorAlbum("Jazz").size() + " (esperado: 1)");
        System.out.println("[CASO BORDE] Buscar por artista inexistente 'nadie': " + biblioteca.buscarPorArtista("nadie").size() + " (esperado: 0)");
    }

    // =========================================================
    // FAVORITAS
    // =========================================================
    private static void probarFavoritas() {
        System.out.println("\n=========================================================");
        System.out.println(" FAVORITAS (Biblioteca.marcar/desmarcar/esFavorita/listarFavoritas)");
        System.out.println("=========================================================");

        Biblioteca biblioteca = new Biblioteca();
        Cancion halo = new Cancion("Halo", "Beyonce", "I Am... Sasha Fierce", 261, "Pop", 2008);
        Cancion zombie = new Cancion("Zombie", "The Cranberries", "No Need to Argue", 306, "Rock", 1994);
        biblioteca.agregarCancion(halo);
        biblioteca.agregarCancion(zombie);

        System.out.println("Marcar 'Halo' como favorita: " + biblioteca.marcarFavorita(halo) + " (esperado: true)");
        System.out.println("[CASO BORDE] Volver a marcar 'Halo' (ya era favorita): " + biblioteca.marcarFavorita(halo) + " (esperado: false, sin cambio)");
        System.out.println("¿'Halo' es favorita? " + biblioteca.esFavorita(halo) + " (esperado: true)");
        System.out.println("¿'Zombie' es favorita? " + biblioteca.esFavorita(zombie) + " (esperado: false)");

        Cancion inexistente = new Cancion("No Existe", "Nadie", "Ninguno", 100, "N/A", 2000);
        System.out.println("[CASO BORDE] Marcar como favorita una canción que NO está en la biblioteca: "
                + biblioteca.marcarFavorita(inexistente) + " (esperado: false)");

        System.out.println("Listar favoritas: " + biblioteca.listarFavoritas().size() + " (esperado: 1)");

        System.out.println("[CASO BORDE] Desmarcar una canción que no era favorita ('Zombie'): "
                + biblioteca.desmarcarFavorita(zombie) + " (esperado: false)");
        System.out.println("Desmarcar 'Halo': " + biblioteca.desmarcarFavorita(halo) + " (esperado: true)");
        System.out.println("Listar favoritas tras desmarcar: " + biblioteca.listarFavoritas().size() + " (esperado: 0)");

        System.out.println("\n-- Caso especial: eliminar de la biblioteca una canción favorita --");
        biblioteca.marcarFavorita(zombie);
        System.out.println("¿'Zombie' es favorita ahora? " + biblioteca.esFavorita(zombie) + " (esperado: true)");
        biblioteca.eliminarCancion(zombie);
        System.out.println("Se eliminó 'Zombie' de la biblioteca. ¿Sigue en favoritas? "
                + biblioteca.esFavorita(zombie) + " (esperado: false, no debe quedar huérfana)");
    }

    // =========================================================
    // PILA (estructura aislada)
    // =========================================================
    private static void probarPila() {
        System.out.println("\n=========================================================");
        System.out.println(" PILA<T> (estructura aislada, para el Historial)");
        System.out.println("=========================================================");

        Pila<String> pila = new Pila<>();
        System.out.println("[CASO BORDE] ¿Está vacía al crearse? " + pila.estaVacia() + " (esperado: true)");

        pila.apilar("A");
        pila.apilar("B");
        pila.apilar("C");
        System.out.println("Tamaño tras apilar A, B, C: " + pila.tamano() + " (esperado: 3)");
        System.out.println("verTope(): " + pila.verTope() + " (esperado: C, el último apilado)");
        System.out.println("listarSinModificar(): " + pila.listarSinModificar() + " (esperado: [C, B, A])");
        System.out.println("Tamaño tras listar (no debió cambiar): " + pila.tamano() + " (esperado: 3)");

        System.out.println("desapilar(): " + pila.desapilar() + " (esperado: C)");
        System.out.println("desapilar(): " + pila.desapilar() + " (esperado: B)");
        System.out.println("Tamaño restante: " + pila.tamano() + " (esperado: 1)");

        pila.desapilar();
        System.out.println("¿Vacía tras desapilar todo? " + pila.estaVacia() + " (esperado: true)");

        System.out.println("[CASO BORDE] desapilar() con la pila vacía:");
        try {
            pila.desapilar();
            System.out.println("  ERROR: no debería llegar aquí");
        } catch (NoSuchElementException e) {
            System.out.println("  Se lanzó NoSuchElementException correctamente -> " + e.getMessage());
        }

        System.out.println("[CASO BORDE] verTope() con la pila vacía:");
        try {
            pila.verTope();
            System.out.println("  ERROR: no debería llegar aquí");
        } catch (NoSuchElementException e) {
            System.out.println("  Se lanzó NoSuchElementException correctamente -> " + e.getMessage());
        }
    }

    // =========================================================
    // PERSISTENCIA (Serializable)
    // =========================================================
    private static void probarPersistencia() throws IOException, ClassNotFoundException {
        System.out.println("\n=========================================================");
        System.out.println(" PERSISTENCIA (PersistenciaBiblioteca, Serializable)");
        System.out.println("=========================================================");

        String rutaArchivo = System.getProperty("java.io.tmpdir") + File.separator + "prueba_biblioteca_bloqueA.dat";
        File archivoPrueba = new File(rutaArchivo);
        if (archivoPrueba.exists()) {
            archivoPrueba.delete(); // aseguramos partir de un estado limpio
        }

        System.out.println("[CASO BORDE] Cargar desde un archivo que todavía NO existe:");
        Biblioteca bibliotecaVacia = PersistenciaBiblioteca.cargar(rutaArchivo);
        System.out.println("  Tamaño de la biblioteca cargada: " + bibliotecaVacia.tamano() + " (esperado: 0, sin lanzar excepción)");

        Biblioteca original = new Biblioteca();
        Cancion c1 = new Cancion("Bohemian Rhapsody", "Queen", "A Night at the Opera", 355, "Rock", 1975);
        Cancion c2 = new Cancion("Halo", "Beyonce", "I Am... Sasha Fierce", 261, "Pop", 2008);
        original.agregarCancion(c1);
        original.agregarCancion(c2);
        original.calificarCancion(c1, 95);
        original.marcarFavorita(c2);

        System.out.println("\nGuardando biblioteca (2 canciones, 1 calificada, 1 favorita) en: " + rutaArchivo);
        PersistenciaBiblioteca.guardar(original, rutaArchivo);
        System.out.println("¿El archivo existe tras guardar? " + archivoPrueba.exists() + " (esperado: true)");

        Biblioteca recuperada = PersistenciaBiblioteca.cargar(rutaArchivo);
        System.out.println("\nBiblioteca recuperada del archivo:");
        System.out.println("Tamaño: " + recuperada.tamano() + " (esperado: 2)");

        Cancion recuperadaC1 = recuperada.buscarPorNombre("Bohemian Rhapsody").get(0);
        System.out.println("Calificación de 'Bohemian Rhapsody' recuperada: " + recuperadaC1.getCalificacion() + " (esperado: 95)");

        Cancion recuperadaC2 = recuperada.buscarPorNombre("Halo").get(0);
        System.out.println("¿'Halo' sigue marcada como favorita tras recuperar? "
                + recuperada.esFavorita(recuperadaC2) + " (esperado: true)");

        System.out.println("\nSobrescribiendo el archivo con una biblioteca distinta (1 canción)...");
        Biblioteca segunda = new Biblioteca();
        segunda.agregarCancion(new Cancion("Zombie", "The Cranberries", "No Need to Argue", 306, "Rock", 1994));
        PersistenciaBiblioteca.guardar(segunda, rutaArchivo);
        Biblioteca recuperadaSegunda = PersistenciaBiblioteca.cargar(rutaArchivo);
        System.out.println("Tamaño tras sobrescribir y recargar: " + recuperadaSegunda.tamano() + " (esperado: 1)");

        archivoPrueba.delete(); // limpieza del archivo de prueba
        System.out.println("\nArchivo de prueba eliminado (limpieza).");
    }

    // =========================================================
    // REPRODUCTOR MUSICAL (ReproductorMusical + Historial + Estadísticas)
    // =========================================================
    private static void probarReproductorMusical() {
        System.out.println("\n=========================================================");
        System.out.println(" REPRODUCTOR MUSICAL (cambiarModo, Historial, Estadísticas)");
        System.out.println("=========================================================");

        Biblioteca biblioteca = new Biblioteca();
        Cancion c1 = new Cancion("Clocks", "Coldplay", "A Rush of Blood to the Head", 307, "Rock", 2002);
        Cancion c2 = new Cancion("Yellow", "Coldplay", "Parachutes", 269, "Rock", 2000);
        Cancion c3 = new Cancion("Halo", "Beyonce", "I Am... Sasha Fierce", 261, "Pop", 2008);
        biblioteca.agregarCancion(c1);
        biblioteca.agregarCancion(c2);
        biblioteca.agregarCancion(c3);

        ReproductorMusical reproductor = new ReproductorMusical(biblioteca);

        System.out.println("[CASO BORDE] Llamar siguiente() sin haber seleccionado un modo todavía:");
        try {
            reproductor.siguiente();
            System.out.println("  ERROR: no debería llegar aquí");
        } catch (IllegalStateException e) {
            System.out.println("  Se lanzó IllegalStateException correctamente -> " + e.getMessage());
        }

        System.out.println("\n-- Modo ORDEN_LLEGADA --");
        reproductor.cambiarModo(TipoModo.ORDEN_LLEGADA);
        System.out.println("¿Puede retroceder en este modo? " + reproductor.puedeRetroceder() + " (esperado: false)");
        System.out.println("siguiente() -> " + reproductor.siguiente() + " (esperado: Clocks)");
        System.out.println("siguiente() -> " + reproductor.siguiente() + " (esperado: Yellow)");

        System.out.println("[CASO BORDE] Intentar anterior() en un modo que no lo permite:");
        try {
            reproductor.anterior();
            System.out.println("  ERROR: no debería llegar aquí");
        } catch (UnsupportedOperationException e) {
            System.out.println("  Se lanzó UnsupportedOperationException correctamente -> " + e.getMessage());
        }

        System.out.println("\n-- Cambiar a modo ALFABETICO (el historial NO debe reiniciarse) --");
        reproductor.cambiarModo(TipoModo.ALFABETICO);
        System.out.println("¿Puede retroceder en este modo? " + reproductor.puedeRetroceder() + " (esperado: true)");
        System.out.println("Reproducciones acumuladas hasta ahora: " + reproductor.cantidadReproducciones() + " (esperado: 2, se conservan)");

        // Orden alfabético de [Clocks, Yellow, Halo] es [Clocks, Halo, Yellow].
        // ModoAlfabetico arranca con posicionActual=0 (Clocks), y siguiente()
        // SIEMPRE avanza al menos una posición antes de devolver (confirmado
        // en la prueba de integración con Samuel), así que el primer
        // siguiente() aquí da Halo (índice 1), no Clocks (índice 0).
        System.out.println("siguiente() -> " + reproductor.siguiente() + " (esperado: Halo, índice 1 del orden alfabético)");
        System.out.println("anterior()  -> " + reproductor.anterior() + " (esperado: Clocks, retrocede al índice 0)");

        System.out.println("\n-- Historial completo (más reciente primero) --");
        List<Cancion> historial = reproductor.obtenerHistorial();
        for (Cancion c : historial) {
            System.out.println("  - " + c);
        }
        System.out.println("Cantidad total en historial: " + reproductor.cantidadReproducciones() + " (esperado: 4)");

        System.out.println("\n-- Estadísticas de reproducción --");
        Map<Cancion, Integer> estadisticas = reproductor.obtenerEstadisticas();
        System.out.println("Veces reproducida 'Clocks': " + estadisticas.get(c1) + " (esperado: 2 — sonó en orden de llegada y otra vez al retroceder en alfabético)");
        System.out.println("Veces reproducida 'Yellow': " + estadisticas.get(c2) + " (esperado: 1)");
        System.out.println("Veces reproducida 'Halo': " + estadisticas.get(c3) + " (esperado: 1)");
        System.out.println("Canción más reproducida: " + reproductor.cancionMasReproducida() + " (esperado: Clocks, único con 2 reproducciones)");

        System.out.println("\n-- Cambiar a modo ALEATORIO y vaciar la biblioteca para probar el caso borde --");
        Biblioteca bibliotecaVacia = new Biblioteca();
        ReproductorMusical reproductorVacio = new ReproductorMusical(bibliotecaVacia);
        reproductorVacio.cambiarModo(TipoModo.ORDEN_LLEGADA);
        System.out.println("[CASO BORDE] siguiente() con la biblioteca vacía: " + reproductorVacio.siguiente() + " (esperado: null)");
        System.out.println("¿Se registró algo en el historial? " + reproductorVacio.cantidadReproducciones() + " (esperado: 0, null no se registra)");
        System.out.println("Canción más reproducida sin haber reproducido nada: " + reproductorVacio.cancionMasReproducida() + " (esperado: null)");
    }
}
