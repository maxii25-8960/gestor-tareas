package cl.examen.tareas.servicio;

import cl.examen.tareas.modelo.Tarea;
import cl.examen.tareas.repositorio.TareaRepositorio;
import java.util.List;
import java.util.NoSuchElementException;
import org.springframework.stereotype.Service;

/** Reglas de negocio de las tareas. */
@Service
public class TareaServicio {

    static final int LARGO_MAXIMO_TITULO = 100;

    private final TareaRepositorio repositorio;

    public TareaServicio(TareaRepositorio repositorio) {
        this.repositorio = repositorio;
    }

    /** Crea una tarea pendiente. El título no puede ser vacío ni superar 100 caracteres. */
    public Tarea crear(String titulo) {
        if (titulo == null || titulo.isBlank()) {
            throw new IllegalArgumentException("El título de la tarea es obligatorio");
        }
        String limpio = titulo.trim();
        if (limpio.length() > LARGO_MAXIMO_TITULO) {
            throw new IllegalArgumentException("El título no puede superar " + LARGO_MAXIMO_TITULO + " caracteres");
        }
        return repositorio.guardarNueva(limpio);
    }

    public List<Tarea> listar() {
        return repositorio.listar();
    }

    public Tarea completar(long id) {
        Tarea tarea = repositorio.buscar(id)
                .orElseThrow(() -> new NoSuchElementException("No existe la tarea " + id));
        tarea.completar();
        return tarea;
    }

    public void eliminar(long id) {
        if (!repositorio.eliminar(id)) {
            throw new NoSuchElementException("No existe la tarea " + id);
        }
    }

    public long contarPendientes() {
        return repositorio.listar().stream().filter(t -> !t.isCompletada()).count();
    }
}
