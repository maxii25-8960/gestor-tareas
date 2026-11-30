package cl.examen.tareas.aceptacion;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

/**
 * Pruebas de aceptación: usan un navegador real (Chrome sin ventana) sobre la
 * aplicación ya desplegada, tal como lo haría una persona.
 * URL configurable con -Dapp.url (por defecto http://localhost:8080).
 */
class GestorTareasAceptacionTest {

    private final String url = System.getProperty("app.url", "http://localhost:8080");
    private WebDriver navegador;
    private WebDriverWait espera;

    @BeforeEach
    void abrirNavegador() {
        ChromeOptions opciones = new ChromeOptions();
        opciones.addArguments("--headless=new", "--no-sandbox", "--disable-dev-shm-usage", "--window-size=1280,900");
        navegador = new ChromeDriver(opciones);
        espera = new WebDriverWait(navegador, Duration.ofSeconds(10));
    }

    @AfterEach
    void cerrarNavegador() {
        if (navegador != null) {
            navegador.quit();
        }
    }

    private void agregarTarea(String titulo) {
        navegador.findElement(By.id("titulo")).sendKeys(titulo);
        navegador.findElement(By.id("agregar")).click();
    }

    private WebElement buscarTarea(String titulo) {
        By selector = By.xpath("//li[span[@class='titulo' and text()='" + titulo + "']]");
        return espera.until(ExpectedConditions.presenceOfElementLocated(selector));
    }

    @Test
    @DisplayName("La página principal carga con el formulario para agregar tareas")
    void paginaCarga() {
        navegador.get(url);

        assertThat(navegador.getTitle()).isEqualTo("Gestor de Tareas");
        assertThat(navegador.findElement(By.id("titulo")).isDisplayed()).isTrue();
        assertThat(navegador.findElement(By.id("agregar")).isDisplayed()).isTrue();
    }

    @Test
    @DisplayName("El usuario agrega una tarea y la ve en la lista")
    void agregarTareaDesdeLaPagina() {
        String titulo = "Tarea " + UUID.randomUUID().toString().substring(0, 8);
        navegador.get(url);

        agregarTarea(titulo);

        assertThat(buscarTarea(titulo).isDisplayed()).isTrue();
    }

    @Test
    @DisplayName("El usuario completa una tarea y queda tachada")
    void completarTareaDesdeLaPagina() {
        String titulo = "Completar " + UUID.randomUUID().toString().substring(0, 8);
        navegador.get(url);
        agregarTarea(titulo);

        buscarTarea(titulo).findElement(By.className("completar")).click();

        assertThat(buscarTarea(titulo).getAttribute("class")).contains("completada");
    }

    @Test
    @DisplayName("Una tarea sin título muestra un mensaje de error")
    void tareaSinTitulo() {
        navegador.get(url);

        navegador.findElement(By.id("agregar")).click();

        List<WebElement> errores = espera.until(ExpectedConditions.presenceOfAllElementsLocatedBy(By.id("error")));
        assertThat(errores.get(0).getText()).contains("obligatorio");
    }
}
