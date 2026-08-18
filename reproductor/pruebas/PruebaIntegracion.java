package pruebas;

import controlador.Biblioteca;
import modelo.Cancion;
import modos.IModoReproduccion;
import modos.INavegableBidireccional;
import modos.ModoAleatorio;
import modos.ModoAlfabetico;
import modos.ModoOrdenLlegada;

import java.util.ArrayList;
import java.util.List;

/**
 * Prueba de integración entre las tres partes individuales del equipo:
 * Biblioteca + ModoOrdenLlegada (Sebastián), ModoAlfabetico (Samuel) y
 * ModoAleatorio (Tomás), corriendo las tres en el mismo programa, en el
 * mismo ambiente de compilación.
 *
 * El objetivo es demostrar en la práctica la decisión de arquitectura
 * del equipo (documentada en el resumen de planeación): Biblioteca es
 * la única fuente de verdad, y cada modo se CONSTRUYE a partir de ella
 * al momento de seleccionarlo. Como ReproductorMusical (la clase de
 * integración final, que todavía no se construye en esta entrega) solo
 * va a conocer IModoReproduccion, este main demuestra que los tres modos
 * ya son intercambiables entre sí sin que el código que los usa necesite
 * saber si por dentro hay una cola, un árbol o una lista circular doble.
 */
public class PruebaIntegracion {

    public static void main(String[] args) {

        System.out.println("=========================================================");
        System.out.println(" INTEGRACIÓN: Biblioteca + ModoOrdenLlegada (Sebastián)");
        System.out.println("                + ModoAlfabetico (Samuel)");
        System.out.println("                + ModoAleatorio (Tomás)");
        System.out.println("=========================================================");

        // -----------------------------------------------------------
        // 1. Una única Biblioteca compartida, con canciones desordenadas
        //    a propósito para que se note que cada modo las organiza
        //    de forma distinta (una por orden de llegada, otra alfabética).
        // -----------------------------------------------------------
        Biblioteca biblioteca = new Biblioteca();
        biblioteca.agregarCancion(new Cancion("Zombie", "The Cranberries", "No Need to Argue", 306, "Rock", 1994));
        biblioteca.agregarCancion(new Cancion("Halo", "Beyonce", "I Am... Sasha Fierce", 261, "Pop", 2008));
        biblioteca.agregarCancion(new Cancion("Clocks", "Coldplay", "A Rush of Blood to the Head", 307, "Rock", 2002));
        biblioteca.agregarCancion(new Cancion("Animals", "Maroon 5", "V", 231, "Pop", 2014));
        biblioteca.agregarCancion(new Cancion("Yellow", "Coldplay", "Parachutes", 269, "Rock", 2000));
        biblioteca.agregarCancion(new Cancion("Fix You", "Coldplay", "X&Y", 295, "Rock", 2005));

        System.out.println("\n-- Biblioteca compartida (orden de inserción original) --");
        for (Cancion c : biblioteca.listarTodas()) {
            System.out.println("  - " + c);
        }
        System.out.println("Total en biblioteca: " + biblioteca.tamano());

        // -----------------------------------------------------------
        // 2. Se construye cada modo a partir de la MISMA biblioteca,
        //    reproduciendo exactamente lo que hará ReproductorMusical
        //    cuando el usuario elija un modo desde la interfaz.
        // -----------------------------------------------------------
        ModoOrdenLlegada modoLlegada = new ModoOrdenLlegada();
        ModoAlfabetico modoAlfabetico = new ModoAlfabetico();
        for (Cancion c : biblioteca.listarTodas()) {
            modoLlegada.agregarCancion(c);
            modoAlfabetico.agregarCancion(c);
        }

        // ModoAleatorio se puebla con cargarCancionesAleatoriamente(), el
        // método que Tomás documentó como el que realmente cumple el
        // requisito de "orden completamente aleatorio" (baraja con
        // Fisher-Yates antes de insertar). Usar agregarCancion() en un
        // for, como con los otros dos modos, NO probaría nada del
        // comportamiento aleatorio — solo insertaría en el mismo orden
        // de la Biblioteca.
        ModoAleatorio modoAleatorio = new ModoAleatorio();
        modoAleatorio.cargarCancionesAleatoriamente(biblioteca.listarTodas());

        // -----------------------------------------------------------
        // 3. PRUEBA DE POLIMORFISMO: se guardan los tres modos en una
        //    lista de IModoReproduccion y se recorren con el MISMO
        //    código, sin que este bloque sepa (ni necesite saber) que
        //    uno es una cola hecha a mano, otro un árbol binario de
        //    búsqueda con un cursor sobre su recorrido inorden, y el
        //    tercero una lista circular doblemente enlazada.
        // -----------------------------------------------------------
        List<IModoReproduccion> modosDisponibles = new ArrayList<>();
        modosDisponibles.add(modoLlegada);
        modosDisponibles.add(modoAlfabetico);
        modosDisponibles.add(modoAleatorio);

        System.out.println("\n-- Orden en que ModoAleatorio quedó cargado (mezclado con Fisher-Yates) --");
        for (Cancion c : modoAleatorio.listarTodas()) {
            System.out.println("  - " + c);
        }

        System.out.println("\n=========================================================");
        System.out.println(" PRUEBA DE POLIMORFISMO (mismo código, tres estructuras distintas)");
        System.out.println("=========================================================");

        for (IModoReproduccion modo : modosDisponibles) {
            probarModoPolimorficamente(modo);
        }

        // -----------------------------------------------------------
        // 4. PRUEBA DE INDEPENDENCIA: la arquitectura del equipo dice
        //    que cada modo, una vez construido, NO debe verse afectado
        //    por cambios posteriores en la Biblioteca (son estructuras
        //    separadas, reconstruidas solo al volver a seleccionar el
        //    modo). Se construyen dos modos NUEVOS y frescos para esta
        //    prueba (a propósito distintos de modoLlegada/modoAlfabetico
        //    de arriba, que ya avanzaron con siguiente() en la prueba de
        //    polimorfismo: en una cola FIFO, avanzar consume canciones,
        //    así que reusar esos mismos objetos aquí daría un falso
        //    positivo de "independencia" cuando en realidad sería solo
        //    consumo normal de la cola). Se elimina una canción de la
        //    Biblioteca y se confirma que estos modos recién construidos,
        //    que nunca fueron tocados con siguiente(), la conservan.
        // -----------------------------------------------------------
        System.out.println("\n=========================================================");
        System.out.println(" PRUEBA DE INDEPENDENCIA (Biblioteca vs. modos ya construidos)");
        System.out.println("=========================================================");

        ModoOrdenLlegada llegadaIndependencia = new ModoOrdenLlegada();
        ModoAlfabetico alfabeticoIndependencia = new ModoAlfabetico();
        ModoAleatorio aleatorioIndependencia = new ModoAleatorio();
        for (Cancion c : biblioteca.listarTodas()) {
            llegadaIndependencia.agregarCancion(c);
            alfabeticoIndependencia.agregarCancion(c);
            aleatorioIndependencia.agregarCancion(c);
        }

        Cancion zombie = new Cancion("Zombie", "The Cranberries", "No Need to Argue", 306, "Rock", 1994);
        boolean eliminadaDeBiblioteca = biblioteca.eliminarCancion(zombie);
        System.out.println("¿Se eliminó 'Zombie' de la Biblioteca? " + eliminadaDeBiblioteca
                + " (tamaño biblioteca ahora: " + biblioteca.tamano() + ", esperado: 5)");

        boolean sigueEnLlegada = llegadaIndependencia.listarTodas().contains(zombie);
        boolean sigueEnAlfabetico = alfabeticoIndependencia.listarTodas().contains(zombie);
        boolean sigueEnAleatorio = aleatorioIndependencia.listarTodas().contains(zombie);
        System.out.println("¿'Zombie' sigue en ModoOrdenLlegada (ya construido, nunca avanzado)? " + sigueEnLlegada + " (esperado: true)");
        System.out.println("¿'Zombie' sigue en ModoAlfabetico (ya construido)? " + sigueEnAlfabetico + " (esperado: true)");
        System.out.println("¿'Zombie' sigue en ModoAleatorio (ya construido)? " + sigueEnAleatorio + " (esperado: true)");
        System.out.println("Esto confirma la decisión de arquitectura del equipo: los modos ya");
        System.out.println("construidos son independientes de la Biblioteca hasta que se vuelvan");
        System.out.println("a reconstruir a partir de ella (por ejemplo, al reseleccionar el modo).");

        // -----------------------------------------------------------
        // 5. PRUEBA CRUZADA: una canción agregada a la Biblioteca
        //    DESPUÉS de construir los modos no aparece automáticamente
        //    en ellos (mismo principio, en la dirección contraria).
        // -----------------------------------------------------------
        Cancion nueva = new Cancion("Paradise", "Coldplay", "Mylo Xyloto", 278, "Rock", 2011);
        biblioteca.agregarCancion(nueva);
        System.out.println("\nSe agregó 'Paradise' a la Biblioteca DESPUÉS de construir los modos.");
        System.out.println("¿Aparece en ModoOrdenLlegada? " + llegadaIndependencia.listarTodas().contains(nueva) + " (esperado: false)");
        System.out.println("¿Aparece en ModoAlfabetico? " + alfabeticoIndependencia.listarTodas().contains(nueva) + " (esperado: false)");
        System.out.println("¿Aparece en ModoAleatorio? " + aleatorioIndependencia.listarTodas().contains(nueva) + " (esperado: false)");
        System.out.println("¿Aparece en Biblioteca.listarTodas()? " + biblioteca.listarTodas().contains(nueva) + " (esperado: true)");

        // -----------------------------------------------------------
        // 6. CASO ESPECIAL DE ModoAleatorio: eliminar la canción donde
        //    está el cursor debe reubicarlo en la siguiente, sin romper
        //    la navegación posterior (documentado en su sustentación).
        //    Se prueba aparte porque es una particularidad propia de su
        //    estructura (cursor como nodo), no algo que compartan los
        //    otros dos modos.
        // -----------------------------------------------------------
        System.out.println("\n=========================================================");
        System.out.println(" CASO ESPECIAL: eliminar la canción actual en ModoAleatorio");
        System.out.println("=========================================================");
        Cancion actualAntes = modoAleatorio.obtenerCancionActual();
        System.out.println("Canción actual antes de eliminar: " + actualAntes);
        modoAleatorio.eliminarCancion(actualAntes);
        System.out.println("Canción actual después de eliminar (cursor reubicado): " + modoAleatorio.obtenerCancionActual());
        System.out.println("¿Sigue funcionando siguiente() después? " + modoAleatorio.siguiente());

        System.out.println("\n=========================================================");
        System.out.println(" FIN DE LA INTEGRACIÓN — las partes de Sebastián, Samuel y Tomás");
        System.out.println(" compilan y corren juntas en el mismo programa sin conflictos.");
        System.out.println("=========================================================");
    }

    /**
     * Ejercita un modo de reproducción usando ÚNICAMENTE los métodos de
     * IModoReproduccion (más una verificación opcional de
     * INavegableBidireccional), sin ningún conocimiento de si por dentro
     * hay una ColaSimple o un ArbolBinarioBusqueda. Esto es exactamente
     * lo que hará ReproductorMusical en la fase de integración final.
     */
    private static void probarModoPolimorficamente(IModoReproduccion modo) {
        System.out.println("\n-- Modo: " + modo.getClass().getSimpleName() + " --");
        System.out.println("Cantidad de canciones: " + modo.cantidadCanciones());
        System.out.println("¿Está vacío? " + modo.estaVacio());

        System.out.println("Orden que expone este modo:");
        for (Cancion c : modo.listarTodas()) {
            System.out.println("  - " + c);
        }

        System.out.println("Avanzando 3 veces con siguiente():");
        for (int i = 0; i < 3; i++) {
            System.out.println("  siguiente() -> " + modo.siguiente());
        }

        // instanceof decide en tiempo de ejecución si el botón "Anterior"
        // debe habilitarse en la interfaz — la misma lógica que usará
        // ReproductorMusical más adelante.
        if (modo instanceof INavegableBidireccional) {
            System.out.println("Este modo SÍ implementa INavegableBidireccional (botón 'Anterior' habilitado).");
            INavegableBidireccional navegable = (INavegableBidireccional) modo;
            System.out.println("  anterior() -> " + navegable.anterior());
        } else {
            System.out.println("Este modo NO implementa INavegableBidireccional (botón 'Anterior' deshabilitado),");
            System.out.println("tal como exige el enunciado para el modo de orden de llegada.");
        }
    }
}
