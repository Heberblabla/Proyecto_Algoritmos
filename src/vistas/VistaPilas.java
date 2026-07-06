package vistas;

import estructuras.Pila;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * SEMANA 11: PILAS
 * Pila de deshacer/rehacer GENERAL de toda la app: no solo tareas, sino
 * también cambios de configuración (tema, nombre de usuario, etc).
 *
 * Se usan DOS pilas, como es estándar en deshacer/rehacer:
 *  - pilaDeshacer: acciones que se pueden deshacer (la más reciente arriba).
 *  - pilaRehacer:  acciones deshechas, que se pueden volver a aplicar.
 * Al hacer una acción nueva, la pila de rehacer se vacía (igual que en
 * cualquier editor de texto: si edita algo nuevo, perdés el "rehacer" viejo).
 */
public class VistaPilas extends JFrame {

    private Pila<String> pilaDeshacer;
    private Pila<String> pilaRehacer;
    private DefaultListModel<String> modeloPilaDeshacer;
    private DefaultListModel<String> modeloPilaRehacer;
    private JLabel labelEstadoActual;

    private static final DateTimeFormatter FORMATO_HORA = DateTimeFormatter.ofPattern("HH:mm:ss");

    public VistaPilas() {
        super("Pilas — Deshacer / Rehacer general de la app");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(900, 640);
        setLocationRelativeTo(null);

        pilaDeshacer = new Pila<>();
        pilaRehacer = new Pila<>();

        JPanel contenedor = new JPanel(new BorderLayout());
        contenedor.setBackground(Estilos.FONDO);

        contenedor.add(Estilos.panelConTitulo(
                "Pila de Deshacer / Rehacer (general)",
                "Cubre cambios de tareas Y de configuración, todo en la misma pila de acciones"
        ), BorderLayout.NORTH);

        contenedor.add(crearPanelCentral(), BorderLayout.CENTER);
        setContentPane(contenedor);
        refrescarTodo();
    }

    private JPanel crearPanelCentral() {
        JPanel panel = new JPanel(new BorderLayout(16, 16));
        panel.setBackground(Estilos.FONDO);
        panel.setBorder(new EmptyBorder(16, 20, 16, 20));

        // --- simulación de acciones (botones de ejemplo) ---
        JPanel panelAcciones = new JPanel();
        panelAcciones.setLayout(new BoxLayout(panelAcciones, BoxLayout.Y_AXIS));
        panelAcciones.setBackground(Estilos.PANEL);
        panelAcciones.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Estilos.BORDE),
                new EmptyBorder(16, 16, 16, 16)
        ));
        panelAcciones.setPreferredSize(new Dimension(280, 0));

        JLabel labelTitulo = new JLabel("Simular una acción de la app");
        labelTitulo.setFont(Estilos.FUENTE_SECCION);
        labelTitulo.setForeground(Estilos.AZUL_OSCURO);

        labelEstadoActual = new JLabel("Tema actual: Claro");
        labelEstadoActual.setFont(Estilos.FUENTE_NORMAL);
        labelEstadoActual.setForeground(Estilos.GRIS_TEXTO);

        JButton botonCrearTarea = Estilos.botonSecundario("Crear una tarea nueva");
        botonCrearTarea.setAlignmentX(Component.LEFT_ALIGNMENT);
        botonCrearTarea.addActionListener(e -> registrarAccion("Se creó una tarea nueva"));

        JButton botonCompletarTarea = Estilos.botonSecundario("Marcar una tarea como completada");
        botonCompletarTarea.setAlignmentX(Component.LEFT_ALIGNMENT);
        botonCompletarTarea.addActionListener(e -> registrarAccion("Se marcó una tarea como completada"));

        JButton botonCambiarTema = Estilos.botonSecundario("Cambiar tema (Claro ↔ Oscuro)");
        botonCambiarTema.setAlignmentX(Component.LEFT_ALIGNMENT);
        botonCambiarTema.addActionListener(e -> cambiarTema());

        JButton botonCambiarNombre = Estilos.botonSecundario("Cambiar nombre de usuario");
        botonCambiarNombre.setAlignmentX(Component.LEFT_ALIGNMENT);
        botonCambiarNombre.addActionListener(e -> registrarAccion("Se cambió el nombre de usuario"));

        JButton botonDeshacer = Estilos.botonAccion("← Deshacer última acción", Estilos.NARANJA_URGENTE);
        botonDeshacer.setAlignmentX(Component.LEFT_ALIGNMENT);
        botonDeshacer.addActionListener(e -> deshacer());

        JButton botonRehacer = Estilos.botonAccion("Rehacer →", Estilos.VERDE_SALVIA);
        botonRehacer.setAlignmentX(Component.LEFT_ALIGNMENT);
        botonRehacer.addActionListener(e -> rehacer());

        panelAcciones.add(labelTitulo);
        panelAcciones.add(Box.createVerticalStrut(4));
        panelAcciones.add(labelEstadoActual);
        panelAcciones.add(Box.createVerticalStrut(14));
        panelAcciones.add(botonCrearTarea);
        panelAcciones.add(Box.createVerticalStrut(6));
        panelAcciones.add(botonCompletarTarea);
        panelAcciones.add(Box.createVerticalStrut(6));
        panelAcciones.add(botonCambiarTema);
        panelAcciones.add(Box.createVerticalStrut(6));
        panelAcciones.add(botonCambiarNombre);
        panelAcciones.add(Box.createVerticalStrut(18));
        panelAcciones.add(botonDeshacer);
        panelAcciones.add(Box.createVerticalStrut(6));
        panelAcciones.add(botonRehacer);
        panelAcciones.add(Box.createVerticalGlue());

        // --- dos columnas mostrando el contenido de cada pila ---
        JPanel columnas = new JPanel(new GridLayout(1, 2, 16, 0));
        columnas.setBackground(Estilos.FONDO);

        modeloPilaDeshacer = new DefaultListModel<>();
        modeloPilaRehacer = new DefaultListModel<>();

        columnas.add(crearColumnaPila("Pila de Deshacer (tope arriba)", modeloPilaDeshacer));
        columnas.add(crearColumnaPila("Pila de Rehacer (tope arriba)", modeloPilaRehacer));

        panel.add(panelAcciones, BorderLayout.WEST);
        panel.add(columnas, BorderLayout.CENTER);
        return panel;
    }

    private JPanel crearColumnaPila(String titulo, DefaultListModel<String> modelo) {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBackground(Estilos.PANEL);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Estilos.BORDE),
                new EmptyBorder(12, 14, 12, 14)
        ));
        JLabel label = new JLabel(titulo);
        label.setFont(Estilos.FUENTE_SECCION);
        label.setForeground(Estilos.AZUL_OSCURO);
        JList<String> lista = new JList<>(modelo);
        lista.setFont(Estilos.FUENTE_MONO);
        panel.add(label, BorderLayout.NORTH);
        panel.add(Estilos.scrollSinBorde(lista), BorderLayout.CENTER);
        return panel;
    }

    private boolean temaOscuro = false;

    private void cambiarTema() {
        temaOscuro = !temaOscuro;
        labelEstadoActual.setText("Tema actual: " + (temaOscuro ? "Oscuro" : "Claro"));
        registrarAccion("Se cambió el tema a " + (temaOscuro ? "Oscuro" : "Claro"));
    }

    /** Registra cualquier acción de la app (tarea o configuración) en la pila de deshacer. */
    private void registrarAccion(String descripcion) {
        String marcaTiempo = LocalDateTime.now().format(FORMATO_HORA);
        pilaDeshacer.apilar(marcaTiempo + " — " + descripcion);
        pilaRehacer.vaciar(); // una acción nueva descarta el historial de "rehacer"
        refrescarTodo();
    }

    private void deshacer() {
        if (pilaDeshacer.estaVacia()) {
            JOptionPane.showMessageDialog(this, "No hay ninguna acción para deshacer.");
            return;
        }
        String accion = pilaDeshacer.desapilar();
        pilaRehacer.apilar(accion);
        refrescarTodo();
    }

    private void rehacer() {
        if (pilaRehacer.estaVacia()) {
            JOptionPane.showMessageDialog(this, "No hay ninguna acción para rehacer.");
            return;
        }
        String accion = pilaRehacer.desapilar();
        pilaDeshacer.apilar(accion);
        refrescarTodo();
    }

    private void refrescarTodo() {
        modeloPilaDeshacer.clear();
        for (String accion : pilaDeshacer.comoArreglo(new String[0])) {
            modeloPilaDeshacer.addElement(accion);
        }
        if (pilaDeshacer.estaVacia()) modeloPilaDeshacer.addElement("(sin acciones todavía)");

        modeloPilaRehacer.clear();
        for (String accion : pilaRehacer.comoArreglo(new String[0])) {
            modeloPilaRehacer.addElement(accion);
        }
        if (pilaRehacer.estaVacia()) modeloPilaRehacer.addElement("(nada para rehacer)");
    }
}
