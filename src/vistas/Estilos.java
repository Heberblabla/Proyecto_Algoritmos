package vistas;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Constantes y utilidades visuales compartidas por todas las ventanas,
 * para que el programa se vea consistente aunque cada vista sea una
 * clase / ventana independiente.
 */
public class Estilos {

    // Paleta: azul pizarra oscuro (estructura/confianza) + verde salvia (progreso/hecho)
    // + un acento cálido para urgencia/prioridad.
    public static final Color FONDO = new Color(0xF6, 0xF5, 0xF1);
    public static final Color PANEL = new Color(0xFF, 0xFF, 0xFF);
    public static final Color AZUL_OSCURO = new Color(0x21, 0x3A, 0x4D);
    public static final Color AZUL_MEDIO = new Color(0x3A, 0x5A, 0x73);
    public static final Color VERDE_SALVIA = new Color(0x6B, 0x8E, 0x6A);
    public static final Color NARANJA_URGENTE = new Color(0xD9, 0x7A, 0x3F);
    public static final Color GRIS_TEXTO = new Color(0x4A, 0x4A, 0x4A);
    public static final Color BORDE = new Color(0xDD, 0xDA, 0xD2);

    public static final Font FUENTE_TITULO = new Font("SansSerif", Font.BOLD, 20);
    public static final Font FUENTE_SUBTITULO = new Font("SansSerif", Font.PLAIN, 13);
    public static final Font FUENTE_SECCION = new Font("SansSerif", Font.BOLD, 14);
    public static final Font FUENTE_NORMAL = new Font("SansSerif", Font.PLAIN, 13);
    public static final Font FUENTE_MONO = new Font("Monospaced", Font.PLAIN, 13);

    public static JPanel panelConTitulo(String titulo, String subtitulo) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(AZUL_OSCURO);
        panel.setBorder(new EmptyBorder(16, 20, 16, 20));

        JLabel labelTitulo = new JLabel(titulo);
        labelTitulo.setFont(FUENTE_TITULO);
        labelTitulo.setForeground(Color.WHITE);

        JLabel labelSubtitulo = new JLabel(subtitulo);
        labelSubtitulo.setFont(FUENTE_SUBTITULO);
        labelSubtitulo.setForeground(new Color(0xCF, 0xDA, 0xE3));

        panel.add(labelTitulo);
        panel.add(Box.createVerticalStrut(4));
        panel.add(labelSubtitulo);
        return panel;
    }

    public static JButton botonPrimario(String texto) {
        JButton boton = new JButton(texto);
        boton.setFont(FUENTE_SECCION);
        boton.setBackground(AZUL_MEDIO);
        boton.setForeground(Color.WHITE);
        boton.setFocusPainted(false);
        boton.setBorder(new EmptyBorder(10, 18, 10, 18));
        boton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return boton;
    }

    public static JButton botonSecundario(String texto) {
        JButton boton = new JButton(texto);
        boton.setFont(FUENTE_NORMAL);
        boton.setBackground(PANEL);
        boton.setForeground(AZUL_OSCURO);
        boton.setFocusPainted(false);
        boton.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDE, 1),
                new EmptyBorder(8, 14, 8, 14)
        ));
        boton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return boton;
    }

    public static JButton botonAccion(String texto, Color color) {
        JButton boton = new JButton(texto);
        boton.setFont(FUENTE_NORMAL);
        boton.setBackground(color);
        boton.setForeground(Color.WHITE);
        boton.setFocusPainted(false);
        boton.setBorder(new EmptyBorder(8, 14, 8, 14));
        boton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return boton;
    }

    public static void estilizarTabla(JTable tabla) {
        tabla.setFont(FUENTE_NORMAL);
        tabla.setRowHeight(26);
        tabla.setGridColor(BORDE);
        tabla.setSelectionBackground(new Color(0xDC, 0xE6, 0xEC));
        tabla.setSelectionForeground(AZUL_OSCURO);
        tabla.getTableHeader().setFont(FUENTE_SECCION);
        tabla.getTableHeader().setBackground(AZUL_OSCURO);
        tabla.getTableHeader().setForeground(Color.WHITE);
        tabla.setShowGrid(true);
    }

    public static JScrollPane scrollSinBorde(Component contenido) {
        JScrollPane scroll = new JScrollPane(contenido);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        return scroll;
    }
}
