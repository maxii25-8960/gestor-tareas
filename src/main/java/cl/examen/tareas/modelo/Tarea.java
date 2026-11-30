package cl.examen.tareas.modelo;

/** Una tarea del usuario: tiene un título y puede estar pendiente o completada. */
public class Tarea {

    private final long id;
    private final String titulo;
    private boolean completada;

    public Tarea(long id, String titulo) {
        this.id = id;
        this.titulo = titulo;
        this.completada = false; // toda tarea nueva parte pendiente
    }

    public long getId() {
        return id;
    }

    public String getTitulo() {
        return titulo;
    }

    public boolean isCompletada() {
        return completada;
    }

    public void completar() {
        this.completada = true;
    }
}
