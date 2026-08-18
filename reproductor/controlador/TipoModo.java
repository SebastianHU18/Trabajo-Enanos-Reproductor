package controlador;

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
