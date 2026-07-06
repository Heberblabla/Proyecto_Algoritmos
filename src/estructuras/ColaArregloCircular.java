package estructuras;

/**
 * SEMANA 6 y 12: COLA (FIFO) - VERSIÓN CON ARREGLO CIRCULAR
 * ----------------------------------------------------------
 * Las tareas pendientes del día, en orden de llegada, se modelan
 * como una cola. Esta versión usa un arreglo circular: cuando el
 * índice final llega al límite del arreglo, "da la vuelta" al inicio
 * en vez de desperdiciar espacio, como pide la semana 12 para comparar
 * con la versión basada en lista enlazada.
 */
public class ColaArregloCircular<T> {

    private Object[] datos;
    private int frente;     // índice del primer elemento
    private int cantidad;   // cantidad de elementos actualmente en la cola

    public ColaArregloCircular(int capacidadInicial) {
        datos = new Object[Math.max(capacidadInicial, 4)];
        frente = 0;
        cantidad = 0;
    }

    public ColaArregloCircular() {
        this(8);
    }

    public boolean estaVacia() { return cantidad == 0; }

    public int tamano() { return cantidad; }

    public void encolar(T elemento) {
        if (cantidad == datos.length) {
            redimensionar();
        }
        int posicionFinal = (frente + cantidad) % datos.length;
        datos[posicionFinal] = elemento;
        cantidad++;
    }

    @SuppressWarnings("unchecked")
    public T desencolar() {
        if (estaVacia()) {
            throw new RuntimeException("La cola está vacía.");
        }
        T elemento = (T) datos[frente];
        datos[frente] = null;
        frente = (frente + 1) % datos.length;
        cantidad--;
        return elemento;
    }

    @SuppressWarnings("unchecked")
    public T verFrente() {
        if (estaVacia()) {
            throw new RuntimeException("La cola está vacía.");
        }
        return (T) datos[frente];
    }

    private void redimensionar() {
        Object[] nuevo = new Object[datos.length * 2];
        for (int i = 0; i < cantidad; i++) {
            nuevo[i] = datos[(frente + i) % datos.length];
        }
        datos = nuevo;
        frente = 0;
    }

    @SuppressWarnings("unchecked")
    public T[] comoArreglo(T[] tipo) {
        T[] resultado = (T[]) java.lang.reflect.Array.newInstance(tipo.getClass().getComponentType(), cantidad);
        for (int i = 0; i < cantidad; i++) {
            resultado[i] = (T) datos[(frente + i) % datos.length];
        }
        return resultado;
    }
}
