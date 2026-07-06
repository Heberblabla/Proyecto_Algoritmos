package modelo;

import estructuras.ListaEnlazada;

/**
 * Representa un día del calendario. Cada día contiene su propia
 * lista enlazada de tareas (implementación propia, no java.util).
 */
public class Dia {

    public static final String[] NOMBRES = {
            "Lunes", "Martes", "Miércoles", "Jueves", "Viernes", "Sábado", "Domingo"
    };

    private String nombre;
    private ListaEnlazada<Tarea> tareas;

    public Dia(String nombre) {
        this.nombre = nombre;
        this.tareas = new ListaEnlazada<>();
    }

    public String getNombre() { return nombre; }

    public ListaEnlazada<Tarea> getTareas() { return tareas; }

    public void agregarTarea(Tarea t) {
        tareas.agregarFinal(t);
    }

    public int cantidadTareas() {
        return tareas.tamano();
    }

    /** Clona el día completo: mismo nombre, tareas copiadas una a una. */
    public Dia clonar() {
        Dia copia = new Dia(this.nombre);
        for (int i = 0; i < tareas.tamano(); i++) {
            copia.agregarTarea(tareas.obtener(i).copia());
        }
        return copia;
    }

    @Override
    public String toString() {
        return nombre + " (" + tareas.tamano() + " tareas)";
    }
}
