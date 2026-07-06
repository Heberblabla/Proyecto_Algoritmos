package estructuras;

/**
 * SEMANA 12: COMPARACIÓN DE RENDIMIENTO
 * --------------------------------------
 * Mide cuánto tarda encolar/desencolar N elementos usando la cola con
 * arreglo circular vs. la cola con lista enlazada, para poder comparar
 * cuál es más eficiente en la práctica.
 */
public class ComparadorRendimientoColas {

    public static class Resultado {
        public long nanosArregloCircular;
        public long nanosListaEnlazada;
        public int n;
    }

    public static Resultado comparar(int n) {
        Resultado r = new Resultado();
        r.n = n;

        // --- Arreglo circular ---
        ColaArregloCircular<Integer> colaArreglo = new ColaArregloCircular<>();
        long inicio = System.nanoTime();
        for (int i = 0; i < n; i++) colaArreglo.encolar(i);
        for (int i = 0; i < n; i++) colaArreglo.desencolar();
        r.nanosArregloCircular = System.nanoTime() - inicio;

        // --- Lista enlazada ---
        ColaListaEnlazada<Integer> colaLista = new ColaListaEnlazada<>();
        inicio = System.nanoTime();
        for (int i = 0; i < n; i++) colaLista.encolar(i);
        for (int i = 0; i < n; i++) colaLista.desencolar();
        r.nanosListaEnlazada = System.nanoTime() - inicio;

        return r;
    }
}
