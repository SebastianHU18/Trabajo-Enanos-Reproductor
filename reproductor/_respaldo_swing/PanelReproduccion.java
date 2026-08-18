package _respaldo_swing;

import controlador.ReproductorAudio;
import controlador.ReproductorMusical;
import controlador.TipoModo;
import modelo.Cancion;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Image;
import java.io.File;

/**
 * Panel "reproduciendo ahora": portada, información de la canción actual,
 * barra de progreso, controles de reproducción (Anterior / Reproducir-
 * Pausar / Siguiente) y selector de modo.
 *
 * Soporta DOS modos de barra de progreso, decididos automáticamente según
 * la canción actual (bonificación: reproducción real de MP3/WAV):
 *
 * 1. AUDIO REAL: si Cancion.getRutaArchivo() apunta a un .mp3/.wav válido,
 *    se carga con ReproductorAudio (javax.sound.sampled.Clip real) y
 *    Reproducir/Pausar controlan sonido de verdad; la barra de progreso
 *    refleja la posición real del audio.
 * 2. SIMULADA: si la canción no tiene archivo de audio (o no se pudo
 *    cargar, por ejemplo si el archivo se movió de lugar), se cae en el
 *    comportamiento original: un javax.swing.Timer incrementa un contador
 *    de segundos a ritmo real hasta la duración indicada en Cancion, sin
 *    sonido — el enunciado no exige audio real, así que esta bonificación
 *    es un extra, nunca un requisito para que el resto funcione.
 *
 * El mismo Timer de 500ms se usa para refrescar la interfaz en AMBOS
 * modos; lo único que cambia es de dónde sale el número de segundos
 * transcurridos (Clip real vs. contador incrementado a mano).
 */
public class PanelReproduccion extends JPanel {

    private final ReproductorMusical reproductor;
    private final Runnable alCambiarEstado; // notifica a VentanaPrincipal (ej. refrescar historial/tabla)
    private final ReproductorAudio audio = new ReproductorAudio();

    private final JLabel portada = new JLabel();
    private final JLabel etiquetaNombre = new JLabel(" ");
    private final JLabel etiquetaArtistaAlbum = new JLabel(" ");
    private final JLabel etiquetaFuenteAudio = new JLabel(" ");
    private final JProgressBar barraProgreso = new JProgressBar(0, 100);
    private final JLabel etiquetaTiempo = new JLabel("0:00 / 0:00");
    private final JButton botonAnterior = new JButton("⏮ Anterior");
    private final JButton botonReproducirPausar = new JButton("▶ Reproducir");
    private final JButton botonSiguiente = new JButton("Siguiente ⏭");
    private final JComboBox<TipoModo> selectorModo = new JComboBox<>(TipoModo.values());

    private final Timer temporizador;
    private int segundosTranscurridos = 0;
    private boolean reproduciendo = false;
    private boolean usandoAudioReal = false;

    public PanelReproduccion(ReproductorMusical reproductor, Runnable alCambiarEstado) {
        this.reproductor = reproductor;
        this.alCambiarEstado = alCambiarEstado;
        this.temporizador = new Timer(500, e -> avanzarProgreso());

        construirInterfaz();
    }

    private void construirInterfaz() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        setPreferredSize(new Dimension(280, 0));

        portada.setPreferredSize(new Dimension(220, 220));
        portada.setHorizontalAlignment(SwingConstants.CENTER);
        portada.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        portada.setOpaque(true);

        JPanel panelPortada = new JPanel(new FlowLayout(FlowLayout.CENTER));
        panelPortada.add(portada);

        etiquetaNombre.setFont(etiquetaNombre.getFont().deriveFont(Font.BOLD, 16f));
        etiquetaNombre.setAlignmentX(CENTER_ALIGNMENT);
        etiquetaArtistaAlbum.setAlignmentX(CENTER_ALIGNMENT);
        etiquetaFuenteAudio.setAlignmentX(CENTER_ALIGNMENT);
        etiquetaNombre.setHorizontalAlignment(SwingConstants.CENTER);
        etiquetaArtistaAlbum.setHorizontalAlignment(SwingConstants.CENTER);
        etiquetaFuenteAudio.setHorizontalAlignment(SwingConstants.CENTER);
        etiquetaFuenteAudio.setFont(etiquetaFuenteAudio.getFont().deriveFont(Font.ITALIC, 11f));

        JPanel panelInfo = new JPanel();
        panelInfo.setLayout(new BoxLayout(panelInfo, BoxLayout.Y_AXIS));
        panelPortada.setAlignmentX(CENTER_ALIGNMENT);
        panelInfo.add(panelPortada);
        panelInfo.add(etiquetaNombre);
        panelInfo.add(etiquetaArtistaAlbum);
        panelInfo.add(etiquetaFuenteAudio);

        JPanel panelProgreso = new JPanel(new BorderLayout(4, 4));
        panelProgreso.add(barraProgreso, BorderLayout.CENTER);
        etiquetaTiempo.setHorizontalAlignment(SwingConstants.CENTER);
        panelProgreso.add(etiquetaTiempo, BorderLayout.SOUTH);

        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 4));
        panelBotones.add(botonAnterior);
        panelBotones.add(botonReproducirPausar);
        panelBotones.add(botonSiguiente);

        JPanel panelModo = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 4));
        panelModo.add(new JLabel("Modo:"));
        panelModo.add(selectorModo);

        JPanel panelInferior = new JPanel();
        panelInferior.setLayout(new BoxLayout(panelInferior, BoxLayout.Y_AXIS));
        panelProgreso.setAlignmentX(CENTER_ALIGNMENT);
        panelBotones.setAlignmentX(CENTER_ALIGNMENT);
        panelModo.setAlignmentX(CENTER_ALIGNMENT);
        panelInferior.add(panelProgreso);
        panelInferior.add(panelBotones);
        panelInferior.add(panelModo);

        add(panelInfo, BorderLayout.CENTER);
        add(panelInferior, BorderLayout.SOUTH);

        selectorModo.addActionListener(e -> cambiarModo((TipoModo) selectorModo.getSelectedItem()));
        botonReproducirPausar.addActionListener(e -> alternarReproduccion());
        botonSiguiente.addActionListener(e -> siguiente());
        botonAnterior.addActionListener(e -> anterior());
    }

    private void cambiarModo(TipoModo tipo) {
        detenerReproduccion();
        reproductor.cambiarModo(tipo);
        segundosTranscurridos = 0;
        actualizarVista();
    }

    /** Selecciona el modo inicial al arrancar la aplicación (llamado una sola vez desde VentanaPrincipal). */
    public void seleccionarModoInicial(TipoModo tipo) {
        selectorModo.setSelectedItem(tipo);
        cambiarModo(tipo);
    }

    // Sin "private": VentanaPrincipal los invoca directamente para los atajos de teclado.
    void alternarReproduccion() {
        if (reproductor.obtenerCancionActual() == null) {
            return; // nada que reproducir todavía (por ejemplo, cola vacía sin haber avanzado)
        }
        if (reproduciendo) {
            detenerReproduccion();
        } else {
            iniciarReproduccion();
        }
    }

    void siguiente() {
        reproductor.siguiente();
        segundosTranscurridos = 0;
        actualizarVista();
        if (alCambiarEstado != null) {
            alCambiarEstado.run();
        }
    }

    void anterior() {
        if (!reproductor.puedeRetroceder()) {
            return; // botón ya debería estar deshabilitado, esto es una segunda barrera (ej. atajo de teclado)
        }
        reproductor.anterior();
        segundosTranscurridos = 0;
        actualizarVista();
        if (alCambiarEstado != null) {
            alCambiarEstado.run();
        }
    }

    private void iniciarReproduccion() {
        reproduciendo = true;
        botonReproducirPausar.setText("⏸ Pausar");
        if (usandoAudioReal) {
            audio.reproducir();
        }
        temporizador.start();
    }

    private void detenerReproduccion() {
        reproduciendo = false;
        botonReproducirPausar.setText("▶ Reproducir");
        if (usandoAudioReal) {
            audio.pausar();
        }
        temporizador.stop();
    }

    /**
     * Tick del Timer (cada 500ms) mientras se está "reproduciendo": la
     * única diferencia entre audio real y simulado es de dónde sale el
     * número de segundos transcurridos.
     */
    private void avanzarProgreso() {
        Cancion actual = reproductor.obtenerCancionActual();
        if (actual == null) {
            detenerReproduccion();
            return;
        }

        if (usandoAudioReal) {
            segundosTranscurridos = (int) Math.round(audio.obtenerPosicionSegundos());
        } else {
            segundosTranscurridos++;
            if (segundosTranscurridos >= actual.getDuracionSegundos()) {
                segundosTranscurridos = actual.getDuracionSegundos();
                // La canción "terminó" (simulada): se detiene el avance,
                // no se pasa automáticamente a la siguiente (decisión de
                // alcance: evita casos borde como un salto infinito si la
                // cola quedara vacía).
                detenerReproduccion();
            }
        }
        actualizarBarraProgreso(actual);
    }

    /**
     * Se llama cuando ReproductorAudio avisa (vía alTerminar()) que el
     * audio real llegó al final por sí solo. Ya llega en el hilo de
     * eventos de Swing porque quien registró el callback (cargarAudioSiCorresponde)
     * lo envuelve en SwingUtilities.invokeLater.
     */
    private void manejarFinDeAudioReal() {
        Cancion actual = reproductor.obtenerCancionActual();
        if (actual != null) {
            segundosTranscurridos = actual.getDuracionSegundos();
        }
        detenerReproduccion();
        if (actual != null) {
            actualizarBarraProgreso(actual);
        }
    }

    private void actualizarVista() {
        Cancion actual = reproductor.obtenerCancionActual();
        boolean puedeRetroceder = reproductor.puedeRetroceder();
        botonAnterior.setEnabled(puedeRetroceder && actual != null);

        if (actual == null) {
            audio.liberar();
            usandoAudioReal = false;
            etiquetaNombre.setText("(sin canción — presiona Siguiente)");
            etiquetaArtistaAlbum.setText(" ");
            etiquetaFuenteAudio.setText(" ");
            portada.setIcon(null);
            portada.setText("");
            barraProgreso.setValue(0);
            etiquetaTiempo.setText("0:00 / 0:00");
            botonReproducirPausar.setEnabled(false);
            detenerReproduccion();
            return;
        }

        botonReproducirPausar.setEnabled(true);
        etiquetaNombre.setText(actual.getNombre());
        etiquetaArtistaAlbum.setText(actual.getArtista() + " — " + actual.getAlbum());
        actualizarPortada(actual);
        cargarAudioSiCorresponde(actual);
        etiquetaFuenteAudio.setText(usandoAudioReal ? "🔊 Reproduciendo audio real" : "(barra simulada — sin audio real)");

        // Si ya se estaba reproduciendo y el usuario avanzó/retrocedió de
        // canción, la reproducción continúa sola en la nueva canción (así
        // se comporta cualquier reproductor real), sin que el usuario
        // tenga que volver a presionar Reproducir.
        if (reproduciendo && usandoAudioReal) {
            audio.reproducir();
        }
        actualizarBarraProgreso(actual);
    }

    /**
     * Intenta cargar el archivo de audio real de la canción actual. Si
     * no tiene archivo asociado, si el archivo ya no existe en esa ruta,
     * o si por cualquier razón falla la carga (formato dañado, etc.), se
     * cae de vuelta al modo simulado sin interrumpir la experiencia.
     */
    private void cargarAudioSiCorresponde(Cancion actual) {
        audio.liberar();
        usandoAudioReal = false;

        String rutaAudio = actual.getRutaArchivo();
        if (rutaAudio == null || !new File(rutaAudio).exists()) {
            return;
        }
        try {
            audio.cargar(rutaAudio);
            audio.alTerminar(() -> SwingUtilities.invokeLater(this::manejarFinDeAudioReal));
            usandoAudioReal = true;
        } catch (Exception ex) {
            // No se pudo decodificar el archivo (formato no soportado,
            // archivo corrupto, etc.): se sigue con la barra simulada.
            usandoAudioReal = false;
        }
    }

    private void actualizarPortada(Cancion actual) {
        String ruta = actual.getRutaPortada();
        if (ruta != null && new File(ruta).exists()) {
            ImageIcon icono = new ImageIcon(ruta);
            Image escalada = icono.getImage().getScaledInstance(220, 220, Image.SCALE_SMOOTH);
            portada.setIcon(new ImageIcon(escalada));
            portada.setText("");
        } else {
            portada.setIcon(null);
            portada.setText("(sin portada)");
        }
    }

    private void actualizarBarraProgreso(Cancion actual) {
        int duracion = Math.max(actual.getDuracionSegundos(), 1); // evita división por cero si duracion=0
        int porcentaje = (int) ((segundosTranscurridos * 100L) / duracion);
        barraProgreso.setValue(Math.min(porcentaje, 100));
        etiquetaTiempo.setText(formatoTiempo(segundosTranscurridos) + " / " + actual.getDuracionFormateada());
    }

    private String formatoTiempo(int segundos) {
        return String.format("%d:%02d", segundos / 60, segundos % 60);
    }

    /** Refresca la vista sin cambiar de modo (por ejemplo, tras editar la canción que está sonando). */
    public void refrescar() {
        actualizarVista();
    }

    /** Libera los recursos de audio (se llama al cerrar la aplicación). */
    public void liberarRecursos() {
        temporizador.stop();
        audio.liberar();
    }
}
