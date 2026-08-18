package controlador;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

/**
 * Utilidad de persistencia para Biblioteca, usando serialización nativa de
 * Java (ObjectOutputStream/ObjectInputStream) sobre un archivo binario.
 *
 * Por qué serialización nativa y no un formato de texto propio ni una base
 * de datos:
 * 1. Viene incluida en el JDK — cero librerías externas que instalar en
 *    las máquinas de los 3 integrantes.
 * 2. Biblioteca y Cancion ya son objetos Java simples (String, int,
 *    ArrayList, LinkedHashSet — todos serializables por defecto), así
 *    que no hay que escribir a mano ningún parseo de texto.
 * 3. Reconstruye el objeto EXACTO tal como estaba en memoria: no hay
 *    riesgo de que un campo quede mal convertido al volver a leerlo.
 *
 * Contrapartida para la sustentación: el archivo resultante es binario
 * (no se puede abrir con un editor de texto), y depende de que las clases
 * involucradas mantengan el mismo serialVersionUID entre la versión que
 * guardó el archivo y la que lo vuelve a leer.
 *
 * Es una clase de solo métodos estáticos (utilidad): no tiene sentido
 * instanciarla, por eso su constructor es privado.
 */
public class PersistenciaBiblioteca {

    private PersistenciaBiblioteca() {
    }

    /**
     * Guarda el estado completo de una Biblioteca (canciones + favoritas)
     * en un archivo binario. Si el archivo ya existía, se sobrescribe.
     *
     * Complejidad: O(n), n = cantidad de canciones (hay que escribir cada una).
     */
    public static void guardar(Biblioteca biblioteca, String rutaArchivo) throws IOException {
        try (ObjectOutputStream salida = new ObjectOutputStream(new FileOutputStream(rutaArchivo))) {
            salida.writeObject(biblioteca);
        }
    }

    /**
     * Carga una Biblioteca previamente guardada con guardar().
     *
     * Caso borde importante: si el archivo todavía no existe (por ejemplo,
     * la primerísima vez que se ejecuta el programa, antes de haber
     * guardado nada), NO se lanza una excepción — se devuelve una
     * Biblioteca vacía, porque ese es un caso esperado del flujo normal,
     * no un error.
     *
     * Complejidad: O(n), n = cantidad de canciones guardadas.
     */
    public static Biblioteca cargar(String rutaArchivo) throws IOException, ClassNotFoundException {
        File archivo = new File(rutaArchivo);
        if (!archivo.exists()) {
            return new Biblioteca();
        }
        try (ObjectInputStream entrada = new ObjectInputStream(new FileInputStream(rutaArchivo))) {
            return (Biblioteca) entrada.readObject();
        }
    }
}
