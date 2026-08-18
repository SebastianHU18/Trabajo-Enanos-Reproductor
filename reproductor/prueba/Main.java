package prueba;

import modelo.Cancion;
import modos.ModoAlfabetico;

public class Main {

    public static void main(String[] args) {

        // Creamos el modo de reproducción alfabético.
        ModoAlfabetico modo = new ModoAlfabetico();

        /*
         * Se crean 7 canciones en un orden NO alfabético
         * para demostrar que el Árbol Binario de Búsqueda
         * y su recorrido inorden son los encargados
         * de ordenarlas.
         */

        Cancion halo = new Cancion(
                "Halo",
                "Beyonce",
                "I Am... Sasha Fierce",
                261,
                "Pop",
                2008
        );

        Cancion clocks = new Cancion(
                "Clocks",
                "Coldplay",
                "A Rush of Blood to the Head",
                307,
                "Rock",
                2002
        );

        Cancion yellow = new Cancion(
                "Yellow",
                "Coldplay",
                "Parachutes",
                269,
                "Rock",
                2000
        );

        Cancion animals = new Cancion(
                "Animals",
                "Maroon 5",
                "V",
                231,
                "Pop",
                2014
        );

        Cancion fixYou = new Cancion(
                "Fix You",
                "Coldplay",
                "X&Y",
                295,
                "Rock",
                2005
        );

        Cancion vivaLaVida = new Cancion(
                "Viva la Vida",
                "Coldplay",
                "Viva la Vida or Death and All His Friends",
                242,
                "Rock",
                2008
        );

        Cancion zombie = new Cancion(
                "Zombie",
                "The Cranberries",
                "No Need to Argue",
                306,
                "Rock",
                1994
        );

        // Insertamos las canciones.
        modo.agregarCancion(halo);
        modo.agregarCancion(clocks);
        modo.agregarCancion(yellow);
        modo.agregarCancion(animals);
        modo.agregarCancion(fixYou);
        modo.agregarCancion(vivaLaVida);
        modo.agregarCancion(zombie);

        /*
         * PRUEBA DEL RECORRIDO INORDEN.
         */
        System.out.println(
                "===== CANCIONES EN ORDEN ALFABÉTICO ====="
        );

        for (Cancion cancion : modo.listarTodas()) {
            System.out.println(cancion);
        }

        System.out.println();

        System.out.println(
                "Cantidad de canciones: "
                        + modo.cantidadCanciones()
        );

        System.out.println(
                "Canción actual: "
                        + modo.obtenerCancionActual()
        );

        /*
         * PRUEBA DE NAVEGACIÓN HACIA ADELANTE.
         */
        System.out.println();

        System.out.println(
                "===== NAVEGACIÓN HACIA ADELANTE ====="
        );

        for (int i = 0; i < 8; i++) {

            System.out.println(
                    "Actual: "
                            + modo.obtenerCancionActual()
            );

            modo.siguiente();
        }

        /*
         * Se prueba que el modo alfabético NO es circular.
         * Al llegar a la última canción debe permanecer allí.
         */
        System.out.println();

        System.out.println(
                "===== LÍMITE SUPERIOR ====="
        );

        System.out.println(
                "Antes de siguiente: "
                        + modo.obtenerCancionActual()
        );

        modo.siguiente();

        System.out.println(
                "Después de siguiente: "
                        + modo.obtenerCancionActual()
        );

        /*
         * PRUEBA DE NAVEGACIÓN HACIA ATRÁS.
         */
        System.out.println();

        System.out.println(
                "===== NAVEGACIÓN HACIA ATRÁS ====="
        );

        for (int i = 0; i < 8; i++) {

            System.out.println(
                    "Actual: "
                            + modo.obtenerCancionActual()
            );

            modo.anterior();
        }

        /*
         * Al llegar a la primera canción,
         * anterior() debe permanecer en ella.
         */
        System.out.println();

        System.out.println(
                "===== LÍMITE INFERIOR ====="
        );

        System.out.println(
                "Antes de anterior: "
                        + modo.obtenerCancionActual()
        );

        modo.anterior();

        System.out.println(
                "Después de anterior: "
                        + modo.obtenerCancionActual()
        );

        /*
         * PRUEBA DE ELIMINACIÓN CON DOS HIJOS.
         *
         * Halo fue la primera canción insertada,
         * por lo tanto es la raíz del ABB.
         *
         * Debido a los elementos insertados después,
         * tiene subárbol izquierdo y derecho.
         *
         * Su eliminación demuestra el caso más
         * importante del algoritmo de eliminación.
         */
        System.out.println();

        System.out.println(
                "===== ELIMINANDO HALO ====="
        );

        boolean eliminada =
                modo.eliminarCancion(halo);

        System.out.println(
                "¿Se eliminó Halo? "
                        + eliminada
        );

        /*
         * Verificamos que el árbol continúa correctamente
         * ordenado después de la eliminación.
         */
        System.out.println();

        System.out.println(
                "===== ORDEN DESPUÉS DE ELIMINAR ====="
        );

        for (Cancion cancion : modo.listarTodas()) {
            System.out.println(cancion);
        }

        System.out.println();

        System.out.println(
                "Cantidad final: "
                        + modo.cantidadCanciones()
        );

        System.out.println(
                "Canción actual final: "
                        + modo.obtenerCancionActual()
        );
    }
}