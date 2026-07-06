package estructuras;

import modelo.Tarea;
import java.util.Comparator;

/**
 * SEMANA 6: COLA DE PRIORIDAD
 * ----------------------------
 * Las tareas urgentes o con fecha de entrega cercana deben salir primero.
 * Se implementa con un heap binario (montículo) propio, basado en un
 * arreglo, sin usar java.util.PriorityQueue.
 *
 * El criterio de orden es: primero prioridad (alta > media > baja),
 * y como segundo criterio la fecha límite más próxima.
 */
public class ColaPrioridad {

    private Tarea[] datos;
    private int cantidad;

    public ColaPrioridad(int capacidadInicial) {
        datos = new Tarea[Math.max(capacidadInicial, 4)];
        cantidad = 0;
    }

    public ColaPrioridad() {
        this(8);
    }

    public boolean estaVacia() { return cantidad == 0; }

    public int tamano() { return cantidad; }

    /** true si a debe salir ANTES que b (a tiene mayor prioridad). */
    private boolean tieneMayorPrioridad(Tarea a, Tarea b) {
        if (a.getPrioridad() != b.getPrioridad()) {
            return a.getPrioridad() > b.getPrioridad(); // mayor número = más urgente
        }
        // misma prioridad: gana quien vence antes (null = sin fecha, va al final)
        if (a.getFechaLimite() == null && b.getFechaLimite() == null) return false;
        if (a.getFechaLimite() == null) return false;
        if (b.getFechaLimite() == null) return true;
        return a.getFechaLimite().isBefore(b.getFechaLimite());
    }

    public void insertar(Tarea tarea) {
        if (cantidad == datos.length) {
            redimensionar();
        }
        datos[cantidad] = tarea;
        subir(cantidad);
        cantidad++;
    }

    public Tarea verMasUrgente() {
        if (estaVacia()) throw new RuntimeException("La cola de prioridad está vacía.");
        return datos[0];
    }

    public Tarea extraerMasUrgente() {
        if (estaVacia()) throw new RuntimeException("La cola de prioridad está vacía.");
        Tarea raiz = datos[0];
        cantidad--;
        datos[0] = datos[cantidad];
        datos[cantidad] = null;
        if (cantidad > 0) bajar(0);
        return raiz;
    }

    private void subir(int indice) {
        while (indice > 0) {
            int padre = (indice - 1) / 2;
            if (tieneMayorPrioridad(datos[indice], datos[padre])) {
                intercambiar(indice, padre);
                indice = padre;
            } else {
                break;
            }
        }
    }

    private void bajar(int indice) {
        while (true) {
            int izq = 2 * indice + 1;
            int der = 2 * indice + 2;
            int mejor = indice;

            if (izq < cantidad && tieneMayorPrioridad(datos[izq], datos[mejor])) {
                mejor = izq;
            }
            if (der < cantidad && tieneMayorPrioridad(datos[der], datos[mejor])) {
                mejor = der;
            }
            if (mejor == indice) break;

            intercambiar(indice, mejor);
            indice = mejor;
        }
    }

    private void intercambiar(int i, int j) {
        Tarea temp = datos[i];
        datos[i] = datos[j];
        datos[j] = temp;
    }

    private void redimensionar() {
        Tarea[] nuevo = new Tarea[datos.length * 2];
        for (int i = 0; i < datos.length; i++) nuevo[i] = datos[i];
        datos = nuevo;
    }

    /** Devuelve una copia ordenada (de más a menos urgente) SIN vaciar la cola original. */
    public Tarea[] verTodasOrdenadas() {
        ColaPrioridad copia = new ColaPrioridad(this.cantidad + 1);
        for (int i = 0; i < this.cantidad; i++) {
            copia.insertar(this.datos[i]);
        }
        Tarea[] resultado = new Tarea[this.cantidad];
        for (int i = 0; i < resultado.length; i++) {
            resultado[i] = copia.extraerMasUrgente();
        }
        return resultado;
    }
}
