package modelo;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Representa una tarea individual dentro del planificador.
 * Es el objeto base que viajará por casi todas las estructuras de datos
 * del proyecto (arreglos, listas, pilas, colas, árboles, etc).
 */
public class Tarea {

    public static final int PRIORIDAD_BAJA = 1;
    public static final int PRIORIDAD_MEDIA = 2;
    public static final int PRIORIDAD_ALTA = 3;

    private String titulo;
    private String categoria;      // Trabajo, Estudio, Personal...
    private int prioridad;         // 1=baja, 2=media, 3=alta
    private boolean completada;
    private LocalDateTime fechaCreacion;
    private LocalDateTime fechaLimite; // puede ser null

    private static final DateTimeFormatter FORMATO =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public Tarea(String titulo, String categoria, int prioridad, LocalDateTime fechaLimite) {
        this.titulo = titulo;
        this.categoria = categoria;
        this.prioridad = prioridad;
        this.completada = false;
        this.fechaCreacion = LocalDateTime.now();
        this.fechaLimite = fechaLimite;
    }

    // Constructor simple, sin fecha límite ni categoría definida
    public Tarea(String titulo) {
        this(titulo, "Sin categoría", PRIORIDAD_MEDIA, null);
    }

    // ---------- Getters / Setters ----------

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }

    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }

    public int getPrioridad() { return prioridad; }
    public void setPrioridad(int prioridad) { this.prioridad = prioridad; }

    public boolean isCompletada() { return completada; }
    public void setCompletada(boolean completada) { this.completada = completada; }

    public LocalDateTime getFechaCreacion() { return fechaCreacion; }

    public LocalDateTime getFechaLimite() { return fechaLimite; }
    public void setFechaLimite(LocalDateTime fechaLimite) { this.fechaLimite = fechaLimite; }

    public String getPrioridadTexto() {
        switch (prioridad) {
            case PRIORIDAD_ALTA: return "Alta";
            case PRIORIDAD_MEDIA: return "Media";
            default: return "Baja";
        }
    }

    /** Clona esta tarea (copia profunda de los campos simples). */
    public Tarea copia() {
        Tarea t = new Tarea(this.titulo, this.categoria, this.prioridad, this.fechaLimite);
        t.completada = this.completada;
        t.fechaCreacion = this.fechaCreacion;
        return t;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(completada ? "[X] " : "[ ] ");
        sb.append(titulo);
        sb.append("  (").append(categoria).append(" - ").append(getPrioridadTexto()).append(")");
        if (fechaLimite != null) {
            sb.append("  vence: ").append(fechaLimite.format(FORMATO));
        }
        return sb.toString();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Tarea)) return false;
        Tarea t = (Tarea) o;
        return titulo.equals(t.titulo)
                && categoria.equals(t.categoria)
                && prioridad == t.prioridad
                && completada == t.completada;
    }
}
