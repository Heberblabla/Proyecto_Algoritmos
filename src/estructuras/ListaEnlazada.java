package estructuras;

/**
 * SEMANA 7-8: LISTA ENLAZADA SIMPLE
 * ---------------------------------
 * Implementación propia de una lista enlazada simple genérica.
 * Soporta inserción, eliminación y recorrido, que es justo lo que
 * se pide para manejar la lista de tareas de un día específico.
 */
public class ListaEnlazada<T> {

    /** Nodo simple: dato + referencia al siguiente. */
    private class Nodo {
        T dato;
        Nodo siguiente;

        Nodo(T dato) {
            this.dato = dato;
            this.siguiente = null;
        }
    }

    private Nodo cabeza;
    private Nodo cola; // referencia al último nodo, para insertar al final en O(1)
    private int tamano;

    public ListaEnlazada() {
        cabeza = null;
        cola = null;
        tamano = 0;
    }

    public int tamano() { return tamano; }

    public boolean estaVacia() { return tamano == 0; }

    /** Inserta al final de la lista. */
    public void agregarFinal(T dato) {
        Nodo nuevo = new Nodo(dato);
        if (cabeza == null) {
            cabeza = nuevo;
            cola = nuevo;
        } else {
            cola.siguiente = nuevo;
            cola = nuevo;
        }
        tamano++;
    }

    /** Inserta al inicio de la lista. */
    public void agregarInicio(T dato) {
        Nodo nuevo = new Nodo(dato);
        if (cabeza == null) {
            cabeza = nuevo;
            cola = nuevo;
        } else {
            nuevo.siguiente = cabeza;
            cabeza = nuevo;
        }
        tamano++;
    }

    /** Inserta en una posición específica (0 = inicio). */
    public void insertarEn(int posicion, T dato) {
        if (posicion < 0 || posicion > tamano) {
            throw new IndexOutOfBoundsException("Posición inválida: " + posicion);
        }
        if (posicion == 0) {
            agregarInicio(dato);
            return;
        }
        if (posicion == tamano) {
            agregarFinal(dato);
            return;
        }
        Nodo actual = cabeza;
        for (int i = 0; i < posicion - 1; i++) {
            actual = actual.siguiente;
        }
        Nodo nuevo = new Nodo(dato);
        nuevo.siguiente = actual.siguiente;
        actual.siguiente = nuevo;
        tamano++;
    }

    /** Elimina y devuelve el elemento en la posición indicada. */
    public T eliminarEn(int posicion) {
        if (posicion < 0 || posicion >= tamano) {
            throw new IndexOutOfBoundsException("Posición inválida: " + posicion);
        }
        T dato;
        if (posicion == 0) {
            dato = cabeza.dato;
            cabeza = cabeza.siguiente;
            if (cabeza == null) cola = null;
        } else {
            Nodo anterior = cabeza;
            for (int i = 0; i < posicion - 1; i++) {
                anterior = anterior.siguiente;
            }
            Nodo objetivo = anterior.siguiente;
            dato = objetivo.dato;
            anterior.siguiente = objetivo.siguiente;
            if (objetivo == cola) cola = anterior;
        }
        tamano--;
        return dato;
    }

    /** Elimina la primera ocurrencia igual al dato dado (usa equals). */
    public boolean eliminar(T dato) {
        Nodo actual = cabeza;
        Nodo anterior = null;
        while (actual != null) {
            if (actual.dato.equals(dato)) {
                if (anterior == null) {
                    cabeza = actual.siguiente;
                } else {
                    anterior.siguiente = actual.siguiente;
                }
                if (actual == cola) cola = anterior;
                tamano--;
                return true;
            }
            anterior = actual;
            actual = actual.siguiente;
        }
        return false;
    }

    /** Devuelve el dato en la posición indicada, sin eliminarlo. */
    public T obtener(int posicion) {
        if (posicion < 0 || posicion >= tamano) {
            throw new IndexOutOfBoundsException("Posición inválida: " + posicion);
        }
        Nodo actual = cabeza;
        for (int i = 0; i < posicion; i++) {
            actual = actual.siguiente;
        }
        return actual.dato;
    }

    public void vaciar() {
        cabeza = null;
        cola = null;
        tamano = 0;
    }

    /**
     * FUSIÓN DE LISTAS ORDENADAS (semana 7-8).
     * Combina esta lista con otra, asumiendo que ambas ya están ordenadas
     * según el comparador dado, y devuelve una nueva lista ordenada.
     */
    public ListaEnlazada<T> fusionarOrdenada(ListaEnlazada<T> otra, java.util.Comparator<T> comparador) {
        ListaEnlazada<T> resultado = new ListaEnlazada<>();
        Nodo a = this.cabeza;
        Nodo b = otra.cabeza;

        while (a != null && b != null) {
            if (comparador.compare(a.dato, b.dato) <= 0) {
                resultado.agregarFinal(a.dato);
                a = a.siguiente;
            } else {
                resultado.agregarFinal(b.dato);
                b = b.siguiente;
            }
        }
        while (a != null) {
            resultado.agregarFinal(a.dato);
            a = a.siguiente;
        }
        while (b != null) {
            resultado.agregarFinal(b.dato);
            b = b.siguiente;
        }
        return resultado;
    }

    /** Devuelve una NUEVA lista con el orden invertido (no modifica esta). */
    public ListaEnlazada<T> invertida() {
        ListaEnlazada<T> resultado = new ListaEnlazada<>();
        Nodo actual = cabeza;
        while (actual != null) {
            resultado.agregarInicio(actual.dato);
            actual = actual.siguiente;
        }
        return resultado;
    }

    public java.util.List<T> aListaJava() {
        java.util.List<T> lista = new java.util.ArrayList<>();
        Nodo actual = cabeza;
        while (actual != null) {
            lista.add(actual.dato);
            actual = actual.siguiente;
        }
        return lista;
    }
}
