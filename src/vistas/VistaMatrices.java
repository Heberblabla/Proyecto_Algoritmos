package vistas;

import estructuras.MatrizPlanificador;
import modelo.Dia;
import modelo.Tarea;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

/**
 * SEMANA 4: MATRICES
 * Una sola ventana con pestañas, una por cada variante de matriz pedida:
 *  - Vista de mes completo (filas=semanas, columnas=días)
 *  - Vista de horario por horas (filas=horas, columnas=días)
 *  - Matriz tridiagonal (visibilidad de notificaciones)
 *  - Matriz triangular inferior (plan de estudio progresivo)
 *  - Matriz simétrica (patrón mañana/tarde)
 */
public class VistaMatrices extends JFrame {

    public VistaMatrices() {
        super("Matrices — Mes, horario y patrones especiales");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(900, 650);
        setLocationRelativeTo(null);

        JPanel contenedor = new JPanel(new BorderLayout());
        contenedor.setBackground(Estilos.FONDO);

        contenedor.add(Estilos.panelConTitulo(
                "Matrices del planificador",
                "Cada pestaña es una matriz 2D distinta sobre el mismo concepto de horario"
        ), BorderLayout.NORTH);

        JTabbedPane pestanas = new JTabbedPane();
        pestanas.setFont(Estilos.FUENTE_NORMAL);
        pestanas.addTab("Vista de mes", crearPestanaMes());
        pestanas.addTab("Horario por horas", crearPestanaHorario());
        pestanas.addTab("Tridiagonal (notificaciones)", crearPestanaTridiagonal());
        pestanas.addTab("Triangular (plan progresivo)", crearPestanaTriangular());
        pestanas.addTab("Simétrica (mañana/tarde)", crearPestanaSimetrica());

        contenedor.add(pestanas, BorderLayout.CENTER);
        setContentPane(contenedor);
    }

    // ---------------------------------------------------------------
    // PESTAÑA 1: Vista de mes completo (filas = semanas, columnas = días)
    // ---------------------------------------------------------------
    private JPanel crearPestanaMes() {
        int numSemanas = 4;
        MatrizPlanificador matrizMes = new MatrizPlanificador(numSemanas, 7);

        // Datos de ejemplo para que la matriz no se vea vacía
        matrizMes.agregarTarea(0, 0, new Tarea("Entrega de informe"));
        matrizMes.agregarTarea(0, 2, new Tarea("Examen parcial"));
        matrizMes.agregarTarea(1, 4, new Tarea("Reunión de equipo"));
        matrizMes.agregarTarea(2, 1, new Tarea("Revisión de avances"));
        matrizMes.agregarTarea(3, 6, new Tarea("Cierre de mes"));

        String[] columnas = new String[8];
        columnas[0] = "";
        for (int j = 0; j < 7; j++) columnas[j + 1] = Dia.NOMBRES[j];

        DefaultTableModel modelo = new DefaultTableModel(columnas, 0);
        int[][] conteos = matrizMes.matrizDeConteos();
        String[] etiquetasFila = {"Semana 1", "Semana 2", "Semana 3", "Semana 4"};
        for (int i = 0; i < numSemanas; i++) {
            Object[] fila = new Object[8];
            fila[0] = etiquetasFila[i];
            for (int j = 0; j < 7; j++) {
                fila[j + 1] = conteos[i][j] + " tarea(s)";
            }
            modelo.addRow(fila);
        }

        JTable tabla = new JTable(modelo);
        Estilos.estilizarTabla(tabla);

        return envolverConDescripcion(tabla,
                "Matriz[fila][columna]: cada fila es una semana del mes, cada columna un día " +
                "(Lunes a Domingo). Acceder a matriz[2][1] da las tareas del Martes de la Semana 3.");
    }

    // ---------------------------------------------------------------
    // PESTAÑA 2: Horario por horas (filas = horas, columnas = días)
    // ---------------------------------------------------------------
    private JPanel crearPestanaHorario() {
        int horaInicio = 7;
        int horaFin = 21;
        int numHoras = horaFin - horaInicio + 1;

        MatrizPlanificador matrizHorario = new MatrizPlanificador(numHoras, 7);
        matrizHorario.agregarTarea(2, 0, new Tarea("Clase de Estructuras de Datos"));
        matrizHorario.agregarTarea(2, 2, new Tarea("Clase de Estructuras de Datos"));
        matrizHorario.agregarTarea(5, 1, new Tarea("Trabajo / práctica"));
        matrizHorario.agregarTarea(8, 4, new Tarea("Estudio personal"));

        String[] columnas = new String[8];
        columnas[0] = "Hora";
        for (int j = 0; j < 7; j++) columnas[j + 1] = Dia.NOMBRES[j];

        DefaultTableModel modelo = new DefaultTableModel(columnas, 0);
        int[][] conteos = matrizHorario.matrizDeConteos();
        for (int i = 0; i < numHoras; i++) {
            Object[] fila = new Object[8];
            fila[0] = (horaInicio + i) + ":00";
            for (int j = 0; j < 7; j++) {
                fila[j + 1] = conteos[i][j] > 0 ? conteos[i][j] + " tarea(s)" : "";
            }
            modelo.addRow(fila);
        }

        JTable tabla = new JTable(modelo);
        Estilos.estilizarTabla(tabla);

        return envolverConDescripcion(tabla,
                "Matriz[hora][día], igual a un horario de clases típico: cada fila es una franja " +
                "horaria y cada columna un día de la semana.");
    }

    // ---------------------------------------------------------------
    // PESTAÑA 3: Matriz tridiagonal — solo ayer, hoy y mañana
    // ---------------------------------------------------------------
    private JPanel crearPestanaTridiagonal() {
        MatrizPlanificador matriz = new MatrizPlanificador(1, 7);
        for (int j = 0; j < 7; j++) {
            matriz.agregarTarea(0, j, new Tarea("Notificación de " + Dia.NOMBRES[j]));
        }

        int hoy = 3; // ejemplo: Jueves es "hoy"
        boolean[][] visibilidad = matriz.calcularVisibilidadTridiagonal(0, hoy);

        DefaultTableModel modelo = new DefaultTableModel(Dia.NOMBRES, 0);
        Object[] fila = new Object[7];
        for (int j = 0; j < 7; j++) {
            fila[j] = visibilidad[0][j] ? "Visible" : "Oculta";
        }
        modelo.addRow(fila);

        JTable tabla = new JTable(modelo);
        Estilos.estilizarTabla(tabla);
        tabla.setDefaultRenderer(Object.class, new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value, boolean isSelected,
                                                             boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(t, value, isSelected, hasFocus, row, column);
                setHorizontalAlignment(CENTER);
                if ("Visible".equals(value)) {
                    setBackground(new Color(0xE3, 0xEF, 0xE1));
                    setForeground(Estilos.VERDE_SALVIA.darker());
                } else {
                    setBackground(Color.WHITE);
                    setForeground(new Color(0xAA, 0xAA, 0xAA));
                }
                return c;
            }
        });

        return envolverConDescripcion(tabla,
                "Matriz tridiagonal: en una matriz tridiagonal real solo hay valores distintos de " +
                "cero en la diagonal principal y sus dos vecinas. Aquí 'hoy' es Jueves, así que solo " +
                "se muestran notificaciones de Miércoles, Jueves y Viernes (días adyacentes); el resto " +
                "queda oculto, igual que las posiciones fuera de esas tres diagonales valdrían cero.");
    }

    // ---------------------------------------------------------------
    // PESTAÑA 4: Matriz triangular inferior — plan de estudio progresivo
    // ---------------------------------------------------------------
    private JPanel crearPestanaTriangular() {
        int numSemanas = 5;
        MatrizPlanificador matriz = new MatrizPlanificador(numSemanas, numSemanas);

        String[] temas = {"Tema 1", "Tema 2", "Tema 3", "Tema 4", "Tema 5"};
        // Cada semana i repasa los temas 0..i (triangular inferior, incluida la diagonal)
        for (int i = 0; i < numSemanas; i++) {
            for (int j = 0; j <= i; j++) {
                matriz.agregarTarea(i, j, new Tarea("Repasar " + temas[j]));
            }
        }

        String[] columnas = new String[numSemanas + 1];
        columnas[0] = "Semana \\ Tema";
        for (int j = 0; j < numSemanas; j++) columnas[j + 1] = temas[j];

        String[][] vista = matriz.generarVistaTriangularInferior();
        DefaultTableModel modelo = new DefaultTableModel(columnas, 0);
        for (int i = 0; i < numSemanas; i++) {
            Object[] fila = new Object[numSemanas + 1];
            fila[0] = "Semana " + (i + 1);
            for (int j = 0; j < numSemanas; j++) {
                fila[j + 1] = vista[i][j];
            }
            modelo.addRow(fila);
        }

        JTable tabla = new JTable(modelo);
        Estilos.estilizarTabla(tabla);

        return envolverConDescripcion(tabla,
                "Matriz triangular inferior: cada semana (fila) solo puede repasar temas (columnas) " +
                "de semanas anteriores o la actual (columna <= fila). Las celdas por encima de la " +
                "diagonal principal quedan bloqueadas porque ese tema todavía no se ha visto.");
    }

    // ---------------------------------------------------------------
    // PESTAÑA 5: Matriz simétrica — patrón mañana/tarde
    // ---------------------------------------------------------------
    private JPanel crearPestanaSimetrica() {
        int n = 4;
        MatrizPlanificador matriz = new MatrizPlanificador(n, n);
        String[] franjas = {"Lun-mañana", "Lun-tarde", "Mar-mañana", "Mar-tarde"};

        // Construimos una matriz simétrica a propósito: M[i][j] tiene la
        // misma cantidad de tareas que M[j][i].
        int[][] patron = {
                {2, 1, 0, 1},
                {1, 3, 1, 0},
                {0, 1, 2, 1},
                {1, 0, 1, 2}
        };
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                for (int k = 0; k < patron[i][j]; k++) {
                    matriz.agregarTarea(i, j, new Tarea("Actividad"));
                }
            }
        }

        String[] columnas = new String[n + 1];
        columnas[0] = "";
        for (int j = 0; j < n; j++) columnas[j + 1] = franjas[j];

        int[][] conteos = matriz.matrizDeConteos();
        DefaultTableModel modelo = new DefaultTableModel(columnas, 0);
        for (int i = 0; i < n; i++) {
            Object[] fila = new Object[n + 1];
            fila[0] = franjas[i];
            for (int j = 0; j < n; j++) {
                fila[j + 1] = conteos[i][j];
            }
            modelo.addRow(fila);
        }

        JTable tabla = new JTable(modelo);
        Estilos.estilizarTabla(tabla);

        JPanel panel = envolverConDescripcion(tabla,
                "Matriz simétrica: M[i][j] == M[j][i] para todo i, j. Aquí comparamos la carga de " +
                "tareas entre franjas mañana/tarde de dos días; al ser simétrica, el patrón se ve " +
                "igual mirándolo desde cualquiera de las dos diagonales.");

        JLabel labelResultado = new JLabel("¿Es simétrica? " + (matriz.esSimetrica() ? "Sí ✓" : "No ✗"));
        labelResultado.setFont(Estilos.FUENTE_SECCION);
        labelResultado.setForeground(matriz.esSimetrica() ? Estilos.VERDE_SALVIA.darker() : Estilos.NARANJA_URGENTE);
        labelResultado.setBorder(new EmptyBorder(8, 0, 0, 0));
        panel.add(labelResultado, BorderLayout.SOUTH);

        return panel;
    }

    // ---------------------------------------------------------------
    // Utilidades de presentación
    // ---------------------------------------------------------------

    private JPanel envolverConDescripcion(JTable tabla, String descripcion) {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(Estilos.FONDO);
        panel.setBorder(new EmptyBorder(16, 20, 16, 20));

        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setBorder(BorderFactory.createLineBorder(Estilos.BORDE));

        JTextArea areaDescripcion = new JTextArea(descripcion);
        areaDescripcion.setLineWrap(true);
        areaDescripcion.setWrapStyleWord(true);
        areaDescripcion.setEditable(false);
        areaDescripcion.setFont(Estilos.FUENTE_NORMAL);
        areaDescripcion.setForeground(Estilos.GRIS_TEXTO);
        areaDescripcion.setBackground(Estilos.FONDO);
        areaDescripcion.setBorder(new EmptyBorder(8, 2, 0, 2));

        panel.add(scroll, BorderLayout.CENTER);
        panel.add(areaDescripcion, BorderLayout.NORTH);
        return panel;
    }
}
