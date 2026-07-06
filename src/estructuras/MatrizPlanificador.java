package estructuras;

import modelo.Tarea;

/**
 * SEMANA 4: MATRICES
 * -------------------
 * Una sola clase que agrupa todas las variantes de matriz pedidas:
 *
 *  - Vista de mes completo: filas = semanas, columnas = días (lun-dom).
 *  - Vista de horario por horas: filas = horas, columnas = días.
 *  - Matriz tridiagonal: solo importan día anterior, hoy y siguiente.
 *  - Matriz triangular inferior: plan de estudio progresivo (cada semana
 *    solo repasa lo de semanas anteriores, nunca lo futuro).
 *  - Matriz simétrica: comparar el patrón mañana/tarde de la semana.
 *
 * Cada celda guarda una lista de tareas (puede ser null o vacía).
 */
public class MatrizPlanificador {

    private ListaEnlazada<Tarea>[][] celdas;
    private int filas;
    private int columnas;

    @SuppressWarnings("unchecked")
    public MatrizPlanificador(int filas, int columnas) {
        this.filas = filas;
        this.columnas = columnas;
        this.celdas = new ListaEnlazada[filas][columnas];
        for (int i = 0; i < filas; i++) {
            for (int j = 0; j < columnas; j++) {
                celdas[i][j] = new ListaEnlazada<>();
            }
        }
    }

    public int getFilas() { return filas; }
    public int getColumnas() { return columnas; }

    public void agregarTarea(int fila, int columna, Tarea tarea) {
        validarCelda(fila, columna);
        celdas[fila][columna].agregarFinal(tarea);
    }

    public ListaEnlazada<Tarea> getCelda(int fila, int columna) {
        validarCelda(fila, columna);
        return celdas[fila][columna];
    }

    private void validarCelda(int fila, int columna) {
        if (fila < 0 || fila >= filas || columna < 0 || columna >= columnas) {
            throw new IndexOutOfBoundsException("Celda fuera de rango: (" + fila + "," + columna + ")");
        }
    }

    /**
     * MATRIZ TRIDIAGONAL: "solo veo notificaciones del día anterior, hoy
     * y el siguiente". Devuelve una matriz booleana del mismo tamaño donde
     * true marca las celdas visibles (diagonal principal y sus dos vecinas).
     * Justifica el concepto: en una matriz tridiagonal solo hay valores
     * distintos de cero en la diagonal principal y las diagonales
     * inmediatamente superior e inferior; aquí el "valor" es la visibilidad
     * de notificaciones, que solo aplica a días adyacentes a hoy.
     */
    public boolean[][] calcularVisibilidadTridiagonal(int filaHoy, int columnaHoy) {
        boolean[][] visible = new boolean[filas][columnas];
        // Tratamos la matriz como una secuencia lineal de días recorriendo
        // fila por fila, y marcamos índice-1, índice, índice+1.
        int indiceHoy = filaHoy * columnas + columnaHoy;
        for (int i = 0; i < filas; i++) {
            for (int j = 0; j < columnas; j++) {
                int indice = i * columnas + j;
                if (Math.abs(indice - indiceHoy) <= 1) {
                    visible[i][j] = true;
                }
            }
        }
        return visible;
    }

    /**
     * MATRIZ TRIANGULAR INFERIOR: plan de estudio progresivo. La fila i
     * representa la semana i de estudio, la columna j representa el tema
     * de la semana j. Solo es válido repasar temas de semanas anteriores
     * o iguales (j <= i): por eso solo la parte triangular inferior
     * (incluyendo la diagonal) tiene contenido permitido.
     */
    public boolean esPosicionValidaTriangularInferior(int fila, int columna) {
        return columna <= fila;
    }

    /**
     * Devuelve una representación de la matriz aplicando la restricción
     * triangular inferior: las celdas por encima de la diagonal se
     * "bloquean" (se ignoran) aunque tengan tareas cargadas.
     */
    public String[][] generarVistaTriangularInferior() {
        String[][] vista = new String[filas][columnas];
        for (int i = 0; i < filas; i++) {
            for (int j = 0; j < columnas; j++) {
                if (esPosicionValidaTriangularInferior(i, j)) {
                    vista[i][j] = celdas[i][j].tamano() + " tarea(s)";
                } else {
                    vista[i][j] = "(bloqueado: tema futuro)";
                }
            }
        }
        return vista;
    }

    /**
     * MATRIZ SIMÉTRICA: compara el horario de esta semana contra un
     * patrón simétrico ideal (mismo número de tareas en la mañana que
     * en la tarde, espejadas). Una matriz es simétrica si M[i][j] == M[j][i]
     * para todo i, j. Aquí construimos una matriz cuadrada NxN (N = filas)
     * con la cantidad de tareas por celda y verificamos esa propiedad.
     */
    public boolean esSimetrica() {
        if (filas != columnas) return false;
        for (int i = 0; i < filas; i++) {
            for (int j = 0; j < columnas; j++) {
                if (celdas[i][j].tamano() != celdas[j][i].tamano()) {
                    return false;
                }
            }
        }
        return true;
    }

    /** Cantidad de tareas en cada celda, en forma de matriz de enteros (para mostrar en UI). */
    public int[][] matrizDeConteos() {
        int[][] conteos = new int[filas][columnas];
        for (int i = 0; i < filas; i++) {
            for (int j = 0; j < columnas; j++) {
                conteos[i][j] = celdas[i][j].tamano();
            }
        }
        return conteos;
    }
}
