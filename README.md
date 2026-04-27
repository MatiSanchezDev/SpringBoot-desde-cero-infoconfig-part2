# Spring Boot desde Cero — Parte 2: API REST con Arquitectura en Capas

Proyecto práctico de una **API REST de librería** construida con Spring Boot, donde se aplica la arquitectura en capas, inyección de dependencias, uso de interfaces y manejo correcto de respuestas HTTP.

---

## Tecnologías utilizadas

| Tecnología | Versión |
|---|---|
| Java | 25 |
| Spring Boot | 4.0.6 |
| Maven | Wrapper incluido |
| Lombok | Última estable |
| Spring DevTools | Runtime |

---

## Estructura del proyecto

```
src/main/java/com/ejemplo/libreria/
├── LibreriaApplication.java       ← Punto de entrada
├── Controller/
│   └── ControladorLibreria.java   ← Capa de presentación / HTTP
├── Service/
│   ├── I_ServicioLibro.java       ← Interfaz del servicio
│   └── ServicioLibro.java         ← Lógica de negocio
├── RepoLibros/
│   ├── I_RepoLibros.java          ← Interfaz del repositorio
│   └── RepoLibros.java            ← Acceso a datos (en memoria)
├── Model/
│   └── Libros.java                ← Modelo de dominio
└── Utils/
    └── ValidaLibros.java          ← Utilidad de validación
```

---

## Conceptos aprendidos

### 1. Arquitectura en capas

Una de las bases del desarrollo con Spring Boot es separar responsabilidades en **capas bien definidas**. Cada capa solo se comunica con la capa inmediatamente debajo.

```
HTTP Request
    ↓
[ Controller ]   → Recibe la petición y devuelve la respuesta HTTP
    ↓
[  Service   ]   → Contiene la lógica de negocio
    ↓
[ Repository ]   → Accede y manipula los datos
    ↓
[   Model    ]   → Representación del objeto de dominio
```

Beneficio: si mañana cambiás de guardar datos en memoria a una base de datos real, **solo cambia la capa Repository**, sin tocar el Controller ni el Service.

---

### 2. Anotaciones de Spring Boot

Spring Boot usa anotaciones para registrar las clases como componentes manejados por el contenedor de IoC (Inversión de Control).

| Anotación | Dónde se usa | Qué hace |
|---|---|---|
| `@SpringBootApplication` | Clase principal | Combina `@Configuration`, `@EnableAutoConfiguration` y `@ComponentScan` |
| `@RestController` | Controller | Marca la clase como controlador REST (combina `@Controller` + `@ResponseBody`) |
| `@RequestMapping` | Controller | Define la ruta base del controlador |
| `@GetMapping` | Método | Mapea peticiones HTTP GET |
| `@PostMapping` | Método | Mapea peticiones HTTP POST |
| `@DeleteMapping` | Método | Mapea peticiones HTTP DELETE |
| `@Service` | Service | Marca la clase como componente de lógica de negocio |
| `@Repository` | Repository | Marca la clase como componente de acceso a datos |
| `@Component` | Utils | Componente genérico de Spring |
| `@PathVariable` | Parámetro | Extrae un valor de la URL (`/libros/{id}`) |
| `@RequestBody` | Parámetro | Convierte el JSON del body en un objeto Java |
| `@Autowired` | Constructor | Inyección de dependencias (en constructor es opcional pero explícito) |

---

### 3. Inyección de dependencias por constructor

En lugar de crear objetos manualmente con `new`, Spring se encarga de inyectar las dependencias automáticamente. El patrón recomendado es la **inyección por constructor**:

```java
// Forma recomendada — inyección por constructor
public ServicioLibro(I_RepoLibros i_repo) {
    this.i_repo = i_repo;
}

// Forma desaconsejada — inyección por campo
@Autowired
private I_RepoLibros i_repo;
```

La inyección por constructor garantiza que el objeto siempre esté en un estado válido al crearse, y facilita los tests unitarios.

---

### 4. Uso de interfaces para desacoplamiento

Se crearon interfaces tanto para el Service como para el Repository. El objetivo es que cada capa dependa de **abstracciones, no de implementaciones concretas**.

```java
// Interfaz del servicio
public interface I_ServicioLibro {
    List<Libros> obtenerTodos();
    Optional<Libros> obtenerPorId(long id);
    Libros guardar(Libros libro);
    void eliminarPorId(long id);
    String buscaLibroPorTitulo(String titulo);
}

// El controller depende de la interfaz, no de ServicioLibro directamente
private final I_ServicioLibro i_servicio;
```

Si en el futuro queremos un `ServicioLibroMock` para tests, simplemente creamos otra clase que implemente `I_ServicioLibro` sin tocar el Controller.

---

### 5. ResponseEntity — respuestas HTTP correctas

`ResponseEntity<T>` permite controlar el **código de estado HTTP** y el cuerpo de la respuesta de forma explícita.

```java
// 200 OK si el libro existe, 404 Not Found si no
@GetMapping("/{id}")
public ResponseEntity<Libros> obtenerPorId(@PathVariable long id) {
    Optional<Libros> libros = i_servicio.obtenerPorId(id);
    return libros
        .map(ResponseEntity::ok)
        .orElseGet(() -> ResponseEntity.notFound().build());
}

// 204 No Content al eliminar exitosamente
@DeleteMapping("/{id}")
public ResponseEntity<Void> eliminar(@PathVariable long id) {
    i_servicio.eliminarPorId(id);
    return ResponseEntity.noContent().build();
}
```

Códigos de estado más usados:

| Código | Significado | Método en ResponseEntity |
|---|---|---|
| 200 | OK | `ResponseEntity.ok(body)` |
| 204 | Sin contenido | `ResponseEntity.noContent().build()` |
| 404 | No encontrado | `ResponseEntity.notFound().build()` |

---

### 6. Optional — manejo seguro de nulos

`Optional<T>` es un contenedor que puede o no tener un valor. Evita el `NullPointerException` y hace el código más expresivo.

```java
// Buscar por ID retorna Optional en lugar de null
public Optional<Libros> findById(long idLibro) {
    return libros.stream()
        .filter(libro -> libro.getIdLibro() == idLibro)
        .findFirst();
}

// Eliminar solo si el libro existe — sin chequear null manualmente
public void deleteById(long id) {
    findById(id).ifPresent(libros::remove);
}
```

Métodos útiles de `Optional`:

| Método | Qué hace |
|---|---|
| `.map(fn)` | Transforma el valor si existe |
| `.orElseGet(fn)` | Devuelve un valor alternativo si está vacío |
| `.ifPresent(fn)` | Ejecuta una acción si tiene valor |
| `.isPresent()` | Retorna `true` si tiene valor |

---

### 7. Stream API para buscar y filtrar

Se usó la Stream API de Java para operar sobre colecciones de forma funcional y declarativa:

```java
// Verificar si existe un libro con ese título (ignorando mayúsculas)
boolean encontrado = i_repo.findAll().stream()
    .anyMatch(libros -> libros.getTitulo() != null
        && libros.getTitulo().equalsIgnoreCase(titulo));
```

Métodos de Stream usados en el proyecto:

| Método | Qué hace |
|---|---|
| `.stream()` | Convierte la lista en un stream |
| `.filter(condicion)` | Filtra elementos que cumplen la condición |
| `.findFirst()` | Retorna el primer elemento como `Optional` |
| `.anyMatch(condicion)` | Retorna `true` si algún elemento cumple la condición |

---

### 8. Modelo de dominio — Libros

El modelo `Libros` es un POJO con constructor completo, getters y dos métodos sobrescritos importantes:

```java
public class Libros implements Cloneable {
    private long idLibro;
    private String autor;
    private String titulo;
    private LocalDate fechaPublicacion;

    // clone() permite copiar el objeto sin compartir la referencia en memoria
    @Override
    public Libros clone() {
        try {
            return (Libros) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new AssertionError();
        }
    }

    // toString() facilita ver el estado del objeto al depurar
    @Override
    public String toString() {
        return "id: " + idLibro + " titulo: " + titulo + " Autor: " + autor + " Fecha: " + fechaPublicacion;
    }
}
```

Se usa `LocalDate` (paquete `java.time`) para representar fechas sin componente de hora, más apropiado para fechas de publicación.

---

### 9. Repositorio en memoria

El repositorio usa un `ArrayList` como base de datos temporal. Se precargan datos de prueba en el constructor:

```java
@Repository
public class RepoLibros implements I_RepoLibros {
    private final List<Libros> libros = new ArrayList<>();

    public RepoLibros() {
        libros.add(new Libros(1L, "Miguel de Cervantes", "El Quijote", LocalDate.of(1605, 1, 16)));
        libros.add(new Libros(2L, "Gabriel García Márquez", "Cien Años de Soledad", LocalDate.of(1967, 5, 30)));
        libros.add(new Libros(3L, "J.K. Rowling", "Harry Potter y la Piedra Filosofal", LocalDate.of(1997, 6, 26)));
        libros.add(new Libros(4L, "George Orwell", "1984", LocalDate.of(1949, 6, 8)));
        libros.add(new Libros(5L, "F. Scott Fitzgerald", "El Gran Gatsby", LocalDate.of(1925, 4, 10)));
    }
}
```

Esto simula una base de datos sin necesidad de configurar ninguna. Los datos se pierden al reiniciar la app.

---

### 10. Endpoints de la API

| Método HTTP | Ruta | Descripción | Respuesta |
|---|---|---|---|
| `GET` | `/api/libros/todos` | Lista todos los libros | `200 OK` con array JSON |
| `GET` | `/api/libros/{id}` | Obtiene un libro por ID | `200 OK` o `404 Not Found` |
| `POST` | `/api/libros` | Crea un nuevo libro | `200 OK` con el libro creado |
| `DELETE` | `/api/libros/{id}` | Elimina un libro por ID | `204 No Content` |

Ejemplo de cuerpo JSON para el POST:

```json
{
  "idLibro": 6,
  "autor": "Antoine de Saint-Exupéry",
  "titulo": "El Principito",
  "fechaPublicacion": "1943-04-06"
}
```

---

### 11. Dependencias del proyecto (pom.xml)

```xml
<!-- Web MVC: habilita el servidor embebido y la API REST -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-webmvc</artifactId>
</dependency>

<!-- DevTools: reinicia la app automáticamente al cambiar código -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-devtools</artifactId>
    <scope>runtime</scope>
</dependency>

<!-- Lombok: genera getters, setters, constructores y más en tiempo de compilación -->
<dependency>
    <groupId>org.projectlombok</groupId>
    <artifactId>lombok</artifactId>
    <optional>true</optional>
</dependency>
```

---

### 12. application.properties

Archivo de configuración central de Spring Boot. Sin tocar código Java se puede:

```properties
# Nombre de la aplicación
spring.application.name=libreria

# Puerto del servidor embebido (por defecto es 8080)
server.port=8080
```

En este archivo también se configuran conexiones a base de datos, niveles de log, JWT secrets, etc.

---

## Cómo ejecutar el proyecto

```bash
# Clonar el repositorio
git clone https://github.com/MatiSanchezDev/SpringBoot-desde-cero-infoconfig-part2.git

# Entrar al directorio
cd SpringBoot-desde-cero-infoconfig-part2

# Ejecutar con Maven Wrapper
./mvnw spring-boot:run
```

La API queda disponible en `http://localhost:8080`

---

## Próximos pasos sugeridos

- Conectar a una base de datos real con **Spring Data JPA + H2 o PostgreSQL**
- Agregar validaciones con **Bean Validation** (`@NotNull`, `@Size`, `@NotBlank`)
- Implementar endpoint `PUT` para actualizar libros existentes
- Manejo global de excepciones con `@ControllerAdvice` y `@ExceptionHandler`
- Usar **Lombok** para eliminar getters/setters escritos manualmente en el modelo
- Agregar paginación en el endpoint de listar todos
