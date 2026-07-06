package estructuras;

/**
 * SEMANA 9: LISTA DOBLEMENTE ENLAZADA
 * -------------------------------------
 * Se usa como historial de cambios de la app. Cada nodo guarda una
 * descripción del cambio realizado. Al tener enlace hacia atrás Y hacia
 * adelante, podemos "deshacer" (retroceder con anterior()) y "rehacer"
 * (avanzar con siguiente()) moviéndonos libremente por el historial,
 * sin perder los nodos por los que ya pasamos.
 */
public class ListaDoble<T> {

    private class Nodo {
        T dato;
        Nodo anterior;
        Nodo siguiente;
        Nodo(T dato) { this.dato = dato; }
    }

    private Nodo cabeza;
    private Nodo cola;
    private Nodo actual; // puntero de "dónde estoy parado" en el historial
    private int tamano;

    public ListaDoble() {
        cabeza = null;
        cola = null;
        actual = null;
        tamano = 0;
    }

    public int tamano() { return tamano; }
    public boolean estaVacia() { return tamano == 0; }

    /**
     * Agrega un nuevo cambio al historial. Si estábamos "en el pasado"
     * (es decir, habíamos deshecho algunos cambios), este nuevo cambio
     * descarta todo lo que estaba adelante (el "rehacer" ya no aplica).
     */
    public void agregarCambio(T dato) {
        Nodo nuevo = new Nodo(dato);

        if (actual == null) {
            // Lista vacía o estábamos antes del primer nodo
            if (cabeza != null && actual == null && cola != null) {
                // No debería pasar en este diseño, pero por seguridad:
            }
            nuevo.siguiente = null;
            cabeza = nuevo;
            cola = nuevo;
        } else {
            // Cortamos cualquier "futuro" que hubiera (historial de rehacer descartado)
            actual.siguiente = nuevo;
            nuevo.anterior = actual;
            cola = nuevo;
        }
        actual = nuevo;
        // Recalculamos tamaño contando desde la cabeza (lista puede haberse truncado)
        recalcularTamano();
    }

    private void recalcularTamano() {
        int contador = 0;
        Nodo n = cabeza;
        while (n != null) {
            contador++;
            n = n.siguiente;
        }
        tamano = contador;
    }

    public boolean puedeDeshacer() {
        return actual != null && actual.anterior != null;
    }

    public boolean puedeRehacer() {
        return actual != null && actual.siguiente != null;
    }

    /** Retrocede un paso en el historial (deshacer) y devuelve el cambio al que llegamos. */
    public T deshacer() {
        if (!puedeDeshacer()) {
            throw new RuntimeException("No hay nada que deshacer.");
        }
        actual = actual.anterior;
        return actual.dato;
    }

    /** Avanza un paso en el historial (rehacer) y devuelve el cambio al que llegamos. */
    public T rehacer() {
        if (!puedeRehacer()) {
            throw new RuntimeException("No hay nada que rehacer.");
        }
        actual = actual.siguiente;
        return actual.dato;
    }

    public T verActual() {
        if (actual == null) {
            throw new RuntimeException("El historial está vacío.");
        }
        return actual.dato;
    }

    /** Devuelve todos los cambios en orden, marcando cuál es el actual (para mostrar en UI). */
    public String[] verHistorialCompleto() {
        String[] resultado = new String[tamano];
        Nodo n = cabeza;
        int i = 0;
        while (n != null) {
            String marca = (n == actual) ? " <-- actual" : "";
            resultado[i] = n.dato.toString() + marca;
            i++;
            n = n.siguiente;
        }
        return resultado;
    }
}
