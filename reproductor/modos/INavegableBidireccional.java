package modos;

import modelo.Cancion;

/**
 * Extiende el contrato base para los modos que sí permiten retroceder.
 *
 * ModoOrdenLlegada (la cola FIFO) NO implementa esta interfaz a propósito:
 * una cola no debería exponer un método "anterior()", porque rompe su
 * naturaleza FIFO. Esa es una decisión de diseño intencional que se debe
 * poder explicar en la sustentación.
 */
public interface INavegableBidireccional extends IModoReproduccion {

    /** Retrocede a la canción anterior según la lógica propia del modo y la devuelve. */
    Cancion anterior();
}
