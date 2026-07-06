package vistas;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Ventana principal de la aplicación. Desde aquí se abren las ventanas
 * independientes para cada bloque de estructuras de datos.
 */
public class MenuPrincipal extends JFrame {

    public MenuPrincipal() {
        super("Planificador Semanal - Menú Principal");
        //setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(620, 640);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel contenedor = new JPanel(new BorderLayout());
        contenedor.setBackground(Estilos.FONDO);

        contenedor.add(Estilos.panelConTitulo(
                "Planificador Semanal",
                "Estructuras de datos aplicadas a un planificador de tareas"
        ), BorderLayout.NORTH);

        JPanel listaOpciones = new JPanel();
        listaOpciones.setLayout(new BoxLayout(listaOpciones, BoxLayout.Y_AXIS));
        listaOpciones.setBackground(Estilos.FONDO);
        listaOpciones.setBorder(new EmptyBorder(20, 24, 20, 24));

        listaOpciones.add(crearTarjeta(
                "1. Arreglos — Semana de tareas",
                "Los 7 días como arreglo estático. Plantilla, comparar y fusionar semanas.",
                () -> new VistaArreglos().setVisible(true)
        ));
        listaOpciones.add(Box.createVerticalStrut(12));

        listaOpciones.add(crearTarjeta(
                "2. Matrices — Mes, horario y patrones",
                "Vista de mes, horario por horas, tridiagonal, triangular y simétrica.",
                () -> new VistaMatrices().setVisible(true)
        ));
        listaOpciones.add(Box.createVerticalStrut(12));

        listaOpciones.add(crearTarjeta(
                "3. Colas — Pendientes y prioridad",
                "Cola FIFO (arreglo circular vs. lista enlazada) y cola de prioridad.",
                () -> new VistaColas().setVisible(true)
        ));
        listaOpciones.add(Box.createVerticalStrut(12));

        listaOpciones.add(crearTarjeta(
                "4. Listas enlazadas — Tareas de un día",
                "Insertar, eliminar, deshacer (pila), invertir y fusionar listas ordenadas.",
                () -> new VistaListas().setVisible(true)
        ));
        listaOpciones.add(Box.createVerticalStrut(12));

        listaOpciones.add(crearTarjeta(
                "5. Lista doble y circular — Historial y recurrencia",
                "Deshacer/rehacer con lista doble; tareas recurrentes con lista circular.",
                () -> new VistaListasAvanzadas().setVisible(true)
        ));
        listaOpciones.add(Box.createVerticalStrut(12));

        listaOpciones.add(crearTarjeta(
                "6. Pilas — Deshacer/Rehacer general",
                "Historial de acciones de toda la app, no solo de tareas.",
                () -> new VistaPilas().setVisible(true)
        ));
        listaOpciones.add(Box.createVerticalStrut(12));

        listaOpciones.add(crearTarjeta(
                "7. Árbol binario — Categorías y subcategorías",
                "Trabajo, Estudio, Personal. Recorridos inorden, preorden y postorden.",
                () -> new VistaArboles().setVisible(true)
        ));

        JScrollPane scroll = Estilos.scrollSinBorde(listaOpciones);
        scroll.getViewport().setBackground(Estilos.FONDO);
        contenedor.add(scroll, BorderLayout.CENTER);

        setContentPane(contenedor);
    }

    private JPanel crearTarjeta(String titulo, String descripcion, Runnable accion) {
        JPanel tarjeta = new JPanel();
        tarjeta.setLayout(new BoxLayout(tarjeta, BoxLayout.Y_AXIS));
        tarjeta.setBackground(Estilos.PANEL);
        tarjeta.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Estilos.BORDE, 1),
                new EmptyBorder(14, 16, 14, 16)
        ));
        tarjeta.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));
        tarjeta.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JLabel labelTitulo = new JLabel(titulo);
        labelTitulo.setFont(Estilos.FUENTE_SECCION);
        labelTitulo.setForeground(Estilos.AZUL_OSCURO);

        JLabel labelDescripcion = new JLabel(descripcion);
        labelDescripcion.setFont(Estilos.FUENTE_NORMAL);
        labelDescripcion.setForeground(Estilos.GRIS_TEXTO);

        tarjeta.add(labelTitulo);
        tarjeta.add(Box.createVerticalStrut(4));
        tarjeta.add(labelDescripcion);

            tarjeta.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                accion.run();
                
            }
            @Override
            public void mouseEntered(MouseEvent e) {
                tarjeta.setBackground(new Color(0xEF, 0xF3, 0xF6));
            }
            @Override
            public void mouseExited(MouseEvent e) {
                tarjeta.setBackground(Estilos.PANEL);
            }
        });

        return tarjeta;
    }
}
