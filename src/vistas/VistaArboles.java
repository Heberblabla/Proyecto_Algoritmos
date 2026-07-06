package vistas;

import estructuras.ArbolBinario;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * SEMANA 13: ÁRBOL BINARIO
 * Categorías de tareas (Trabajo, Estudio, Personal) con subcategorías,
 * organizadas como árbol binario de búsqueda ordenado alfabéticamente.
 *  - Inorden: lista todo alfabéticamente.
 *  - Preorden: exporta como esquema/jerarquía con sangría.
 *  - Postorden: incluido por completitud académica.
 */
public class VistaArboles extends JFrame {

    private ArbolBinario arbol;
    private DefaultListModel<String> modeloRecorrido;
    private JLabel labelCantidadNodos;

    public VistaArboles() {
        super("Árbol binario — Categorías y subcategorías");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(880, 620);
        setLocationRelativeTo(null);

        arbol = new ArbolBinario();
        // Datos de ejemplo: categorías principales + subcategorías
        for (String categoria : new String[]{
                "Trabajo", "Estudio", "Personal",
                "Trabajo - Reuniones", "Trabajo - Informes",
                "Estudio - Matemáticas", "Estudio - Programación",
                "Personal - Salud", "Personal - Finanzas"
        }) {
            arbol.insertar(categoria);
        }

        JPanel contenedor = new JPanel(new BorderLayout());
        contenedor.setBackground(Estilos.FONDO);

        contenedor.add(Estilos.panelConTitulo(
                "Árbol binario de categorías",
                "Árbol binario de búsqueda ordenado alfabéticamente, con subcategorías"
        ), BorderLayout.NORTH);

        contenedor.add(crearPanelCentral(), BorderLayout.CENTER);
        setContentPane(contenedor);
        refrescarRecorrido("inorden");
    }

    private JPanel crearPanelCentral() {
        JPanel panel = new JPanel(new BorderLayout(16, 16));
        panel.setBackground(Estilos.FONDO);
        panel.setBorder(new EmptyBorder(16, 20, 16, 20));

        // --- izquierda: agregar / eliminar categorías ---
        JPanel formulario = new JPanel();
        formulario.setLayout(new BoxLayout(formulario, BoxLayout.Y_AXIS));
        formulario.setBackground(Estilos.PANEL);
        formulario.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Estilos.BORDE),
                new EmptyBorder(16, 16, 16, 16)
        ));
        formulario.setPreferredSize(new Dimension(280, 0));

        JLabel labelTitulo = new JLabel("Gestionar categorías");
        labelTitulo.setFont(Estilos.FUENTE_SECCION);
        labelTitulo.setForeground(Estilos.AZUL_OSCURO);

        labelCantidadNodos = new JLabel(" ");
        labelCantidadNodos.setFont(Estilos.FUENTE_NORMAL);
        labelCantidadNodos.setForeground(Estilos.GRIS_TEXTO);

        JTextField campoCategoria = new JTextField();
        campoCategoria.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        campoCategoria.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton botonInsertar = Estilos.botonPrimario("Agregar categoría");
        botonInsertar.setAlignmentX(Component.LEFT_ALIGNMENT);
        botonInsertar.addActionListener(e -> {
            String nombre = campoCategoria.getText().trim();
            if (nombre.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Escribe el nombre de la categoría. " +
                        "Sugerencia: usa \"Categoría - Subcategoría\" para subcategorías.");
                return;
            }
            arbol.insertar(nombre);
            campoCategoria.setText("");
            actualizarContador();
            refrescarRecorridoActual();
        });

        JButton botonEliminar = Estilos.botonSecundario("Eliminar categoría escrita arriba");
        botonEliminar.setAlignmentX(Component.LEFT_ALIGNMENT);
        botonEliminar.addActionListener(e -> {
            String nombre = campoCategoria.getText().trim();
            if (nombre.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Escribe el nombre exacto de la categoría a eliminar.");
                return;
            }
            boolean eliminada = arbol.eliminar(nombre);
            if (!eliminada) {
                JOptionPane.showMessageDialog(this, "No se encontró esa categoría.");
            }
            campoCategoria.setText("");
            actualizarContador();
            refrescarRecorridoActual();
        });

        JLabel labelRecorridoTitulo = new JLabel("Tipo de recorrido a mostrar:");
        labelRecorridoTitulo.setFont(Estilos.FUENTE_NORMAL);
        labelRecorridoTitulo.setForeground(Estilos.GRIS_TEXTO);
        labelRecorridoTitulo.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton botonInorden = Estilos.botonSecundario("Inorden (alfabético)");
        botonInorden.setAlignmentX(Component.LEFT_ALIGNMENT);
        botonInorden.addActionListener(e -> refrescarRecorrido("inorden"));

        JButton botonPreorden = Estilos.botonSecundario("Preorden (esquema/jerarquía)");
        botonPreorden.setAlignmentX(Component.LEFT_ALIGNMENT);
        botonPreorden.addActionListener(e -> refrescarRecorrido("preorden"));

        JButton botonPostorden = Estilos.botonSecundario("Postorden");
        botonPostorden.setAlignmentX(Component.LEFT_ALIGNMENT);
        botonPostorden.addActionListener(e -> refrescarRecorrido("postorden"));

        formulario.add(labelTitulo);
        formulario.add(Box.createVerticalStrut(4));
        formulario.add(labelCantidadNodos);
        formulario.add(Box.createVerticalStrut(14));
        formulario.add(campoCategoria);
        formulario.add(Box.createVerticalStrut(8));
        formulario.add(botonInsertar);
        formulario.add(Box.createVerticalStrut(6));
        formulario.add(botonEliminar);
        formulario.add(Box.createVerticalStrut(20));
        formulario.add(labelRecorridoTitulo);
        formulario.add(Box.createVerticalStrut(8));
        formulario.add(botonInorden);
        formulario.add(Box.createVerticalStrut(6));
        formulario.add(botonPreorden);
        formulario.add(Box.createVerticalStrut(6));
        formulario.add(botonPostorden);
        formulario.add(Box.createVerticalGlue());

        // --- derecha: resultado del recorrido ---
        JPanel panelResultado = new JPanel(new BorderLayout(8, 8));
        panelResultado.setBackground(Estilos.PANEL);
        panelResultado.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Estilos.BORDE),
                new EmptyBorder(16, 16, 16, 16)
        ));

        JLabel labelResultadoTitulo = new JLabel("Resultado del recorrido");
        labelResultadoTitulo.setFont(Estilos.FUENTE_SECCION);
        labelResultadoTitulo.setForeground(Estilos.AZUL_OSCURO);

        modeloRecorrido = new DefaultListModel<>();
        JList<String> listaRecorrido = new JList<>(modeloRecorrido);
        listaRecorrido.setFont(Estilos.FUENTE_MONO);

        panelResultado.add(labelResultadoTitulo, BorderLayout.NORTH);
        panelResultado.add(Estilos.scrollSinBorde(listaRecorrido), BorderLayout.CENTER);

        panel.add(formulario, BorderLayout.WEST);
        panel.add(panelResultado, BorderLayout.CENTER);

        actualizarContador();
        return panel;
    }

    private String ultimoTipoRecorrido = "inorden";

    private void refrescarRecorridoActual() {
        refrescarRecorrido(ultimoTipoRecorrido);
    }

    private void refrescarRecorrido(String tipo) {
        ultimoTipoRecorrido = tipo;
        modeloRecorrido.clear();
        String[] resultado;
        switch (tipo) {
            case "preorden":
                resultado = arbol.recorridoPreorden();
                break;
            case "postorden":
                resultado = arbol.recorridoPostorden();
                break;
            default:
                resultado = arbol.recorridoInorden();
        }
        for (String item : resultado) {
            modeloRecorrido.addElement(item);
        }
        if (resultado.length == 0) {
            modeloRecorrido.addElement("(árbol vacío)");
        }
    }

    private void actualizarContador() {
        labelCantidadNodos.setText("Categorías totales: " + arbol.cantidadNodos());
    }
}
