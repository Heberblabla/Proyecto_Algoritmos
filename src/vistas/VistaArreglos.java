package vistas;

import modelo.Dia;
import modelo.Semana;
import modelo.Tarea;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.LocalDateTime;

/**
 * SEMANA 2-3: ARREGLOS
 * Ventana que demuestra:
 *  - Arreglo estático de 7 días (Semana).
 *  - Clonación de arreglo (guardar como plantilla).
 *  - Comparación de arreglos (semana actual vs. semana pasada).
 *  - Fusión de arreglos (combinar horario con otra persona).
 */
public class VistaArreglos extends JFrame {

    private Semana semanaActual;
    private Semana semanaAnterior; // referencia "congelada" para comparar
    private Semana plantillaGuardada;

    private JComboBox<String> comboDias;
    private DefaultListModel<String> modeloListaTareas;
    private JTextField campoTitulo;
    private JLabel labelEstado;

    public VistaArreglos() {
        super("Arreglos — Semana de tareas (7 días)");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(800, 600);
        setLocationRelativeTo(null);

        semanaActual = new Semana("Semana actual");
        semanaAnterior = null;
        plantillaGuardada = null;

        JPanel contenedor = new JPanel(new BorderLayout());
        contenedor.setBackground(Estilos.FONDO);

        contenedor.add(Estilos.panelConTitulo(
                "Arreglos: Semana de 7 días",
                "Dia[7] = arreglo estático (Lunes..Domingo), cada posición con su lista de tareas"
        ), BorderLayout.NORTH);

        contenedor.add(crearPanelCentral(), BorderLayout.CENTER);
        contenedor.add(crearPanelBotonesAcciones(), BorderLayout.SOUTH);

        setContentPane(contenedor);
        refrescarListaTareas();
    }

    private JPanel crearPanelCentral() {
        JPanel panel = new JPanel(new BorderLayout(16, 16));
        panel.setBackground(Estilos.FONDO);
        panel.setBorder(new EmptyBorder(16, 20, 16, 20));

        // ---- Panel izquierdo: agregar tarea a un día ----
        JPanel panelIzquierdo = new JPanel();
        panelIzquierdo.setLayout(new BoxLayout(panelIzquierdo, BoxLayout.Y_AXIS));
        panelIzquierdo.setBackground(Estilos.PANEL);
        panelIzquierdo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Estilos.BORDE),
                new EmptyBorder(16, 16, 16, 16)
        ));
        panelIzquierdo.setPreferredSize(new Dimension(260, 0));

        JLabel labelSeccion = new JLabel("Agregar tarea al día");
        labelSeccion.setFont(Estilos.FUENTE_SECCION);
        labelSeccion.setForeground(Estilos.AZUL_OSCURO);

        comboDias = new JComboBox<>(Dia.NOMBRES);
        comboDias.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        comboDias.addActionListener(e -> refrescarListaTareas());

        campoTitulo = new JTextField();
        campoTitulo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));

        JButton botonAgregar = Estilos.botonPrimario("Agregar tarea");
        botonAgregar.setAlignmentX(Component.LEFT_ALIGNMENT);
        botonAgregar.addActionListener(e -> agregarTarea());

        panelIzquierdo.add(labelSeccion);
        panelIzquierdo.add(Box.createVerticalStrut(12));
        panelIzquierdo.add(etiqueta("Día:"));
        panelIzquierdo.add(comboDias);
        panelIzquierdo.add(Box.createVerticalStrut(10));
        panelIzquierdo.add(etiqueta("Título de la tarea:"));
        panelIzquierdo.add(campoTitulo);
        panelIzquierdo.add(Box.createVerticalStrut(14));
        panelIzquierdo.add(botonAgregar);
        panelIzquierdo.add(Box.createVerticalGlue());

        for (Component c : panelIzquierdo.getComponents()) {
            if (c instanceof JComponent) {
                ((JComponent) c).setAlignmentX(Component.LEFT_ALIGNMENT);
            }
        }

        // ---- Panel derecho: tareas del día seleccionado ----
        JPanel panelDerecho = new JPanel(new BorderLayout(8, 8));
        panelDerecho.setBackground(Estilos.PANEL);
        panelDerecho.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Estilos.BORDE),
                new EmptyBorder(16, 16, 16, 16)
        ));

        JLabel labelTareasTitulo = new JLabel("Tareas del día seleccionado");
        labelTareasTitulo.setFont(Estilos.FUENTE_SECCION);
        labelTareasTitulo.setForeground(Estilos.AZUL_OSCURO);

        modeloListaTareas = new DefaultListModel<>();
        JList<String> listaTareas = new JList<>(modeloListaTareas);
        listaTareas.setFont(Estilos.FUENTE_NORMAL);

        panelDerecho.add(labelTareasTitulo, BorderLayout.NORTH);
        panelDerecho.add(Estilos.scrollSinBorde(listaTareas), BorderLayout.CENTER);

        panel.add(panelIzquierdo, BorderLayout.WEST);
        panel.add(panelDerecho, BorderLayout.CENTER);

        return panel;
    }

    private JLabel etiqueta(String texto) {
        JLabel label = new JLabel(texto);
        label.setFont(Estilos.FUENTE_NORMAL);
        label.setForeground(Estilos.GRIS_TEXTO);
        return label;
    }

    private JPanel crearPanelBotonesAcciones() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(Estilos.FONDO);
        panel.setBorder(new EmptyBorder(0, 20, 16, 20));

        JPanel filaBotones = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        filaBotones.setBackground(Estilos.FONDO);

        JButton botonGuardarPlantilla = Estilos.botonSecundario("Guardar como plantilla");
        botonGuardarPlantilla.addActionListener(e -> guardarComoPlantilla());

        JButton botonUsarPlantilla = Estilos.botonSecundario("Cargar plantilla guardada");
        botonUsarPlantilla.addActionListener(e -> cargarPlantilla());

        JButton botonCongelarSemana = Estilos.botonSecundario("Marcar como \"semana pasada\"");
        botonCongelarSemana.addActionListener(e -> congelarComoSemanaPasada());

        JButton botonComparar = Estilos.botonAccion("Comparar vs. semana pasada", Estilos.AZUL_MEDIO);
        botonComparar.addActionListener(e -> compararSemanas());

        JButton botonFusionar = Estilos.botonAccion("Fusionar con otra persona", Estilos.VERDE_SALVIA);
        botonFusionar.addActionListener(e -> fusionarConOtraPersona());

        filaBotones.add(botonGuardarPlantilla);
        filaBotones.add(botonUsarPlantilla);
        filaBotones.add(botonCongelarSemana);
        filaBotones.add(botonComparar);
        filaBotones.add(botonFusionar);

        labelEstado = new JLabel(" ");
        labelEstado.setFont(Estilos.FUENTE_NORMAL);
        labelEstado.setForeground(Estilos.GRIS_TEXTO);
        labelEstado.setBorder(new EmptyBorder(4, 4, 0, 0));

        panel.add(filaBotones);
        panel.add(labelEstado);
        return panel;
    }

    private int indiceDiaSeleccionado() {
        return comboDias.getSelectedIndex();
    }

    private void agregarTarea() {
        String titulo = campoTitulo.getText().trim();
        if (titulo.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Escribe un título para la tarea.");
            return;
        }
        Tarea tarea = new Tarea(titulo, "Sin categoría", Tarea.PRIORIDAD_MEDIA, null);
        semanaActual.getDia(indiceDiaSeleccionado()).agregarTarea(tarea);
        campoTitulo.setText("");
        refrescarListaTareas();
        setEstado("Tarea agregada a " + Dia.NOMBRES[indiceDiaSeleccionado()] + ".");
    }

    private void refrescarListaTareas() {
        modeloListaTareas.clear();
        Dia dia = semanaActual.getDia(indiceDiaSeleccionado());
        for (int i = 0; i < dia.cantidadTareas(); i++) {
            modeloListaTareas.addElement(dia.getTareas().obtener(i).toString());
        }
        if (dia.cantidadTareas() == 0) {
            modeloListaTareas.addElement("(sin tareas todavía)");
        }
    }

    private void guardarComoPlantilla() {
        plantillaGuardada = semanaActual.clonarComoPlantilla("Plantilla guardada");
        setEstado("Semana clonada y guardada como plantilla (arreglo independiente, "
                + plantillaGuardada.totalTareas() + " tareas copiadas).");
    }

    private void cargarPlantilla() {
        if (plantillaGuardada == null) {
            JOptionPane.showMessageDialog(this, "Todavía no has guardado ninguna plantilla.");
            return;
        }
        semanaActual = plantillaGuardada.clonarComoPlantilla("Semana actual (desde plantilla)");
        refrescarListaTareas();
        setEstado("Plantilla cargada como nueva semana actual (clon independiente).");
    }

    private void congelarComoSemanaPasada() {
        semanaAnterior = semanaActual.clonarComoPlantilla("Semana pasada (congelada)");
        setEstado("La semana actual se guardó como \"semana pasada\" para comparar más tarde. "
                + "Ahora puedes seguir editando la semana actual.");
    }

    private void compararSemanas() {
        if (semanaAnterior == null) {
            JOptionPane.showMessageDialog(this,
                    "Primero usa \"Marcar como semana pasada\" para tener algo con qué comparar.");
            return;
        }
        String reporte = semanaActual.compararCon(semanaAnterior);
        mostrarTextoEnDialogo("Comparación de semanas", reporte);
    }

    private void fusionarConOtraPersona() {
        Semana semanaOtraPersona = construirSemanaDeEjemploParaFusion();
        Semana fusionada = Semana.fusionar(semanaActual, semanaOtraPersona, "Semana fusionada (tú + compañero/a)");

        StringBuilder sb = new StringBuilder();
        sb.append("Se fusionó tu semana con la de un compañero/a de estudio de ejemplo.\n");
        sb.append("Total de tareas combinadas: ").append(fusionada.totalTareas()).append("\n\n");
        for (int i = 0; i < Semana.DIAS_POR_SEMANA; i++) {
            Dia dia = fusionada.getDia(i);
            sb.append(Dia.NOMBRES[i]).append(" (").append(dia.cantidadTareas()).append(" tareas):\n");
            for (int j = 0; j < dia.cantidadTareas(); j++) {
                sb.append("   - ").append(dia.getTareas().obtener(j).getTitulo()).append("\n");
            }
        }
        mostrarTextoEnDialogo("Fusión de horarios", sb.toString());
    }

    /** Genera una segunda semana de ejemplo para poder demostrar la fusión sin pedir más UI. */
    private Semana construirSemanaDeEjemploParaFusion() {
        Semana otra = new Semana("Semana del compañero/a");
        otra.getDia(0).agregarTarea(new Tarea("Repasar capítulo 3", "Estudio", Tarea.PRIORIDAD_ALTA, LocalDateTime.now().plusDays(1)));
        otra.getDia(2).agregarTarea(new Tarea("Práctica de ejercicios", "Estudio", Tarea.PRIORIDAD_MEDIA, null));
        otra.getDia(4).agregarTarea(new Tarea("Sesión de estudio en grupo", "Estudio", Tarea.PRIORIDAD_ALTA, LocalDateTime.now().plusDays(3)));
        return otra;
    }

    private void mostrarTextoEnDialogo(String titulo, String texto) {
        JTextArea area = new JTextArea(texto);
        area.setEditable(false);
        area.setFont(Estilos.FUENTE_MONO);
        area.setBackground(Estilos.PANEL);
        area.setBorder(new EmptyBorder(10, 10, 10, 10));
        JScrollPane scroll = new JScrollPane(area);
        scroll.setPreferredSize(new Dimension(480, 360));
        JOptionPane.showMessageDialog(this, scroll, titulo, JOptionPane.PLAIN_MESSAGE);
    }

    private void setEstado(String texto) {
        labelEstado.setText(texto);
    }
}
