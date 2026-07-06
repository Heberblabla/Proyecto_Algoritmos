package estructuras;

/**
 * SEMANA 11: PILA (LIFO)
 * ----------------------
 * Implementación propia de una pila usando un arreglo interno que
 * se redimensiona manualmente cuando se llena (sin usar java.util.Stack
 * ni ArrayList por debajo).
 *
 * Se usa para:
 *  - Deshacer la última tarea agregada (semana 7-8)
 *  - Deshacer/rehacer general de la app (semana 11)
 */
public class Pila<T> {

    private Object[] datos;
    private int tope; // índice del próximo espacio libre (= cantidad de elementos)

    public Pila() {
        datos = new Object[8];
        tope = 0;
    }

    public boolean estaVacia() {
        return tope == 0;
    }

    public int tamano() {
        return tope;
    }

    public void apilar(T elemento) {
        if (tope == datos.length) {
            redimensionar();
        }
        datos[tope] = elemento;
        tope++;
    }

    @SuppressWarnings("unchecked")
    public T desapilar() {
        if (estaVacia()) {
            throw new RuntimeException("La pila está vacía, no hay nada que desapilar.");
        }
        tope--;
        T elemento = (T) datos[tope];
        datos[tope] = null; // liberar referencia
        return elemento;
    }

    @SuppressWarnings("unchecked")
    public T verTope() {
        if (estaVacia()) {
            throw new RuntimeException("La pila está vacía.");
        }
        return (T) datos[tope - 1];
    }

    private void redimensionar() {
        Object[] nuevo = new Object[datos.length * 2];
        for (int i = 0; i < datos.length; i++) {
            nuevo[i] = datos[i];
        }
        datos = nuevo;
    }

    public void vaciar() {
        for (int i = 0; i < tope; i++) datos[i] = null;
        tope = 0;
    }

    @SuppressWarnings("unchecked")
    public T[] comoArreglo(T[] tipo) {
        // Devuelve los elementos del tope hacia la base, útil para mostrarlos en la UI.
        T[] resultado = (T[]) java.lang.reflect.Array.newInstance(tipo.getClass().getComponentType(), tope);
        for (int i = 0; i < tope; i++) {
            resultado[i] = (T) datos[tope - 1 - i];
        }
        return resultado;
    }
}
