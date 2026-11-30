# Gestor de Tareas – Automatización de Pruebas

[![CI](https://github.com/maxii25-8960/gestor-tareas/actions/workflows/ci.yml/badge.svg)](https://github.com/maxii25-8960/gestor-tareas/actions/workflows/ci.yml)
[![CD](https://github.com/maxii25-8960/gestor-tareas/actions/workflows/cd.yml/badge.svg)](https://github.com/maxii25-8960/gestor-tareas/actions/workflows/cd.yml)

Aplicación web para crear, completar y eliminar tareas, desarrollada para el examen final de **Automatización de Pruebas**. El proyecto incluye pruebas automatizadas en tres niveles, un pipeline de integración continua y un pipeline de despliegue con rollback automático.

## Tecnologías

| Herramienta | Uso |
|---|---|
| Java 21 + Spring Boot | Aplicación web y API REST |
| Maven | Dependencias, compilación y ejecución de pruebas |
| JUnit 5 | Pruebas unitarias y de integración |
| Selenium WebDriver | Pruebas de aceptación en navegador |
| GitHub Actions | Pipelines de CI y CD |
| Docker + GHCR | Empaquetado y despliegue en ambiente de prueba |

## Estrategia de ramas (GitFlow)

- `main`: versiones estables. Cada cambio en `main` dispara el pipeline de despliegue.
- `develop`: integración de funcionalidades.
- `feature/*`: una rama por funcionalidad, que se une a `develop`.
- `release/*` y `hotfix/*`: preparación de versiones y correcciones urgentes.

## Estrategia de pruebas

Se sigue la pirámide de pruebas: muchas pruebas rápidas abajo y pocas pruebas completas arriba.

| Nivel | Clase | Plugin | Qué valida |
|---|---|---|---|
| Unitarias | `TareaServicioTest` | Surefire (`mvn test`) | Reglas de negocio del servicio, sin servidor |
| Integración | `TareaApiIT` | Failsafe (`mvn verify`) | API, servicio y repositorio funcionando juntos |
| Aceptación | `GestorTareasAceptacionTest` | Failsafe, perfil `aceptacion` | Flujo del usuario en Chrome sobre la app desplegada |

## Cómo ejecutar

Requisitos: Java 21 o superior y Maven 3.9.

```bash
git clone https://github.com/maxii25-8960/gestor-tareas.git
cd gestor-tareas

mvn test                      # pruebas unitarias
mvn verify                    # unitarias + integración
mvn spring-boot:run           # levanta la app en http://localhost:8080

# Con la app corriendo y Chrome instalado:
mvn verify -Paceptacion -Dapp.url=http://localhost:8080
```

## Pipelines

### CI – `.github/workflows/ci.yml`
Se ejecuta en cada push a `main`, `develop`, `feature/*`, `release/*` y `hotfix/*`, y en cada pull request.

`Build` → `Pruebas unitarias` → `Pruebas de integración`

Cada etapa publica sus reportes como artefactos y un resumen de resultados.

### CD – `.github/workflows/cd.yml`
Se ejecuta en cada push a `main`. También se puede lanzar a mano desde **Actions → CD → Run workflow**.

1. **Build y pruebas**: compila y ejecuta las pruebas unitarias y de integración.
2. **Imagen Docker**: crea la imagen de la nueva versión, etiquetada con el commit.
3. **Ambiente de prueba**: levanta la versión estable actual y luego despliega la nueva.
4. **Pruebas de aceptación**: Selenium recorre la aplicación desplegada.
5. **Resultado**:
   - Si todo pasa, la versión se promueve a `estable`.
   - Si algo falla, se ejecuta el **rollback** y vuelve la versión estable anterior.

La versión activa se puede consultar en el pie de la página y en `GET /api/version`.

### Demostración del rollback
1. Crear una rama con un error en la interfaz, por ejemplo `feature/version-defectuosa`.
2. En **Actions → CD → Run workflow**, elegir esa rama.
3. Las pruebas de aceptación fallan y el paso **ROLLBACK a la versión estable** restaura la versión anterior. El resumen de la ejecución muestra la versión rechazada y la versión activa.

## Capturas

Las capturas de las ejecuciones se encuentran en el informe del examen.
