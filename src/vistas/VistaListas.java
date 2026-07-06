package vistas;

import estructuras.ListaEnlazada;
import estructuras.Pila;
import modelo.Tarea;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.Comparator;

/**
 * SEMANA 7-8: LISTAS ENLAZADAS SIMPLES
 *  - Lista de tareas de un día específico: insertar, eliminar, recorrer.
 *  - "Deshacer última tarea agregada" usando una pila.
 *  - Invertir el orden de tareas completadas (más reciente primero).
 *  - Fusionar dos listas ya ordenadas por prioridad.
 */
public class VistaListas extends JFrame {

    private ListaEnlazada<Tarea> listaDelDia;
    private Pila<Tarea> pilaDeshacer; // guarda las tareas agregadas, para poder deshacer
    private DefaultListModel<String> modeloLista;

    private JTextField campoTitulo;
    private JComboBox<String> comboPrioridad;
    private JLabel labelEstado;

    public VistaListas() {
        super("Listas enlazadas — Tareas de un día específico");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(880, 640);
        setLocationRelativeTo(null);

        listaDelDia = new ListaEnlazada<>();
        pilaDeshacer = new Pila<>();

        JPanel contenedor = new JPanel(new BorderLayout());
        contenedor.setBackground(Estilos.FONDO);

        contenedor.add(Estilos.panelConTitulo(
                "Lista enlazada: tareas de un día",
                "Insertar, eliminar, deshacer con pila, invertir y fusionar listas ordenadas"
        ), BorderLayout.NORTH);

        contenedor.add(crearPanelCentral(), BorderLayout.CENTER);
        contenedor.add(crearPanelInferior(), BorderLayout.SOUTH);

        setContentPane(contenedor);
        refrescarLista();
    }

    private JPanel crearPanelCentral() {
        JPanel panel = new JPanel(new BorderLayout(16, 16));
        panel.setBackground(Estilos.FONDO);
        panel.setBorder(new EmptyBorder(16, 20, 0, 20));

        // --- izquierda: formulario de inserción ---
        JPanel formulario = new JPanel();
        formulario.setLayout(new BoxLayout(formulario, BoxLayout.Y_AXIS));
        formulario.setBackground(Estilos.PANEL);
        formulario.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Estilos.BORDE),
                new EmptyBorder(16, 16, 16, 16)
        ));
        formulario.setPreferredSize(new Dimension(260, 0));

        JLabel labelSeccion = new JLabel("Nueva tarea para hoy");
        labelSeccion.setFont(Estilos.FUENTE_SECCION);
        labelSeccion.setForeground(Estilos.AZUL_OSCURO);

        campoTitulo = new JTextField();
        campoTitulo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));

        comboPrioridad = new JComboBox<>(new String[]{"Baja", "Media", "Alta"});
        comboPrioridad.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));

        JButton botonInsertarInicio = Estilos.botonPrimario("Insertar al inicio");
        botonInsertarInicio.addActionListener(e -> insertarTarea(true));

        JButton botonInsertarFinal = Estilos.botonSecundario("Insertar al final");
        botonInsertarFinal.addActionListener(e -> insertarTarea(false));

        JButton botonDeshacer = Estilos.botonAccion("Deshacer última agregada", Estilos.NARANJA_URGENTE);
        botonDeshacer.addActionListener(e -> deshacerUltimaTarea());

        JButton botonInvertir = Estilos.botonSecundario("Ver invertida (más reciente primero)");
        botonInvertir.addActionListener(e -> mostrarListaInvertida());

        JButton botonFusionar = Estilos.botonSecundario("Fusionar con lista de ejemplo");
        botonFusionar.addActionListener(e -> fusionarConListaEjemplo());

        for (Component c : new Component[]{labelSeccion, campoTitulo, comboPrioridad,
                botonInsertarInicio, botonInsertarFinal, botonDeshacer, botonInvertir, botonFusionar}) {
            if (c instanceof JComponent) ((JComponent) c).setAlignmentX(Component.LEFT_ALIGNMENT);
        }

        formulario.add(labelSeccion);
        formulario.add(Box.createVerticalStrut(10));
        formulario.add(etiqueta("Título:"));
        formulario.add(campoTitulo);
        formulario.add(Box.createVerticalStrut(8));
        formulario.add(etiqueta("Prioridad:"));
        formulario.add(comboPrioridad);
        formulario.add(Box.createVerticalStrut(14));
        formulario.add(botonInsertarInicio);
        formulario.add(Box.createVerticalStrut(6));
        formulario.add(botonInsertarFinal);
        formulario.add(Box.createVerticalStrut(14));
        formulario.add(botonDeshacer);
        formulario.add(Box.createVerticalStrut(14));
        formulario.add(botonInvertir);
        formulario.add(Box.createVerticalStrut(6));
        formulario.add(botonFusionar);
        formulario.add(Box.createVerticalGlue());

        // --- derecha: lista actual ---
        JPanel panelLista = new JPanel(new BorderLayout(8, 8));
        panelLista.setBackground(Estilos.PANEL);
        panelLista.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Estilos.BORDE),
                new EmptyBorder(16, 16, 16, 16)
        ));

        JLabel labelListaTitulo = new JLabel("Tareas de hoy (orden de la lista)");
        labelListaTitulo.setFont(Estilos.FUENTE_SECCION);
        labelListaTitulo.setForeground(Estilos.AZUL_OSCURO);

        modeloLista = new DefaultListModel<>();
        JList<String> lista = new JList<>(modeloLista);
        lista.setFont(Estilos.FUENTE_NORMAL);

        JButton botonEliminarSeleccionada = Estilos.botonSecundario("Eliminar tarea seleccionada");
        botonEliminarSeleccionada.addActionListener(e -> eliminarSeleccionada(lista));

        JPanel sur = new JPanel(new FlowLayout(FlowLayout.LEFT));
        sur.setBackground(Estilos.PANEL);
        sur.add(botonEliminarSeleccionada);

        panelLista.add(labelListaTitulo, BorderLayout.NORTH);
        panelLista.add(Estilos.scrollSinBorde(lista), BorderLayout.CENTER);
        panelLista.add(sur, BorderLayout.SOUTH);

        panel.add(formulario, BorderLayout.WEST);
        panel.add(panelLista, BorderLayout.CENTER);
        return panel;
    }

    private JPanel crearPanelInferior() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Estilos.FONDO);
        panel.setBorder(new EmptyBorder(10, 20, 16, 20));
        labelEstado = new JLabel(" ");
        labelEstado.setFont(Estilos.FUENTE_NORMAL);
        labelEstado.setForeground(Estilos.GRIS_TEXTO);
        panel.add(labelEstado, BorderLayout.WEST);
        return panel;
    }

    private JLabel etiqueta(String texto) {
        JLabel label = new JLabel(texto);
        label.setFont(Estilos.FUENTE_NORMAL);
        label.setForeground(Estilos.GRIS_TEXTO);
        return label;
    }

    private void insertarTarea(boolean alInicio) {
        String titulo = campoTitulo.getText().trim();
        if (titulo.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Escribe un título para la tarea.");
            return;
        }
        int prioridad = comboPrioridad.getSelectedIndex() + 1;
        Tarea tarea = new Tarea(titulo, "Sin categoría", prioridad, null);

        if (alInicio) {
            listaDelDia.agregarInicio(tarea);
        } else {
            listaDelDia.agregarFinal(tarea);
        }
        pilaDeshacer.apilar(tarea); // se guarda para poder deshacer después

        campoTitulo.setText("");
        refrescarLista();
        setEstado("Tarea \"" + titulo + "\" insertada " + (alInicio ? "al inicio" : "al final") + ".");
    }

    private void deshacerUltimaTarea() {
        if (pilaDeshacer.estaVacia()) {
            JOptionPane.showMessageDialog(this, "No hay ninguna tarea agregada para deshacer.");
            return;
        }
        Tarea ultima = pilaDeshacer.desapilar();
        boolean eliminada = listaDelDia.eliminar(ultima);
        refrescarLista();
        setEstado(eliminada
                ? "Se deshizo: \"" + ultima.getTitulo() + "\" fue eliminada de la lista."
                : "La tarea ya no estaba en la lista (puede que la hayas eliminado manualmente antes).");
    }

    private void eliminarSeleccionada(JList<String> lista) {
        int indice = lista.getSelectedIndex();
        if (indice < 0 || indice >= listaDelDia.tamano()) {
            JOptionPane.showMessageDialog(this, "Selecciona una tarea de la lista para eliminar.");
            return;
        }
        Tarea eliminada = listaDelDia.eliminarEn(indice);
        refrescarLista();
        setEstado("Tarea eliminada: \"" + eliminada.getTitulo() + "\".");
    }

    private void mostrarListaInvertida() {
        ListaEnlazada<Tarea> invertida = listaDelDia.invertida();
        StringBuilder sb = new StringBuilder();
        sb.append("Esta es una NUEVA lista invertida (la original no cambia):\n\n");
        for (int i = 0; i < invertida.tamano(); i++) {
            sb.append((i + 1)).append(". ").append(invertida.obtener(i).getTitulo()).append("\n");
        }
        if (invertida.tamano() == 0) sb.append("(la lista está vacía)");
        mostrarTextoEnDialogo("Lista invertida", sb.toString());
    }

    private void fusionarConListaEjemplo() {
        ListaEnlazada<Tarea> listaEjemplo = new ListaEnlazada<>();
        listaEjemplo.agregarFinal(new Tarea("Tarea de ejemplo A", "Sin categoría", Tarea.PRIORIDAD_BAJA, null));
        listaEjemplo.agregarFinal(new Tarea("Tarea de ejemplo B", "Sin categoría", Tarea.PRIORIDAD_ALTA, null));
        listaEjemplo.agregarFinal(new Tarea("Tarea de ejemplo C", "Sin categoría", Tarea.PRIORIDAD_MEDIA, null));

        Comparator<Tarea> porPrioridadDescendente =
                (a, b) -> Integer.compare(b.getPrioridad(), a.getPrioridad());

        // Para fusionar correctamente, primero hay que asegurarse de que
        // ambas listas estén ordenadas con el mismo criterio.
        ListaEnlazada<Tarea> miListaOrdenada = ordenarPorPrioridad(listaDelDia, porPrioridadDescendente);
        ListaEnlazada<Tarea> ejemploOrdenado = ordenarPorPrioridad(listaEjemplo, porPrioridadDescendente);

        ListaEnlazada<Tarea> fusionada = miListaOrdenada.fusionarOrdenada(ejemploOrdenado, porPrioridadDescendente);

        StringBuilder sb = new StringBuilder();
        sb.append("Lista fusionada y ordenada por prioridad (alta primero):\n\n");
        for (int i = 0; i < fusionada.tamano(); i++) {
            sb.append((i + 1)).append(". ").append(fusionada.obtener(i)).append("\n");
        }
        mostrarTextoEnDialogo("Fusión de listas ordenadas", sb.toString());
    }

    /** Ordena con un algoritmo simple de inserción, usando solo la lista enlazada propia. */
    private ListaEnlazada<Tarea> ordenarPorPrioridad(ListaEnlazada<Tarea> original, Comparator<Tarea> comparador) {
        ListaEnlazada<Tarea> resultado = new ListaEnlazada<>();
        for (int i = 0; i < original.tamano(); i++) {
            Tarea tarea = original.obtener(i);
            int posicion = 0;
            while (posicion < resultado.tamano() && comparador.compare(resultado.obtener(posicion), tarea) <= 0) {
                posicion++;
            }
            resultado.insertarEn(posicion, tarea);
        }
        return resultado;
    }

    private void refrescarLista() {
        modeloLista.clear();
        for (int i = 0; i < listaDelDia.tamano(); i++) {
            modeloLista.addElement((i + 1) + ". " + listaDelDia.obtener(i).toString());
        }
        if (listaDelDia.tamano() == 0) {
            modeloLista.addElement("(sin tareas todavía)");
        }
    }

    private void mostrarTextoEnDialogo(String titulo, String texto) {
        JTextArea area = new JTextArea(texto);
        area.setEditable(false);
        area.setFont(Estilos.FUENTE_MONO);
        area.setBackground(Estilos.PANEL);
        area.setBorder(new EmptyBorder(10, 10, 10, 10));
        JScrollPane scroll = new JScrollPane(area);
        scroll.setPreferredSize(new Dimension(440, 320));
        JOptionPane.showMessageDialog(this, scroll, titulo, JOptionPane.PLAIN_MESSAGE);
    }

    private void setEstado(String texto) {
        labelEstado.setText(texto);
    }
}
