package estructuras;

/**
 * SEMANA 6 y 12: COLA (FIFO) - VERSIÓN CON LISTA ENLAZADA
 * ----------------------------------------------------------
 * Misma idea que ColaArregloCircular (tareas pendientes en orden de
 * llegada), pero implementada con nodos enlazados en vez de un arreglo.
 * Se usa para comparar el rendimiento de ambas implementaciones,
 * tal como pide la semana 12 (¿cuál es más rápida para encolar/desencolar
 * en distintos escenarios?).
 */
public class ColaListaEnlazada<T> {

    private class Nodo {
        T dato;
        Nodo siguiente;
        Nodo(T dato) { this.dato = dato; }
    }

    private Nodo frente;
    private Nodo final_;
    private int cantidad;

    public ColaListaEnlazada() {
        frente = null;
        final_ = null;
        cantidad = 0;
    }

    public boolean estaVacia() { return cantidad == 0; }

    public int tamano() { return cantidad; }

    public void encolar(T elemento) {
        Nodo nuevo = new Nodo(elemento);
        if (final_ == null) {
            frente = nuevo;
            final_ = nuevo;
        } else {
            final_.siguiente = nuevo;
            final_ = nuevo;
        }
        cantidad++;
    }

    public T desencolar() {
        if (estaVacia()) {
            throw new RuntimeException("La cola está vacía.");
        }
        T dato = frente.dato;
        frente = frente.siguiente;
        if (frente == null) final_ = null;
        cantidad--;
        return dato;
    }

    public T verFrente() {
        if (estaVacia()) {
            throw new RuntimeException("La cola está vacía.");
        }
        return frente.dato;
    }

    @SuppressWarnings("unchecked")
    public T[] comoArreglo(T[] tipo) {
        T[] resultado = (T[]) java.lang.reflect.Array.newInstance(tipo.getClass().getComponentType(), cantidad);
        Nodo actual = frente;
        int i = 0;
        while (actual != null) {
            resultado[i++] = actual.dato;
            actual = actual.siguiente;
        }
        return resultado;
    }
}
