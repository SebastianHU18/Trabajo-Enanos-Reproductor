package modos;

import modelo.Cancion;

public interface INavegableBidireccional extends IModoReproduccion {

    Cancion anterior();
}
