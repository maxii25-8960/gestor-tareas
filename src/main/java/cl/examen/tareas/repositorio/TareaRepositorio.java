package cl.examen.tareas.repositorio;

import cl.examen.tareas.modelo.Tarea;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import org.springframework.stereotype.Repository;

/** Guarda las tareas en memoria (suficiente para el alcance del examen). */
@Repository
public class TareaRepositorio {

    private final Map<Long, Tarea> tareas = new ConcurrentHashMap<>();
    private final AtomicLong secuencia = new AtomicLong();

    public Tarea guardarNueva(String titulo) {
        Tarea tarea = new Tarea(secuencia.incrementAndGet(), titulo);
        tareas.put(tarea.getId(), tarea);
        return tarea;
    }

    public List<Tarea> listar() {
        List<Tarea> lista = new ArrayList<>(tareas.values());
        lista.sort(Comparator.comparingLong(Tarea::getId));
        return lista;
    }

    public Optional<Tarea> buscar(long id) {
        return Optional.ofNullable(tareas.get(id));
    }

    public boolean eliminar(long id) {
        return tareas.remove(id) != null;
    }
}
