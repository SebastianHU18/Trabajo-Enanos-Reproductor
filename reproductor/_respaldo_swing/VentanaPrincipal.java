package _respaldo_swing;

import controlador.Biblioteca;
import controlador.PersistenciaBiblioteca;
import controlador.ReproductorMusical;
import controlador.TipoModo;
import modelo.Cancion;

import javax.swing.AbstractAction;
import javax.swing.ActionMap;
import javax.swing.InputMap;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JCheckBoxMenuItem;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRootPane;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.File;
import java.io.IOException;
import java.util.List;

/**
 * Ventana principal: ensambla la biblioteca (tabla + filtros + CRUD), el
 * panel de reproducción, el menú (persistencia, historial/estadísticas,
 * modo oscuro) y los atajos de teclado. Es la única clase que conoce
 * simultáneamente Biblioteca y ReproductorMusical — todo lo demás en
 * vista/ solo conoce lo que necesita para su propia responsabilidad.
 */
public class VentanaPrincipal extends JFrame {

    /** Ruta donde se guarda/carga la biblioteca (bonificación: Persistencia). Paquete-privada: la usa Lanzador al arrancar. */
    static final String RUTA_BIBLIOTECA = "datos" + File.separator + "biblioteca.dat";

    private final Biblioteca biblioteca;
    private final ReproductorMusical reproductor;
    private final ModeloTablaCanciones modeloTabla;

    private final JTable tabla = new JTable();
    private final JComboBox<String> selectorCampoFiltro = new JComboBox<>(new String[]{"Nombre", "Artista", "Género", "Álbum"});
    private final JTextField campoBusqueda = new JTextField(16);
    private final JCheckBox soloFavoritas = new JCheckBox("Solo favoritas");
    private final JCheckBoxMenuItem itemModoOscuro = new JCheckBoxMenuItem("Modo oscuro");

    private PanelReproduccion panelReproduccion;

    public VentanaPrincipal(Biblioteca biblioteca) {
        super("Reproductor Musical — Lenguajes y Compiladores");
        this.biblioteca = biblioteca;
        this.reproductor = new ReproductorMusical(biblioteca);
        this.modeloTabla = new ModeloTablaCanciones(biblioteca);

        construirInterfaz();
        configurarAtajosTeclado();
        configurarCierre();

        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE); // el cierre real lo maneja cerrarAplicacion()
        setSize(1020, 640);
        setMinimumSize(new java.awt.Dimension(760, 480));
        setLocationRelativeTo(null);
    }

    // ==================== construcción de la interfaz ====================

    private void construirInterfaz() {
        setLayout(new BorderLayout());
        setJMenuBar(construirMenu());

        tabla.setModel(modeloTabla);
        tabla.setRowHeight(24);
        tabla.setAutoCreateRowSorter(true);
        tabla.getColumnModel().getColumn(0).setMaxWidth(32);
        JScrollPane scrollTabla = new JScrollPane(tabla);

        JPanel panelCentral = new JPanel(new BorderLayout(6, 6));
        panelCentral.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 8, 8, 8));
        panelCentral.add(construirPanelFiltro(), BorderLayout.NORTH);
        panelCentral.add(scrollTabla, BorderLayout.CENTER);
        panelCentral.add(construirPanelBotonesCrud(), BorderLayout.SOUTH);

        panelReproduccion = new PanelReproduccion(reproductor, this::refrescarTodo);

        add(panelCentral, BorderLayout.CENTER);
        add(panelReproduccion, BorderLayout.EAST);

        // Modo inicial: Orden de llegada. Se hace al final, cuando ya
        // existen todos los componentes que actualizarVista() podría tocar.
        panelReproduccion.seleccionarModoInicial(TipoModo.ORDEN_LLEGADA);
    }

    private JMenuBar construirMenu() {
        JMenuBar menu = new JMenuBar();

        JMenu menuArchivo = new JMenu("Archivo");
        JMenuItem itemGuardar = new JMenuItem("Guardar biblioteca");
        itemGuardar.addActionListener(e -> guardarBiblioteca(true));
        JMenuItem itemCargar = new JMenuItem("Cargar biblioteca");
        itemCargar.addActionListener(e -> cargarBiblioteca());
        JMenuItem itemSalir = new JMenuItem("Salir");
        itemSalir.addActionListener(e -> cerrarAplicacion());
        menuArchivo.add(itemGuardar);
        menuArchivo.add(itemCargar);
        menuArchivo.addSeparator();
        menuArchivo.add(itemSalir);

        JMenu menuVer = new JMenu("Ver");
        JMenuItem itemHistorial = new JMenuItem("Historial y estadísticas");
        itemHistorial.addActionListener(e -> new DialogoHistorialEstadisticas(this, reproductor).setVisible(true));
        menuVer.add(itemHistorial);

        JMenu menuTema = new JMenu("Tema");
        itemModoOscuro.addActionListener(e -> alternarTema(itemModoOscuro.isSelected()));
        menuTema.add(itemModoOscuro);

        menu.add(menuArchivo);
        menu.add(menuVer);
        menu.add(menuTema);
        return menu;
    }

    private JPanel construirPanelFiltro() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        panel.add(new JLabel("Buscar por:"));
        panel.add(selectorCampoFiltro);
        panel.add(campoBusqueda);

        JButton botonBuscar = new JButton("Buscar");
        botonBuscar.addActionListener(e -> aplicarFiltro());
        JButton botonMostrarTodas = new JButton("Mostrar todas");
        botonMostrarTodas.addActionListener(e -> {
            campoBusqueda.setText("");
            soloFavoritas.setSelected(false);
            aplicarFiltro();
        });
        soloFavoritas.addActionListener(e -> aplicarFiltro());
        campoBusqueda.addActionListener(e -> aplicarFiltro()); // Enter en el campo también busca

        panel.add(botonBuscar);
        panel.add(botonMostrarTodas);
        panel.add(soloFavoritas);
        return panel;
    }

    private JPanel construirPanelBotonesCrud() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 6));
        JButton botonAgregar = new JButton("Agregar");
        botonAgregar.addActionListener(e -> agregarCancion());
        JButton botonEditar = new JButton("Editar");
        botonEditar.addActionListener(e -> editarCancionSeleccionada());
        JButton botonEliminar = new JButton("Eliminar");
        botonEliminar.addActionListener(e -> eliminarCancionSeleccionada());
        panel.add(botonAgregar);
        panel.add(botonEditar);
        panel.add(botonEliminar);
        return panel;
    }

    // ==================== filtros (bonificación: Filtros) ====================

    private void aplicarFiltro() {
        String texto = campoBusqueda.getText().trim();
        List<Cancion> resultado;
        if (texto.isEmpty()) {
            resultado = biblioteca.listarTodas();
        } else {
            String campo = (String) selectorCampoFiltro.getSelectedItem();
            if ("Artista".equals(campo)) {
                resultado = biblioteca.buscarPorArtista(texto);
            } else if ("Género".equals(campo)) {
                resultado = biblioteca.buscarPorGenero(texto);
            } else if ("Álbum".equals(campo)) {
                resultado = biblioteca.buscarPorAlbum(texto);
            } else {
                resultado = biblioteca.buscarPorNombre(texto);
            }
        }
        if (soloFavoritas.isSelected()) {
            resultado.removeIf(c -> !biblioteca.esFavorita(c));
        }
        modeloTabla.actualizar(resultado);
    }

    // ==================== CRUD ====================

    private void agregarCancion() {
        DialogoCancion dialogo = new DialogoCancion(this, "Agregar canción", null);
        dialogo.setVisible(true);
        if (dialogo.fueConfirmado()) {
            biblioteca.agregarCancion(dialogo.construirCancion());
            refrescarTodo();
        }
    }

    private void editarCancionSeleccionada() {
        Cancion seleccionada = obtenerCancionSeleccionada();
        if (seleccionada == null) {
            JOptionPane.showMessageDialog(this, "Selecciona una canción de la tabla primero.",
                    "Nada seleccionado", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        DialogoCancion dialogo = new DialogoCancion(this, "Editar canción", seleccionada);
        dialogo.setVisible(true);
        if (dialogo.fueConfirmado()) {
            biblioteca.editarCancion(seleccionada, dialogo.construirCancion());
            refrescarTodo();
        }
    }

    private void eliminarCancionSeleccionada() {
        Cancion seleccionada = obtenerCancionSeleccionada();
        if (seleccionada == null) {
            JOptionPane.showMessageDialog(this, "Selecciona una canción de la tabla primero.",
                    "Nada seleccionado", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        int confirmacion = JOptionPane.showConfirmDialog(this,
                "¿Eliminar \"" + seleccionada.getNombre() + "\" de la biblioteca?",
                "Confirmar eliminación", JOptionPane.YES_NO_OPTION);
        if (confirmacion == JOptionPane.YES_OPTION) {
            biblioteca.eliminarCancion(seleccionada);
            refrescarTodo();
        }
    }

    private Cancion obtenerCancionSeleccionada() {
        int filaVista = tabla.getSelectedRow();
        if (filaVista < 0) {
            return null;
        }
        // convertRowIndexToModel es necesario porque la tabla tiene
        // ordenamiento habilitado (setAutoCreateRowSorter): la fila que
        // ve el usuario puede no coincidir con la fila real del modelo.
        int filaModelo = tabla.convertRowIndexToModel(filaVista);
        return modeloTabla.obtenerCancion(filaModelo);
    }

    private void refrescarTodo() {
        aplicarFiltro();
        if (panelReproduccion != null) {
            panelReproduccion.refrescar();
        }
    }

    // ==================== persistencia (bonificación: Persistencia) ====================

    private void guardarBiblioteca(boolean avisar) {
        try {
            new File("datos").mkdirs();
            PersistenciaBiblioteca.guardar(biblioteca, RUTA_BIBLIOTECA);
            if (avisar) {
                JOptionPane.showMessageDialog(this, "Biblioteca guardada en " + RUTA_BIBLIOTECA,
                        "Guardado", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "No se pudo guardar: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void cargarBiblioteca() {
        try {
            Biblioteca cargada = PersistenciaBiblioteca.cargar(RUTA_BIBLIOTECA);
            // Se repuebla la MISMA instancia de Biblioteca (vaciar + volver
            // a agregar) en vez de reemplazar la referencia, porque
            // ReproductorMusical ya guarda una referencia a este objeto
            // exacto desde el constructor de VentanaPrincipal.
            biblioteca.vaciar();
            for (Cancion c : cargada.listarTodas()) {
                biblioteca.agregarCancion(c);
            }
            for (Cancion favorita : cargada.listarFavoritas()) {
                biblioteca.marcarFavorita(favorita);
            }
            refrescarTodo();
            JOptionPane.showMessageDialog(this, "Biblioteca cargada desde " + RUTA_BIBLIOTECA
                    + " (" + biblioteca.tamano() + " canciones).", "Cargado", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException | ClassNotFoundException e) {
            JOptionPane.showMessageDialog(this, "No se pudo cargar: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void configurarCierre() {
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                cerrarAplicacion();
            }
        });
    }

    private void cerrarAplicacion() {
        guardarBiblioteca(false); // guardado automático y silencioso al cerrar
        panelReproduccion.liberarRecursos(); // detiene el Timer y libera el Clip de audio real, si había uno sonando
        dispose();
        System.exit(0);
    }

    // ==================== modo oscuro (bonificación: Modo oscuro) ====================

    private void alternarTema(boolean oscuro) {
        TemaVisual.aplicar(getContentPane(), oscuro);
        if (getJMenuBar() != null) {
            TemaVisual.aplicar(getJMenuBar(), oscuro);
        }
        getContentPane().revalidate();
        getContentPane().repaint();
    }

    // ==================== atajos de teclado (bonificación: Atajos de teclado) ====================

    /**
     * Se agrega AL FINAL, después de que todos los botones y acciones ya
     * existen: un atajo no es más que otra forma de disparar una acción
     * que ya está construida, así que necesita que esa acción exista primero.
     *
     * Se usa JRootPane.WHEN_IN_FOCUSED_WINDOW para que los atajos
     * funcionen sin importar qué componente tenga el foco dentro de la
     * ventana (a diferencia de WHEN_FOCUSED, que solo funcionaría si el
     * foco está exactamente en un componente puntual).
     */
    private void configurarAtajosTeclado() {
        JRootPane raiz = getRootPane();
        InputMap mapaTeclas = raiz.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap mapaAcciones = raiz.getActionMap();

        registrarAtajo(mapaTeclas, mapaAcciones, KeyStroke.getKeyStroke(KeyEvent.VK_SPACE, 0),
                "atajo.reproducirPausar", e -> panelReproduccion.alternarReproduccion());

        registrarAtajo(mapaTeclas, mapaAcciones, KeyStroke.getKeyStroke(KeyEvent.VK_RIGHT, 0),
                "atajo.siguiente", e -> panelReproduccion.siguiente());

        registrarAtajo(mapaTeclas, mapaAcciones, KeyStroke.getKeyStroke(KeyEvent.VK_LEFT, 0),
                "atajo.anterior", e -> panelReproduccion.anterior());

        registrarAtajo(mapaTeclas, mapaAcciones, KeyStroke.getKeyStroke(KeyEvent.VK_DELETE, 0),
                "atajo.eliminar", e -> eliminarCancionSeleccionada());

        registrarAtajo(mapaTeclas, mapaAcciones,
                KeyStroke.getKeyStroke(KeyEvent.VK_F, InputEvent.CTRL_DOWN_MASK),
                "atajo.buscar", e -> campoBusqueda.requestFocusInWindow());

        registrarAtajo(mapaTeclas, mapaAcciones,
                KeyStroke.getKeyStroke(KeyEvent.VK_D, InputEvent.CTRL_DOWN_MASK),
                "atajo.temaOscuro", e -> {
                    itemModoOscuro.setSelected(!itemModoOscuro.isSelected());
                    alternarTema(itemModoOscuro.isSelected());
                });
    }

    private void registrarAtajo(InputMap mapaTeclas, ActionMap mapaAcciones, KeyStroke tecla,
                                 String nombre, java.util.function.Consumer<ActionEvent> accion) {
        mapaTeclas.put(tecla, nombre);
        mapaAcciones.put(nombre, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                accion.accept(e);
            }
        });
    }
}
