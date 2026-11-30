package cl.examen.tareas.web;

import cl.examen.tareas.modelo.Tarea;
import cl.examen.tareas.servicio.TareaServicio;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

/** API REST de tareas (la usan las pruebas de integración y el pipeline). */
@RestController
@RequestMapping("/api")
public class TareaApiControlador {

    private final TareaServicio servicio;
    private final String version;

    public TareaApiControlador(TareaServicio servicio, @Value("${app.version}") String version) {
        this.servicio = servicio;
        this.version = version;
    }

    @GetMapping("/tareas")
    public List<Tarea> listar() {
        return servicio.listar();
    }

    @PostMapping("/tareas")
    @ResponseStatus(HttpStatus.CREATED)
    public Tarea crear(@RequestBody Map<String, String> cuerpo) {
        return servicio.crear(cuerpo.get("titulo"));
    }

    @PatchMapping("/tareas/{id}/completar")
    public Tarea completar(@PathVariable long id) {
        return servicio.completar(id);
    }

    @DeleteMapping("/tareas/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable long id) {
        servicio.eliminar(id);
    }

    /** Versión desplegada: permite comprobar qué versión quedó activa tras un rollback. */
    @GetMapping("/version")
    public Map<String, String> version() {
        return Map.of("version", version);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, String> datosInvalidos(IllegalArgumentException e) {
        return Map.of("error", e.getMessage());
    }

    @ExceptionHandler(NoSuchElementException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public Map<String, String> noEncontrada(NoSuchElementException e) {
        return Map.of("error", e.getMessage());
    }
}
