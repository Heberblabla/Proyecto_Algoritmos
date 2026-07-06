package estructuras;

/**
 * SEMANA 9: LISTA CIRCULAR
 * -------------------------
 * Se usa para tareas recurrentes (ej. "todos los lunes"). El último nodo
 * apunta de vuelta al primero, así que tras recorrer "domingo" el
 * siguiente nodo vuelve a ser "lunes" de forma natural, sin casos
 * especiales en el código que la recorre.
 */
public class ListaCircular<T> {

    private class Nodo {
        T dato;
        Nodo siguiente;
        Nodo(T dato) { this.dato = dato; }
    }

    private Nodo cabeza;
    private Nodo cola; // cola.siguiente siempre apunta a cabeza
    private int tamano;

    public ListaCircular() {
        cabeza = null;
        cola = null;
        tamano = 0;
    }

    public int tamano() { return tamano; }
    public boolean estaVacia() { return tamano == 0; }

    public void agregar(T dato) {
        Nodo nuevo = new Nodo(dato);
        if (cabeza == null) {
            cabeza = nuevo;
            cola = nuevo;
            nuevo.siguiente = nuevo; // se apunta a sí mismo
        } else {
            nuevo.siguiente = cabeza;
            cola.siguiente = nuevo;
            cola = nuevo;
        }
        tamano++;
    }

    public T obtener(int posicion) {
        if (estaVacia()) throw new RuntimeException("La lista circular está vacía.");
        Nodo actual = cabeza;
        int pasos = posicion % tamano;
        for (int i = 0; i < pasos; i++) {
            actual = actual.siguiente;
        }
        return actual.dato;
    }

    /**
     * Recorre la lista circular dando 'vueltas' veces completas a partir
     * de la cabeza, devolviendo cada elemento visitado. Sirve para simular,
     * por ejemplo, varias semanas seguidas de una tarea recurrente:
     * después de "Domingo" se vuelve a "Lunes" automáticamente.
     */
    @SuppressWarnings("unchecked")
    public T[] recorrerNVeces(int n, T[] tipo) {
        T[] resultado = (T[]) java.lang.reflect.Array.newInstance(tipo.getClass().getComponentType(), n);
        if (estaVacia()) return resultado;
        Nodo actual = cabeza;
        for (int i = 0; i < n; i++) {
            resultado[i] = actual.dato;
            actual = actual.siguiente;
        }
        return resultado;
    }

    public boolean eliminar(T dato) {
        if (estaVacia()) return false;

        Nodo actual = cabeza;
        Nodo anterior = cola;
        for (int i = 0; i < tamano; i++) {
            if (actual.dato.equals(dato)) {
                if (tamano == 1) {
                    cabeza = null;
                    cola = null;
                } else {
                    anterior.siguiente = actual.siguiente;
                    if (actual == cabeza) cabeza = actual.siguiente;
                    if (actual == cola) cola = anterior;
                }
                tamano--;
                return true;
            }
            anterior = actual;
            actual = actual.siguiente;
        }
        return false;
    }
}
