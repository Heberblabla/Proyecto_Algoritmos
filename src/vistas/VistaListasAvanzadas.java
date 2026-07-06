package vistas;

import estructuras.ListaCircular;
import estructuras.ListaDoble;
import modelo.Dia;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * SEMANA 9: LISTA DOBLEMENTE ENLAZADA Y LISTA CIRCULAR
 *  - Historial de cambios con deshacer/rehacer (lista doble).
 *  - Tareas recurrentes que vuelven a empezar tras el domingo (lista circular).
 */
public class VistaListasAvanzadas extends JFrame {

    private ListaDoble<String> historial;
    private DefaultListModel<String> modeloHistorial;

    private ListaCircular<String> tareaRecurrente;
    private DefaultListModel<String> modeloRecurrencia;

    private static final DateTimeFormatter FORMATO_HORA = DateTimeFormatter.ofPattern("HH:mm:ss");

    public VistaListasAvanzadas() {
        super("Lista doble y circular — Historial y tareas recurrentes");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(920, 650);
        setLocationRelativeTo(null);

        historial = new ListaDoble<>();
        tareaRecurrente = new ListaCircular<>();
        for (String dia : Dia.NOMBRES) {
            tareaRecurrente.agregar("Repasar apuntes (" + dia + ")");
        }

        JPanel contenedor = new JPanel(new BorderLayout());
        contenedor.setBackground(Estilos.FONDO);

        contenedor.add(Estilos.panelConTitulo(
                "Lista doble y lista circular",
                "Historial con deshacer/rehacer + tareas que se repiten cada semana"
        ), BorderLayout.NORTH);

        JTabbedPane pestanas = new JTabbedPane();
        pestanas.setFont(Estilos.FUENTE_NORMAL);
        pestanas.addTab("Historial (deshacer/rehacer)", crearPestanaHistorial());
        pestanas.addTab("Tareas recurrentes (circular)", crearPestanaRecurrencia());

        contenedor.add(pestanas, BorderLayout.CENTER);
        setContentPane(contenedor);
    }

    // ---------------------------------------------------------------
    // PESTAÑA 1: Historial con lista doblemente enlazada
    // ---------------------------------------------------------------
    private JPanel crearPestanaHistorial() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBackground(Estilos.FONDO);
        panel.setBorder(new EmptyBorder(16, 20, 16, 20));

        JPanel filaAgregar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        filaAgregar.setBackground(Estilos.FONDO);
        JTextField campoCambio = new JTextField(28);
        JButton botonAgregarCambio = Estilos.botonPrimario("Registrar cambio");
        botonAgregarCambio.addActionListener(e -> {
            String texto = campoCambio.getText().trim();
            if (texto.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Describe el cambio realizado.");
                return;
            }
            String marcaTiempo = LocalDateTime.now().format(FORMATO_HORA);
            historial.agregarCambio(marcaTiempo + " — " + texto);
            campoCambio.setText("");
            refrescarHistorial();
        });
        filaAgregar.add(new JLabel("Describe el cambio:"));
        filaAgregar.add(campoCambio);
        filaAgregar.add(botonAgregarCambio);

        modeloHistorial = new DefaultListModel<>();
        JList<String> listaHistorial = new JList<>(modeloHistorial);
        listaHistorial.setFont(Estilos.FUENTE_MONO);

        JPanel centro = new JPanel(new BorderLayout(8, 8));
        centro.setBackground(Estilos.PANEL);
        centro.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Estilos.BORDE),
                new EmptyBorder(12, 14, 12, 14)
        ));
        JLabel labelHistorial = new JLabel("Historial completo (el actual está marcado)");
        labelHistorial.setFont(Estilos.FUENTE_SECCION);
        labelHistorial.setForeground(Estilos.AZUL_OSCURO);
        centro.add(labelHistorial, BorderLayout.NORTH);
        centro.add(Estilos.scrollSinBorde(listaHistorial), BorderLayout.CENTER);

        JPanel sur = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        sur.setBackground(Estilos.FONDO);
        JButton botonDeshacer = Estilos.botonAccion("← Deshacer", Estilos.NARANJA_URGENTE);
        botonDeshacer.addActionListener(e -> {
            try {
                historial.deshacer();
                refrescarHistorial();
            } catch (RuntimeException ex) {
                JOptionPane.showMessageDialog(this, "No hay nada más que deshacer.");
            }
        });
        JButton botonRehacer = Estilos.botonAccion("Rehacer →", Estilos.VERDE_SALVIA);
        botonRehacer.addActionListener(e -> {
            try {
                historial.rehacer();
                refrescarHistorial();
            } catch (RuntimeException ex) {
                JOptionPane.showMessageDialog(this, "No hay nada más que rehacer.");
            }
        });
        sur.add(botonDeshacer);
        sur.add(botonRehacer);

        panel.add(filaAgregar, BorderLayout.NORTH);
        panel.add(centro, BorderLayout.CENTER);
        panel.add(sur, BorderLayout.SOUTH);
        return panel;
    }

    private void refrescarHistorial() {
        modeloHistorial.clear();
        String[] entradas = historial.verHistorialCompleto();
        for (String entrada : entradas) {
            modeloHistorial.addElement(entrada);
        }
        if (entradas.length == 0) {
            modeloHistorial.addElement("(todavía no hay cambios registrados)");
        }
    }

    // ---------------------------------------------------------------
    // PESTAÑA 2: Tareas recurrentes con lista circular
    // ---------------------------------------------------------------
    private JPanel crearPestanaRecurrencia() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBackground(Estilos.FONDO);
        panel.setBorder(new EmptyBorder(16, 20, 16, 20));

        JTextArea explicacion = new JTextArea(
                "La tarea \"Repasar apuntes\" se repite todos los lunes. Está modelada con una " +
                "lista CIRCULAR de 7 nodos (uno por día); al llegar a Domingo, el siguiente nodo " +
                "vuelve a ser Lunes automáticamente, sin necesidad de un caso especial en el código.");
        explicacion.setLineWrap(true);
        explicacion.setWrapStyleWord(true);
        explicacion.setEditable(false);
        explicacion.setFont(Estilos.FUENTE_NORMAL);
        explicacion.setForeground(Estilos.GRIS_TEXTO);
        explicacion.setBackground(Estilos.FONDO);

        modeloRecurrencia = new DefaultListModel<>();
        JList<String> listaRecurrencia = new JList<>(modeloRecurrencia);
        listaRecurrencia.setFont(Estilos.FUENTE_NORMAL);

        JPanel centro = new JPanel(new BorderLayout(8, 8));
        centro.setBackground(Estilos.PANEL);
        centro.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Estilos.BORDE),
                new EmptyBorder(12, 14, 12, 14)
        ));
        JLabel labelLista = new JLabel("Recorrido de varias semanas seguidas (avanzando por el círculo)");
        labelLista.setFont(Estilos.FUENTE_SECCION);
        labelLista.setForeground(Estilos.AZUL_OSCURO);
        centro.add(labelLista, BorderLayout.NORTH);
        centro.add(Estilos.scrollSinBorde(listaRecurrencia), BorderLayout.CENTER);

        JPanel sur = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        sur.setBackground(Estilos.FONDO);
        JButton botonSimular = Estilos.botonPrimario("Simular 10 días seguidos");
        botonSimular.addActionListener(e -> {
            String[] recorrido = tareaRecurrente.recorrerNVeces(10, new String[0]);
            modeloRecurrencia.clear();
            for (int i = 0; i < recorrido.length; i++) {
                modeloRecurrencia.addElement("Día " + (i + 1) + ": " + recorrido[i]);
            }
        });
        sur.add(botonSimular);

        panel.add(explicacion, BorderLayout.NORTH);
        panel.add(centro, BorderLayout.CENTER);
        panel.add(sur, BorderLayout.SOUTH);
        return panel;
    }
}
