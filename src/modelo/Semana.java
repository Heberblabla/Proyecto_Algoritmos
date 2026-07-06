package modelo;

/**
 * SEMANA 2-3: ARREGLOS
 * --------------------
 * Una Semana es un arreglo ESTÁTICO de tamaño 7 (Dia[7]).
 * Cada posición del arreglo corresponde a un día (lunes..domingo)
 * y cada día guarda su propia lista de tareas.
 *
 * Aquí se implementan también:
 *  - Clonación de arreglo (plantilla de semana reutilizable)
 *  - Comparación de arreglos (¿qué cambió entre dos semanas?)
 *  - Fusión de arreglos (combinar el horario de dos personas)
 */
public class Semana {

    public static final int DIAS_POR_SEMANA = 7;

    private Dia[] dias; // arreglo estático de tamaño 7
    private String etiqueta; // nombre descriptivo, ej. "Semana del 1 de junio"

    public Semana(String etiqueta) {
        this.etiqueta = etiqueta;
        this.dias = new Dia[DIAS_POR_SEMANA];
        for (int i = 0; i < DIAS_POR_SEMANA; i++) {
            dias[i] = new Dia(Dia.NOMBRES[i]);
        }
    }

    public String getEtiqueta() { return etiqueta; }
    public void setEtiqueta(String etiqueta) { this.etiqueta = etiqueta; }

    public Dia[] getDias() { return dias; }

    public Dia getDia(int indice) {
        if (indice < 0 || indice >= DIAS_POR_SEMANA) {
            throw new IndexOutOfBoundsException("Día fuera de rango (0-6): " + indice);
        }
        return dias[indice];
    }

    /**
     * CLONACIÓN DE ARREGLO ("plantilla de semana").
     * Crea una nueva Semana totalmente independiente: mismo número de días,
     * mismas tareas (copiadas), pero ningún objeto compartido con el original.
     * Así se puede guardar una semana típica y reusarla sin que los cambios
     * futuros de una afecten a la otra.
     */
    public Semana clonarComoPlantilla(String nuevaEtiqueta) {
        Semana plantilla = new Semana(nuevaEtiqueta);
        for (int i = 0; i < DIAS_POR_SEMANA; i++) {
            plantilla.dias[i] = this.dias[i].clonar();
        }
        return plantilla;
    }

    /**
     * COMPARACIÓN DE ARREGLOS: ¿qué cambió esta semana vs. la pasada?
     * Recorre posición por posición (día por día) y compara la cantidad
     * de tareas y sus títulos. Devuelve un reporte en texto con las
     * diferencias encontradas.
     */
    public String compararCon(Semana otra) {
        StringBuilder reporte = new StringBuilder();
        reporte.append("Comparación: ").append(this.etiqueta)
                .append("  vs  ").append(otra.etiqueta).append("\n\n");

        boolean huboCambios = false;

        for (int i = 0; i < DIAS_POR_SEMANA; i++) {
            Dia diaActual = this.dias[i];
            Dia diaAnterior = otra.dias[i];

            int n1 = diaActual.cantidadTareas();
            int n2 = diaAnterior.cantidadTareas();

            StringBuilder diferenciasDia = new StringBuilder();

            // Tareas nuevas en la semana actual que no estaban en la anterior
            for (int j = 0; j < n1; j++) {
                Tarea t = diaActual.getTareas().obtener(j);
                if (!contieneTareaPorTitulo(diaAnterior, t.getTitulo())) {
                    diferenciasDia.append("    + Nueva: ").append(t.getTitulo()).append("\n");
                    huboCambios = true;
                }
            }

            // Tareas que estaban antes y ya no están
            for (int j = 0; j < n2; j++) {
                Tarea t = diaAnterior.getTareas().obtener(j);
                if (!contieneTareaPorTitulo(diaActual, t.getTitulo())) {
                    diferenciasDia.append("    - Eliminada: ").append(t.getTitulo()).append("\n");
                    huboCambios = true;
                }
            }

            if (diferenciasDia.length() > 0) {
                reporte.append(Dia.NOMBRES[i]).append(":\n").append(diferenciasDia);
            }
        }

        if (!huboCambios) {
            reporte.append("No hubo cambios entre ambas semanas.");
        }

        return reporte.toString();
    }

    private boolean contieneTareaPorTitulo(Dia dia, String titulo) {
        for (int j = 0; j < dia.cantidadTareas(); j++) {
            if (dia.getTareas().obtener(j).getTitulo().equalsIgnoreCase(titulo)) {
                return true;
            }
        }
        return false;
    }

    /**
     * FUSIÓN DE ARREGLOS: combina el horario de dos personas (ej. pareja
     * de estudio). Para cada día, junta las tareas de ambas semanas en
     * una semana resultante nueva, sin modificar ninguna de las originales.
     */
    public static Semana fusionar(Semana a, Semana b, String etiquetaResultado) {
        Semana resultado = new Semana(etiquetaResultado);
        for (int i = 0; i < DIAS_POR_SEMANA; i++) {
            Dia diaFusionado = resultado.dias[i];

            for (int j = 0; j < a.dias[i].cantidadTareas(); j++) {
                diaFusionado.agregarTarea(a.dias[i].getTareas().obtener(j).copia());
            }
            for (int j = 0; j < b.dias[i].cantidadTareas(); j++) {
                diaFusionado.agregarTarea(b.dias[i].getTareas().obtener(j).copia());
            }
        }
        return resultado;
    }

    public int totalTareas() {
        int total = 0;
        for (int i = 0; i < DIAS_POR_SEMANA; i++) {
            total += dias[i].cantidadTareas();
        }
        return total;
    }
}
