package cl.examen.tareas.web;

import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Pruebas de integración: levantan la aplicación completa de Spring y verifican
 * que controlador, servicio y repositorio funcionen juntos a través de HTTP.
 */
@SpringBootTest
@AutoConfigureMockMvc
class TareaApiIT {

    @Autowired
    private MockMvc mvc;

    private long crearTarea(String titulo) throws Exception {
        String respuesta = mvc.perform(post("/api/tareas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"titulo\":\"" + titulo + "\"}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(respuesta, "$.id")).longValue();
    }

    @Test
    @DisplayName("Una tarea creada por la API aparece en el listado")
    void crearYListar() throws Exception {
        crearTarea("Preparar presentación");

        mvc.perform(get("/api/tareas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].titulo", hasItem("Preparar presentación")));
    }

    @Test
    @DisplayName("La API completa una tarea existente")
    void completarTarea() throws Exception {
        long id = crearTarea("Revisar correo");

        mvc.perform(patch("/api/tareas/{id}/completar", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.completada").value(true));
    }

    @Test
    @DisplayName("La API responde 400 si el título viene vacío")
    void rechazarTituloVacio() throws Exception {
        mvc.perform(post("/api/tareas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"titulo\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").exists());
    }

    @Test
    @DisplayName("La API responde 404 al eliminar una tarea que no existe")
    void eliminarInexistente() throws Exception {
        mvc.perform(delete("/api/tareas/{id}", 9999)).andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("La página principal carga y muestra la versión")
    void paginaPrincipal() throws Exception {
        mvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers
                        .content().string(org.hamcrest.Matchers.containsString("Gestor de Tareas")));
    }

    @Test
    @DisplayName("El endpoint de salud responde UP")
    void salud() throws Exception {
        mvc.perform(get("/actuator/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
    }
}
