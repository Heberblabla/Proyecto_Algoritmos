package estructuras;

/**
 * SEMANA 13: ÁRBOL BINARIO
 * -------------------------
 * Se usa para organizar categorías de tareas (Trabajo, Estudio, Personal)
 * junto con sus subcategorías. Es un árbol binario de búsqueda (BST)
 * ordenado alfabéticamente por nombre de categoría.
 *
 * Recorridos:
 *  - Inorden:  lista todo alfabéticamente (izquierda, raíz, derecha).
 *  - Preorden: útil para exportar como esquema/jerarquía (raíz, izquierda, derecha).
 *  - Postorden: incluido también, por completitud (izquierda, derecha, raíz).
 */
public class ArbolBinario {

    private class Nodo {
        String nombreCategoria;
        Nodo izquierda;
        Nodo derecha;
        Nodo(String nombre) { this.nombreCategoria = nombre; }
    }

    private Nodo raiz;
    private int cantidadNodos;

    public ArbolBinario() {
        raiz = null;
        cantidadNodos = 0;
    }

    public boolean estaVacio() { return raiz == null; }
    public int cantidadNodos() { return cantidadNodos; }

    public void insertar(String nombreCategoria) {
        if (raiz == null) {
            raiz = new Nodo(nombreCategoria);
            cantidadNodos++;
            return;
        }
        insertarRecursivo(raiz, nombreCategoria);
    }

    private void insertarRecursivo(Nodo nodo, String nombre) {
        int comparacion = nombre.compareToIgnoreCase(nodo.nombreCategoria);
        if (comparacion == 0) {
            return; // ya existe, no se duplica
        } else if (comparacion < 0) {
            if (nodo.izquierda == null) {
                nodo.izquierda = new Nodo(nombre);
                cantidadNodos++;
            } else {
                insertarRecursivo(nodo.izquierda, nombre);
            }
        } else {
            if (nodo.derecha == null) {
                nodo.derecha = new Nodo(nombre);
                cantidadNodos++;
            } else {
                insertarRecursivo(nodo.derecha, nombre);
            }
        }
    }

    public boolean contiene(String nombreCategoria) {
        return buscarRecursivo(raiz, nombreCategoria);
    }

    private boolean buscarRecursivo(Nodo nodo, String nombre) {
        if (nodo == null) return false;
        int comparacion = nombre.compareToIgnoreCase(nodo.nombreCategoria);
        if (comparacion == 0) return true;
        return comparacion < 0 ? buscarRecursivo(nodo.izquierda, nombre)
                                : buscarRecursivo(nodo.derecha, nombre);
    }

    /** INORDEN: izquierda, raíz, derecha -> lista alfabética completa. */
    public String[] recorridoInorden() {
        java.util.List<String> resultado = new java.util.ArrayList<>();
        inordenRecursivo(raiz, resultado);
        return resultado.toArray(new String[0]);
    }

    private void inordenRecursivo(Nodo nodo, java.util.List<String> acumulador) {
        if (nodo == null) return;
        inordenRecursivo(nodo.izquierda, acumulador);
        acumulador.add(nodo.nombreCategoria);
        inordenRecursivo(nodo.derecha, acumulador);
    }

    /** PREORDEN: raíz, izquierda, derecha -> útil para exportar como esquema/jerarquía. */
    public String[] recorridoPreorden() {
        java.util.List<String> resultado = new java.util.ArrayList<>();
        preordenRecursivo(raiz, resultado, 0);
        return resultado.toArray(new String[0]);
    }

    private void preordenRecursivo(Nodo nodo, java.util.List<String> acumulador, int profundidad) {
        if (nodo == null) return;
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < profundidad; i++) sb.append("  ");
        sb.append("- ").append(nodo.nombreCategoria);
        acumulador.add(sb.toString());
        preordenRecursivo(nodo.izquierda, acumulador, profundidad + 1);
        preordenRecursivo(nodo.derecha, acumulador, profundidad + 1);
    }

    /** POSTORDEN: izquierda, derecha, raíz. */
    public String[] recorridoPostorden() {
        java.util.List<String> resultado = new java.util.ArrayList<>();
        postordenRecursivo(raiz, resultado);
        return resultado.toArray(new String[0]);
    }

    private void postordenRecursivo(Nodo nodo, java.util.List<String> acumulador) {
        if (nodo == null) return;
        postordenRecursivo(nodo.izquierda, acumulador);
        postordenRecursivo(nodo.derecha, acumulador);
        acumulador.add(nodo.nombreCategoria);
    }

    public boolean eliminar(String nombreCategoria) {
        int antes = cantidadNodos;
        raiz = eliminarRecursivo(raiz, nombreCategoria);
        return cantidadNodos < antes;
    }

    private Nodo eliminarRecursivo(Nodo nodo, String nombre) {
        if (nodo == null) return null;
        int comparacion = nombre.compareToIgnoreCase(nodo.nombreCategoria);

        if (comparacion < 0) {
            nodo.izquierda = eliminarRecursivo(nodo.izquierda, nombre);
        } else if (comparacion > 0) {
            nodo.derecha = eliminarRecursivo(nodo.derecha, nombre);
        } else {
            // Nodo encontrado
            cantidadNodos--;
            if (nodo.izquierda == null) return nodo.derecha;
            if (nodo.derecha == null) return nodo.izquierda;

            // Dos hijos: reemplazar con el mínimo del subárbol derecho
            Nodo sucesor = encontrarMinimo(nodo.derecha);
            nodo.nombreCategoria = sucesor.nombreCategoria;
            cantidadNodos++; // compensar el decremento, ya que solo movemos el valor
            nodo.derecha = eliminarRecursivo(nodo.derecha, sucesor.nombreCategoria);
        }
        return nodo;
    }

    private Nodo encontrarMinimo(Nodo nodo) {
        while (nodo.izquierda != null) {
            nodo = nodo.izquierda;
        }
        return nodo;
    }
}
