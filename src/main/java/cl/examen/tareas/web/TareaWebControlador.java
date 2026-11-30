package cl.examen.tareas.web;

import cl.examen.tareas.servicio.TareaServicio;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Página web del gestor de tareas. */
@Controller
public class TareaWebControlador {

    private final TareaServicio servicio;
    private final String version;

    public TareaWebControlador(TareaServicio servicio, @Value("${app.version}") String version) {
        this.servicio = servicio;
        this.version = version;
    }

    @GetMapping("/")
    public String inicio(Model model) {
        model.addAttribute("tareas", servicio.listar());
        model.addAttribute("pendientes", servicio.contarPendientes());
        model.addAttribute("version", version);
        return "index";
    }

    @PostMapping("/tareas")
    public String crear(@RequestParam String titulo, RedirectAttributes redirect) {
        try {
            servicio.crear(titulo);
        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/";
    }

    @PostMapping("/tareas/{id}/completar")
    public String completar(@PathVariable long id) {
        servicio.completar(id);
        return "redirect:/";
    }

    @PostMapping("/tareas/{id}/eliminar")
    public String eliminar(@PathVariable long id) {
        servicio.eliminar(id);
        return "redirect:/";
    }
}
