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

public class PruebaIntegracion {

    public static void main(String[] args) {

        System.out.println("=========================================================");
        System.out.println(" INTEGRACIÓN: Biblioteca + ModoOrdenLlegada (Sebastián)");
        System.out.println("                + ModoAlfabetico (Samuel)");
        System.out.println("                + ModoAleatorio (Tomás)");
        System.out.println("=========================================================");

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

        ModoOrdenLlegada modoLlegada = new ModoOrdenLlegada();
        ModoAlfabetico modoAlfabetico = new ModoAlfabetico();
        for (Cancion c : biblioteca.listarTodas()) {
            modoLlegada.agregarCancion(c);
            modoAlfabetico.agregarCancion(c);
        }

        ModoAleatorio modoAleatorio = new ModoAleatorio();
        modoAleatorio.cargarCancionesAleatoriamente(biblioteca.listarTodas());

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

        Cancion nueva = new Cancion("Paradise", "Coldplay", "Mylo Xyloto", 278, "Rock", 2011);
        biblioteca.agregarCancion(nueva);
        System.out.println("\nSe agregó 'Paradise' a la Biblioteca DESPUÉS de construir los modos.");
        System.out.println("¿Aparece en ModoOrdenLlegada? " + llegadaIndependencia.listarTodas().contains(nueva) + " (esperado: false)");
        System.out.println("¿Aparece en ModoAlfabetico? " + alfabeticoIndependencia.listarTodas().contains(nueva) + " (esperado: false)");
        System.out.println("¿Aparece en ModoAleatorio? " + aleatorioIndependencia.listarTodas().contains(nueva) + " (esperado: false)");
        System.out.println("¿Aparece en Biblioteca.listarTodas()? " + biblioteca.listarTodas().contains(nueva) + " (esperado: true)");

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
