package cl.examen.tareas.servicio;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import cl.examen.tareas.modelo.Tarea;
import cl.examen.tareas.repositorio.TareaRepositorio;
import java.util.NoSuchElementException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

/** Pruebas unitarias: la lógica del servicio, sin servidor ni Spring. */
class TareaServicioTest {

    private TareaServicio servicio;

    @BeforeEach
    void preparar() {
        servicio = new TareaServicio(new TareaRepositorio());
    }

    @Test
    @DisplayName("Una tarea nueva queda pendiente y con el título indicado")
    void crearTareaPendiente() {
        Tarea tarea = servicio.crear("Estudiar para el examen");

        assertThat(tarea.getTitulo()).isEqualTo("Estudiar para el examen");
        assertThat(tarea.isCompletada()).isFalse();
    }

    @Test
    @DisplayName("Se eliminan los espacios sobrantes del título")
    void limpiarEspaciosDelTitulo() {
        assertThat(servicio.crear("   Comprar pan  ").getTitulo()).isEqualTo("Comprar pan");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "\t"})
    @DisplayName("No se permite crear una tarea sin título")
    void rechazarTituloVacio(String titulo) {
        assertThatThrownBy(() -> servicio.crear(titulo))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("obligatorio");
    }

    @Test
    @DisplayName("No se permite un título de más de 100 caracteres")
    void rechazarTituloMuyLargo() {
        String largo = "a".repeat(TareaServicio.LARGO_MAXIMO_TITULO + 1);

        assertThatThrownBy(() -> servicio.crear(largo)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("Completar una tarea cambia su estado")
    void completarTarea() {
        Tarea tarea = servicio.crear("Lavar la loza");

        servicio.completar(tarea.getId());

        assertThat(tarea.isCompletada()).isTrue();
    }

    @Test
    @DisplayName("Completar una tarea inexistente lanza un error")
    void completarTareaInexistente() {
        assertThatThrownBy(() -> servicio.completar(99)).isInstanceOf(NoSuchElementException.class);
    }

    @Test
    @DisplayName("Eliminar una tarea la quita de la lista")
    void eliminarTarea() {
        Tarea tarea = servicio.crear("Pagar cuentas");

        servicio.eliminar(tarea.getId());

        assertThat(servicio.listar()).isEmpty();
    }

    @Test
    @DisplayName("Solo se cuentan como pendientes las tareas no completadas")
    void contarPendientes() {
        servicio.crear("Tarea 1");
        Tarea t2 = servicio.crear("Tarea 2");
        servicio.crear("Tarea 3");
        servicio.completar(t2.getId());

        assertThat(servicio.contarPendientes()).isEqualTo(2);
    }

    @Test
    @DisplayName("Las tareas se listan en el orden en que se crearon")
    void listarEnOrden() {
        servicio.crear("Primera");
        servicio.crear("Segunda");

        assertThat(servicio.listar()).extracting(Tarea::getTitulo).containsExactly("Primera", "Segunda");
    }
}
