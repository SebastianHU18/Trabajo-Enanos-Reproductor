package _respaldo_swing;

import modelo.Cancion;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.sound.sampled.AudioFileFormat;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Image;
import java.awt.Insets;
import java.io.File;

/**
 * Formulario modal para agregar o editar una canción, incluidas las
 * bonificaciones de "portada de álbum" y "reproducción real de MP3/WAV"
 * (esta última: al elegir un archivo de audio, se intenta leer su
 * duración real automáticamente).
 *
 * Se usa el mismo diálogo para ambos casos: si se le pasa una Cancion
 * existente, sus campos vienen pre-cargados (Editar); si se le pasa
 * null, es un formulario en blanco (Agregar). El llamador decide qué
 * hacer con el resultado (Biblioteca.agregarCancion() o editarCancion()).
 */
public class DialogoCancion extends JDialog {

    private final JTextField campoNombre = new JTextField(20);
    private final JTextField campoArtista = new JTextField(20);
    private final JTextField campoAlbum = new JTextField(20);
    private final JTextField campoGenero = new JTextField(20);
    private final JSpinner campoMinutos = new JSpinner(new SpinnerNumberModel(0, 0, 999, 1));
    private final JSpinner campoSegundos = new JSpinner(new SpinnerNumberModel(0, 0, 59, 1));
    private final JSpinner campoAnio = new JSpinner(new SpinnerNumberModel(2000, 1900, 2100, 1));
    private final JLabel etiquetaPortada = new JLabel("(sin portada)");
    private final JLabel previewPortada = new JLabel();
    private final JLabel etiquetaAudio = new JLabel("(sin audio real — se usará barra simulada)");

    private String rutaPortadaSeleccionada;
    private String rutaAudioSeleccionada;
    private boolean confirmado = false;

    public DialogoCancion(Frame propietario, String titulo, Cancion cancionExistente) {
        super(propietario, titulo, true);
        construirFormulario();
        if (cancionExistente != null) {
            cargarDatos(cancionExistente);
        }
        pack();
        setLocationRelativeTo(propietario);
    }

    private void construirFormulario() {
        JPanel panelCampos = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        int fila = 0;
        agregarFila(panelCampos, gbc, fila++, "Nombre:", campoNombre);
        agregarFila(panelCampos, gbc, fila++, "Artista:", campoArtista);
        agregarFila(panelCampos, gbc, fila++, "Álbum:", campoAlbum);
        agregarFila(panelCampos, gbc, fila++, "Género:", campoGenero);
        agregarFila(panelCampos, gbc, fila++, "Año:", campoAnio);

        JPanel panelDuracion = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        panelDuracion.add(campoMinutos);
        panelDuracion.add(new JLabel("min"));
        panelDuracion.add(campoSegundos);
        panelDuracion.add(new JLabel("seg"));
        agregarFila(panelCampos, gbc, fila++, "Duración:", panelDuracion);

        JButton botonElegirPortada = new JButton("Elegir portada...");
        botonElegirPortada.addActionListener(e -> elegirPortada());
        previewPortada.setPreferredSize(new Dimension(48, 48));
        previewPortada.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        JPanel panelPortada = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        panelPortada.add(previewPortada);
        panelPortada.add(botonElegirPortada);
        panelPortada.add(etiquetaPortada);
        agregarFila(panelCampos, gbc, fila++, "Portada:", panelPortada);

        JButton botonElegirAudio = new JButton("Elegir audio (MP3/WAV)...");
        botonElegirAudio.addActionListener(e -> elegirAudio());
        JButton botonQuitarAudio = new JButton("Quitar");
        botonQuitarAudio.addActionListener(e -> quitarAudio());
        JPanel panelAudio = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        panelAudio.add(botonElegirAudio);
        panelAudio.add(botonQuitarAudio);
        panelAudio.add(etiquetaAudio);
        agregarFila(panelCampos, gbc, fila++, "Audio real:", panelAudio);

        JButton botonAceptar = new JButton("Aceptar");
        botonAceptar.addActionListener(e -> aceptar());
        JButton botonCancelar = new JButton("Cancelar");
        botonCancelar.addActionListener(e -> dispose());

        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        panelBotones.add(botonCancelar);
        panelBotones.add(botonAceptar);

        setLayout(new BorderLayout());
        add(panelCampos, BorderLayout.CENTER);
        add(panelBotones, BorderLayout.SOUTH);
    }

    private void agregarFila(JPanel panel, GridBagConstraints gbc, int fila, String etiqueta, java.awt.Component campo) {
        gbc.gridx = 0;
        gbc.gridy = fila;
        gbc.weightx = 0;
        panel.add(new JLabel(etiqueta), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1;
        panel.add(campo, gbc);
    }

    /**
     * Abre un JFileChooser filtrado a imágenes. No copia el archivo a
     * ningún lado: se guarda directamente la ruta absoluta seleccionada
     * en Cancion.rutaPortada (campo que ya existía en el contrato
     * compartido, pensado justamente para esto).
     */
    private void elegirPortada() {
        JFileChooser selector = new JFileChooser();
        selector.setFileFilter(new FileNameExtensionFilter(
                "Imágenes (jpg, jpeg, png, gif)", "jpg", "jpeg", "png", "gif"));
        int resultado = selector.showOpenDialog(this);
        if (resultado == JFileChooser.APPROVE_OPTION) {
            File archivo = selector.getSelectedFile();
            rutaPortadaSeleccionada = archivo.getAbsolutePath();
            etiquetaPortada.setText(archivo.getName());
            mostrarPreview(rutaPortadaSeleccionada);
        }
    }

    private void mostrarPreview(String ruta) {
        if (ruta == null) {
            previewPortada.setIcon(null);
            return;
        }
        ImageIcon icono = new ImageIcon(ruta);
        if (icono.getIconWidth() <= 0) {
            // Archivo no encontrado o no es una imagen válida: se ignora
            // en silencio y se deja el placeholder, en vez de reventar
            // con una excepción por un dato externo al programa.
            previewPortada.setIcon(null);
            return;
        }
        Image escalada = icono.getImage().getScaledInstance(48, 48, Image.SCALE_SMOOTH);
        previewPortada.setIcon(new ImageIcon(escalada));
    }

    /**
     * Abre un JFileChooser filtrado a archivos de audio (MP3/WAV). No
     * copia el archivo: guarda la ruta absoluta en Cancion.rutaArchivo.
     * Después intenta leer la duración real del archivo para
     * autocompletar minutos/segundos — el usuario igual puede
     * sobreescribirla a mano si quiere.
     */
    private void elegirAudio() {
        JFileChooser selector = new JFileChooser();
        selector.setFileFilter(new FileNameExtensionFilter("Audio (mp3, wav)", "mp3", "wav"));
        int resultado = selector.showOpenDialog(this);
        if (resultado == JFileChooser.APPROVE_OPTION) {
            File archivo = selector.getSelectedFile();
            rutaAudioSeleccionada = archivo.getAbsolutePath();
            etiquetaAudio.setText(archivo.getName());
            intentarDetectarDuracion(archivo);
        }
    }

    private void quitarAudio() {
        rutaAudioSeleccionada = null;
        etiquetaAudio.setText("(sin audio real — se usará barra simulada)");
    }

    /**
     * Lee la duración real del archivo de audio con
     * AudioSystem.getAudioFileFormat() (funciona para MP3 gracias a
     * mp3spi, y para WAV de forma nativa) y autocompleta los campos de
     * minutos/segundos del formulario.
     *
     * Si el archivo está dañado, tiene un formato no soportado, o por
     * cualquier razón no se puede leer su duración, se captura la
     * excepción y simplemente se deja que el usuario escriba la
     * duración a mano — no tiene sentido bloquear el formulario por un
     * dato que es, en el fondo, una comodidad automática.
     */
    private void intentarDetectarDuracion(File archivo) {
        try {
            AudioFileFormat formato = AudioSystem.getAudioFileFormat(archivo);
            AudioFormat formatoAudio = formato.getFormat();
            long frames = formato.getFrameLength();
            float frameRate = formatoAudio.getFrameRate();
            if (frames > 0 && frameRate > 0 && frames != AudioSystem.NOT_SPECIFIED) {
                int segundosTotales = Math.round(frames / frameRate);
                campoMinutos.setValue(segundosTotales / 60);
                campoSegundos.setValue(segundosTotales % 60);
            }
        } catch (Exception ex) {
            // Duración no detectable automáticamente: se deja la que ya
            // esté escrita en el formulario, sin interrumpir nada.
        }
    }

    private void cargarDatos(Cancion c) {
        campoNombre.setText(c.getNombre());
        campoArtista.setText(c.getArtista());
        campoAlbum.setText(c.getAlbum());
        campoGenero.setText(c.getGenero());
        campoAnio.setValue(c.getAnioLanzamiento());
        campoMinutos.setValue(c.getDuracionSegundos() / 60);
        campoSegundos.setValue(c.getDuracionSegundos() % 60);
        rutaPortadaSeleccionada = c.getRutaPortada();
        if (rutaPortadaSeleccionada != null) {
            etiquetaPortada.setText(new File(rutaPortadaSeleccionada).getName());
            mostrarPreview(rutaPortadaSeleccionada);
        }
        rutaAudioSeleccionada = c.getRutaArchivo();
        if (rutaAudioSeleccionada != null) {
            etiquetaAudio.setText(new File(rutaAudioSeleccionada).getName());
        }
    }

    private void aceptar() {
        if (campoNombre.getText().trim().isEmpty() || campoArtista.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Nombre y artista son obligatorios.", "Faltan datos", JOptionPane.WARNING_MESSAGE);
            return;
        }
        confirmado = true;
        dispose();
    }

    public boolean fueConfirmado() {
        return confirmado;
    }

    /** Construye una Cancion nueva con los datos capturados en el formulario. */
    public Cancion construirCancion() {
        int duracionTotal = ((Integer) campoMinutos.getValue()) * 60 + (Integer) campoSegundos.getValue();
        Cancion c = new Cancion(
                campoNombre.getText().trim(),
                campoArtista.getText().trim(),
                campoAlbum.getText().trim(),
                duracionTotal,
                campoGenero.getText().trim(),
                (Integer) campoAnio.getValue()
        );
        c.setRutaPortada(rutaPortadaSeleccionada);
        c.setRutaArchivo(rutaAudioSeleccionada);
        return c;
    }
}
