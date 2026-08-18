package controlador;

/**
 * Identifica cuál de los tres modos de reproducción está (o va a estar)
 * activo en ReproductorMusical. Se usa en vez de comparar Strings o
 * enteros "mágicos" al seleccionar el modo desde la interfaz.
 *
 * Cada valor sobrescribe toString() con un nombre legible en español para
 * mostrar directamente en el selector de modo de la GUI (JComboBox<TipoModo>
 * usa toString() para pintar cada opción). Esto no afecta en nada la
 * lógica de ReproductorMusical.cambiarModo(), que sigue haciendo
 * switch/case sobre el valor del enum, no sobre su representación en texto.
 */
public enum TipoModo {
    ORDEN_LLEGADA {
        @Override public String toString() { return "Orden de llegada"; }
    },
    ALEATORIO {
        @Override public String toString() { return "Aleatorio"; }
    },
    ALFABETICO {
        @Override public String toString() { return "Alfabético"; }
    }
}
