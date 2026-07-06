package vistas;

import estructuras.ColaArregloCircular;
import estructuras.ColaListaEnlazada;
import estructuras.ColaPrioridad;
import estructuras.ComparadorRendimientoColas;
import modelo.Tarea;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.LocalDateTime;

/**
 * SEMANA 6 y 12: COLAS
 * Pestaña 1: cola FIFO de tareas pendientes, implementada dos veces
 *            (arreglo circular y lista enlazada) para comparar rendimiento.
 * Pestaña 2: cola de prioridad para tareas urgentes / con fecha cercana.
 */
public class VistaColas extends JFrame {

    private ColaArregloCircular<Tarea> colaArreglo;
    private ColaListaEnlazada<Tarea> colaLista;
    private DefaultListModel<String> modeloListaPendientesArreglo;
    private DefaultListModel<String> modeloListaPendientesLista;
    private JTextField campoTituloFifo;

    private ColaPrioridad colaPrioridad;
    private DefaultListModel<String> modeloListaPrioridad;
    private JTextField campoTituloPrioridad;
    private JComboBox<String> comboPrioridad;

    public VistaColas() {
        super("Colas — Pendientes (FIFO) y Prioridad");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(950, 650);
        setLocationRelativeTo(null);

        colaArreglo = new ColaArregloCircular<>();
        colaLista = new ColaListaEnlazada<>();
        colaPrioridad = new ColaPrioridad();

        JPanel contenedor = new JPanel(new BorderLayout());
        contenedor.setBackground(Estilos.FONDO);

        contenedor.add(Estilos.panelConTitulo(
                "Colas: pendientes en orden de llegada y por prioridad",
                "FIFO con dos implementaciones (arreglo circular vs. lista enlazada) + cola de prioridad"
        ), BorderLayout.NORTH);

        JTabbedPane pestanas = new JTabbedPane();
        pestanas.setFont(Estilos.FUENTE_NORMAL);
        pestanas.addTab("Pendientes (FIFO)", crearPestanaFifo());
        pestanas.addTab("Urgentes (prioridad)", crearPestanaPrioridad());

        contenedor.add(pestanas, BorderLayout.CENTER);
        setContentPane(contenedor);
    }

    // ---------------------------------------------------------------
    // PESTAÑA FIFO: arreglo circular vs lista enlazada
    // ---------------------------------------------------------------
    private JPanel crearPestanaFifo() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBackground(Estilos.FONDO);
        panel.setBorder(new EmptyBorder(16, 20, 16, 20));

        // --- fila superior: agregar nueva tarea pendiente ---
        JPanel filaAgregar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        filaAgregar.setBackground(Estilos.FONDO);
        campoTituloFifo = new JTextField(22);
        JButton botonEncolar = Estilos.botonPrimario("Encolar tarea (llega ahora)");
        botonEncolar.addActionListener(e -> encolarTarea());
        JButton botonDesencolarArreglo = Estilos.botonSecundario("Atender siguiente (arreglo)");
        botonDesencolarArreglo.addActionListener(e -> desencolarArreglo());
        JButton botonDesencolarLista = Estilos.botonSecundario("Atender siguiente (lista)");
        botonDesencolarLista.addActionListener(e -> desencolarLista());

        filaAgregar.add(new JLabel("Nueva tarea pendiente:"));
        filaAgregar.add(campoTituloFifo);
        filaAgregar.add(botonEncolar);

        // --- dos columnas, una por implementación ---
        JPanel columnas = new JPanel(new GridLayout(1, 2, 16, 0));
        columnas.setBackground(Estilos.FONDO);

        modeloListaPendientesArreglo = new DefaultListModel<>();
        modeloListaPendientesLista = new DefaultListModel<>();

        columnas.add(crearColumnaCola("Implementación: Arreglo circular",
                modeloListaPendientesArreglo, botonDesencolarArreglo));
        columnas.add(crearColumnaCola("Implementación: Lista enlazada",
                modeloListaPendientesLista, botonDesencolarLista));

        // --- panel inferior: comparación de rendimiento ---
        JPanel panelRendimiento = new JPanel();
        panelRendimiento.setLayout(new BoxLayout(panelRendimiento, BoxLayout.Y_AXIS));
        panelRendimiento.setBackground(Estilos.PANEL);
        panelRendimiento.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Estilos.BORDE),
                new EmptyBorder(12, 16, 12, 16)
        ));

        JLabel labelTituloRendimiento = new JLabel("Comparar rendimiento (semana 12)");
        labelTituloRendimiento.setFont(Estilos.FUENTE_SECCION);
        labelTituloRendimiento.setForeground(Estilos.AZUL_OSCURO);

        JLabel labelResultadoRendimiento = new JLabel(" ");
        labelResultadoRendimiento.setFont(Estilos.FUENTE_MONO);
        labelResultadoRendimiento.setForeground(Estilos.GRIS_TEXTO);

        JButton botonMedir = Estilos.botonAccion("Medir con 100,000 operaciones", Estilos.AZUL_OSCURO);
        
        botonMedir.addActionListener(e -> {
            ComparadorRendimientoColas.Resultado r = ComparadorRendimientoColas.comparar(100_000);
            labelResultadoRendimiento.setText(String.format(
                    "<html>Arreglo circular: %.3f ms &nbsp;&nbsp;|&nbsp;&nbsp; Lista enlazada: %.3f ms</html>",
                    r.nanosArregloCircular / 1_000_000.0, r.nanosListaEnlazada / 1_000_000.0));
        });

        JPanel filaMedicion = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        filaMedicion.setBackground(Estilos.PANEL);
        filaMedicion.add(botonMedir);
        filaMedicion.add(labelResultadoRendimiento);

        panelRendimiento.add(labelTituloRendimiento);
        panelRendimiento.add(filaMedicion);

        JPanel norte = new JPanel(new BorderLayout());
        norte.setBackground(Estilos.FONDO);
        norte.add(filaAgregar, BorderLayout.NORTH);

        panel.add(norte, BorderLayout.NORTH);
        panel.add(columnas, BorderLayout.CENTER);
        panel.add(panelRendimiento, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel crearColumnaCola(String titulo, DefaultListModel<String> modelo, JButton botonAtender) {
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
        lista.setFont(Estilos.FUENTE_NORMAL);

        JPanel sur = new JPanel(new FlowLayout(FlowLayout.LEFT));
        sur.setBackground(Estilos.PANEL);
        sur.add(botonAtender);

        panel.add(label, BorderLayout.NORTH);
        panel.add(Estilos.scrollSinBorde(lista), BorderLayout.CENTER);
        panel.add(sur, BorderLayout.SOUTH);
        return panel;
    }

    private void encolarTarea() {
        String titulo = campoTituloFifo.getText().trim();
        if (titulo.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Escribe el título de la tarea pendiente.");
            return;
        }
        // Se encola la MISMA tarea conceptual en ambas implementaciones,
        // para que el usuario vea que se comportan igual (FIFO) aunque
        // estén implementadas de forma distinta por dentro.
        Tarea tarea = new Tarea(titulo);
        colaArreglo.encolar(tarea);
        colaLista.encolar(tarea.copia());
        campoTituloFifo.setText("");
        refrescarListasFifo();
    }

    private void desencolarArreglo() {
        if (colaArreglo.estaVacia()) {
            JOptionPane.showMessageDialog(this, "No hay tareas pendientes en la cola de arreglo circular.");
            return;
        }
        Tarea atendida = colaArreglo.desencolar();
        JOptionPane.showMessageDialog(this, "Atendida (arreglo circular): " + atendida.getTitulo());
        refrescarListasFifo();
    }

    private void desencolarLista() {
        if (colaLista.estaVacia()) {
            JOptionPane.showMessageDialog(this, "No hay tareas pendientes en la cola de lista enlazada.");
            return;
        }
        Tarea atendida = colaLista.desencolar();
        JOptionPane.showMessageDialog(this, "Atendida (lista enlazada): " + atendida.getTitulo());
        refrescarListasFifo();
    }

    private void refrescarListasFifo() {
        modeloListaPendientesArreglo.clear();
        Tarea[] arregloTareas = colaArreglo.comoArreglo(new Tarea[0]);
        for (Tarea t : arregloTareas) modeloListaPendientesArreglo.addElement(t.getTitulo());
        if (arregloTareas.length == 0) modeloListaPendientesArreglo.addElement("(vacía)");

        modeloListaPendientesLista.clear();
        Tarea[] listaTareas = colaLista.comoArreglo(new Tarea[0]);
        for (Tarea t : listaTareas) modeloListaPendientesLista.addElement(t.getTitulo());
        if (listaTareas.length == 0) modeloListaPendientesLista.addElement("(vacía)");
    }

    // ---------------------------------------------------------------
    // PESTAÑA PRIORIDAD
    // ---------------------------------------------------------------
    private JPanel crearPestanaPrioridad() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBackground(Estilos.FONDO);
        panel.setBorder(new EmptyBorder(16, 20, 16, 20));

        JPanel filaAgregar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        filaAgregar.setBackground(Estilos.FONDO);

        campoTituloPrioridad = new JTextField(18);
        comboPrioridad = new JComboBox<>(new String[]{"Baja", "Media", "Alta"});
        comboPrioridad.setSelectedIndex(2);

        JButton botonInsertar = Estilos.botonPrimario("Agregar tarea urgente");
        botonInsertar.addActionListener(e -> agregarTareaPrioridad());

        filaAgregar.add(new JLabel("Título:"));
        filaAgregar.add(campoTituloPrioridad);
        filaAgregar.add(new JLabel("Prioridad:"));
        filaAgregar.add(comboPrioridad);
        filaAgregar.add(botonInsertar);

        modeloListaPrioridad = new DefaultListModel<>();
        JList<String> listaPrioridad = new JList<>(modeloListaPrioridad);
        listaPrioridad.setFont(Estilos.FUENTE_NORMAL);

        JButton botonAtenderUrgente = Estilos.botonAccion("Atender la más urgente", Estilos.NARANJA_URGENTE);
        botonAtenderUrgente.addActionListener(e -> atenderMasUrgente());

        JPanel sur = new JPanel(new FlowLayout(FlowLayout.LEFT));
        sur.setBackground(Estilos.FONDO);
        sur.add(botonAtenderUrgente);

        JPanel centro = new JPanel(new BorderLayout(8, 8));
        centro.setBackground(Estilos.PANEL);
        centro.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Estilos.BORDE),
                new EmptyBorder(12, 14, 12, 14)
        ));
        JLabel labelLista = new JLabel("Tareas urgentes, ordenadas (la primera sale primero)");
        labelLista.setFont(Estilos.FUENTE_SECCION);
        labelLista.setForeground(Estilos.AZUL_OSCURO);
        centro.add(labelLista, BorderLayout.NORTH);
        centro.add(Estilos.scrollSinBorde(listaPrioridad), BorderLayout.CENTER);

        panel.add(filaAgregar, BorderLayout.NORTH);
        panel.add(centro, BorderLayout.CENTER);
        panel.add(sur, BorderLayout.SOUTH);

        return panel;
    }

    private void agregarTareaPrioridad() {
        String titulo = campoTituloPrioridad.getText().trim();
        if (titulo.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Escribe el título de la tarea.");
            return;
        }
        int prioridad = comboPrioridad.getSelectedIndex() + 1; // 1=baja,2=media,3=alta
        // Fecha límite de ejemplo: mientras más alta la prioridad, más cerca vence.
        LocalDateTime fechaLimite = LocalDateTime.now().plusHours(prioridad == 3 ? 2 : (prioridad == 2 ? 24 : 72));
        colaPrioridad.insertar(new Tarea(titulo, "Sin categoría", prioridad, fechaLimite));
        campoTituloPrioridad.setText("");
        refrescarListaPrioridad();
    }

    private void atenderMasUrgente() {
        if (colaPrioridad.estaVacia()) {
            JOptionPane.showMessageDialog(this, "No hay tareas urgentes pendientes.");
            return;
        }
        Tarea atendida = colaPrioridad.extraerMasUrgente();
        JOptionPane.showMessageDialog(this, "Atendida: " + atendida.getTitulo()
                + " (prioridad " + atendida.getPrioridadTexto() + ")");
        refrescarListaPrioridad();
    }

    private void refrescarListaPrioridad() {
        modeloListaPrioridad.clear();
        Tarea[] ordenadas = colaPrioridad.verTodasOrdenadas();
        for (Tarea t : ordenadas) {
            modeloListaPrioridad.addElement(t.toString());
        }
        if (ordenadas.length == 0) {
            modeloListaPrioridad.addElement("(sin tareas urgentes)");
        }
    }
}
