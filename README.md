# LiteraLura 📚

Aplicación de consola desarrollada con Spring Boot que permite buscar libros a través de la API de [Gutendex](https://gutendex.com/) y persistirlos en una base de datos PostgreSQL para su posterior consulta.

Proyecto desarrollado como parte del **Challenge Literalura** de [Alura](https://www.alura.com.br/).

---

## Tecnologías utilizadas

| Tecnología       | Versión |
| ---------------- | ------- |
| Java             | 25      |
| Spring Boot      | 4.0.3   |
| Spring Data JPA  | —       |
| PostgreSQL       | —       |
| Jackson Databind | —       |
| Maven            | —       |

---

## Funcionalidades

Al ejecutar la aplicación se muestra un menú interactivo en la consola con las siguientes opciones:

```
========== MENÚ ==========
Elija la opción a través de su número:
1- buscar libro por título
2- listar libros registrados
3- listar autores registrados
4- listar autores vivos en un determinado año
5- listar libros por idioma
0- salir
==========================
```

### Opción 1 — Buscar libro por título

Busca un libro en la API de Gutendex por su título. Si ya se encuentra registrado en la base de datos, muestra la información almacenada. En caso contrario, obtiene el primer resultado de la API, guarda el libro y su autor, y muestra la información en pantalla.

### Opción 2 — Listar libros registrados

Muestra todos los libros que han sido guardados en la base de datos local, incluyendo título, autor, idioma y número de descargas.

### Opción 3 — Listar autores registrados

Muestra todos los autores registrados en la base de datos, junto con sus fechas de nacimiento y fallecimiento y los títulos de sus libros.

### Opción 4 — Listar autores vivos en un determinado año

Solicita un año y devuelve los autores que estaban vivos durante ese período (nacidos antes o en ese año y fallecidos después o en ese año).

### Opción 5 — Listar libros por idioma

Filtra los libros registrados según el idioma seleccionado:

- `es` — Español
- `en` — Inglés

---

## Estructura del proyecto

```
src/
└── main/
    ├── java/com/alura/literatura/
    │   ├── LiteraturaApplication.java     # Punto de entrada (CommandLineRunner)
    │   ├── model/
    │   │   ├── Autor.java                 # Entidad JPA para autores
    │   │   ├── Libro.java                 # Entidad JPA para libros
    │   │   ├── DatosAutor.java            # Record para deserializar autores desde la API
    │   │   ├── DatosLibro.java            # Record para deserializar libros desde la API
    │   │   └── DatosRespuesta.java        # Record para deserializar la respuesta de la API
    │   ├── principal/
    │   │   └── Principal.java             # Lógica del menú y flujo de la aplicación
    │   ├── repository/
    │   │   ├── AutorRepository.java       # Repositorio JPA para Autor
    │   │   └── LibroRepository.java       # Repositorio JPA para Libro
    │   └── service/
    │       ├── ConsumoAPI.java            # Cliente HTTP para consumir Gutendex
    │       ├── ConvierteDatos.java        # Deserialización JSON con Jackson
    │       └── IConvierteDatos.java       # Interfaz del servicio de conversión
    └── resources/
        └── application.yaml              # Configuración de la aplicación y base de datos
```

---

## Configuración

La conexión a la base de datos se configura mediante variables de entorno para mantener las credenciales fuera del código fuente:

| Variable      | Descripción                                        |
| ------------- | -------------------------------------------------- |
| `DB_HOST`     | Host y puerto de PostgreSQL (ej. `localhost:5432`) |
| `DB_USER`     | Usuario de la base de datos                        |
| `DB_PASSWORD` | Contraseña de la base de datos                     |

La base de datos debe llamarse `literalura`. Puedes crearla con:

```sql
CREATE DATABASE literalura;
```

El esquema de tablas se genera automáticamente gracias a `hibernate.ddl-auto: update`.

---

## Cómo ejecutar

### Requisitos previos

- Java 25+
- Maven 3.9+
- PostgreSQL en ejecución con la base de datos `literalura` creada

### Pasos

1. Clona el repositorio:

   ```bash
   git clone <url-del-repositorio>
   cd literatura
   ```

2. Configura las variables de entorno:

   ```bash
   # Windows (PowerShell)
   $env:DB_HOST="localhost:5432"
   $env:DB_USER="tu_usuario"
   $env:DB_PASSWORD="tu_contraseña"

   # Linux / macOS
   export DB_HOST=localhost:5432
   export DB_USER=tu_usuario
   export DB_PASSWORD=tu_contraseña
   ```

3. Compila y ejecuta:
   ```bash
   mvn spring-boot:run
   ```

---

## API utilizada

Este proyecto consume la API pública **[Gutendex](https://gutendex.com/)**, que proporciona acceso a más de 70 000 libros del dominio público del Proyecto Gutenberg.

- Endpoint de búsqueda: `https://gutendex.com/books/?search=<titulo>`

---

## Modelo de datos

```
Autor
 ├── id (PK)
 ├── nombre (único)
 ├── fechaNacimiento
 ├── fechaFallecimiento
 └── libros (OneToMany → Libro)

Libro
 ├── id (PK)
 ├── titulo (único)
 ├── idioma
 ├── numeroDescargas
 └── autor (ManyToOne → Autor)
```
