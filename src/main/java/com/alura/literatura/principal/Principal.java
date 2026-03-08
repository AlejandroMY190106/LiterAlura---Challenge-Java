package com.alura.literatura.principal;

import com.alura.literatura.model.*;
import com.alura.literatura.repository.AutorRepository;
import com.alura.literatura.repository.LibroRepository;
import com.alura.literatura.service.ConsumoAPI;
import com.alura.literatura.service.ConvierteDatos;

import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class Principal {

    private Scanner teclado = new Scanner(System.in);
    private ConsumoAPI consumoAPI = new ConsumoAPI();
    private ConvierteDatos conversor = new ConvierteDatos();
    private final String URL_BASE = "https://gutendex.com/books/";

    private LibroRepository libroRepository;
    private AutorRepository autorRepository;

    public Principal(LibroRepository libroRepository, AutorRepository autorRepository) {
        this.libroRepository = libroRepository;
        this.autorRepository = autorRepository;
    }

    public void muestraElMenu() {
        int opcion = -1;
        while (opcion != 0) {
            String menu = """
                    \n========== MENÚ ==========
                    Elija la opción a través de su número:
                    1- buscar libro por título
                    2- listar libros registrados
                    3- listar autores registrados
                    4- listar autores vivos en un determinado año
                    5- listar libros por idioma
                    0- salir
                    ==========================
                    """;
            System.out.println(menu);
            try {
                opcion = Integer.parseInt(teclado.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Opción inválida, ingrese un número.");
                continue;
            }

            switch (opcion) {
                case 1 -> buscarLibroPorTitulo();
                case 2 -> listarLibrosRegistrados();
                case 3 -> listarAutoresRegistrados();
                case 4 -> listarAutoresVivosPorAnio();
                case 5 -> listarLibrosPorIdioma();
                case 0 -> System.out.println("Cerrando la aplicación...");
                default -> System.out.println("Opción inválida");
            }
        }
    }

    private void buscarLibroPorTitulo() {
        System.out.println("Ingrese el nombre del libro que desea buscar:");
        String nombreLibro = teclado.nextLine().trim();

        // Verificar si ya existe en la BD
        Optional<Libro> libroExistente = libroRepository.findByTituloContainingIgnoreCase(nombreLibro);
        if (libroExistente.isPresent()) {
            System.out.println("\nEl libro ya está registrado en la base de datos:");
            System.out.println(libroExistente.get());
            return;
        }

        // Consultar la API
        String url = URL_BASE + "?search=" + nombreLibro.replace(" ", "+");
        String json = consumoAPI.obtenerDatos(url);
        DatosRespuesta datosRespuesta = conversor.obtenerDatos(json, DatosRespuesta.class);

        if (datosRespuesta.resultados() == null || datosRespuesta.resultados().isEmpty()) {
            System.out.println("Libro no encontrado en la API.");
            return;
        }

        DatosLibro datosLibro = datosRespuesta.resultados().get(0);

        if (datosLibro.autores() == null || datosLibro.autores().isEmpty()) {
            System.out.println("El libro no tiene autor registrado.");
            return;
        }

        DatosAutor datosAutor = datosLibro.autores().get(0);

        // Buscar o crear el autor
        Autor autor = autorRepository.findByNombre(datosAutor.nombre())
                .orElseGet(() -> autorRepository.save(new Autor(datosAutor)));

        // Guardar el libro
        Libro libro = new Libro(datosLibro, autor);
        libroRepository.save(libro);

        System.out.println("\n" + libro);
    }

    private void listarLibrosRegistrados() {
        List<Libro> libros = libroRepository.findAll();
        if (libros.isEmpty()) {
            System.out.println("No hay libros registrados en la base de datos.");
            return;
        }
        libros.forEach(l -> System.out.println("\n" + l));
    }

    private void listarAutoresRegistrados() {
        List<Autor> autores = autorRepository.findAll();
        if (autores.isEmpty()) {
            System.out.println("No hay autores registrados en la base de datos.");
            return;
        }
        autores.forEach(a -> System.out.println("\n" + a));
    }

    private void listarAutoresVivosPorAnio() {
        System.out.println("Ingrese el año vivo de autor(es) que desea buscar:");
        try {
            int anio = Integer.parseInt(teclado.nextLine().trim());
            List<Autor> autores = autorRepository
                    .findByFechaNacimientoLessThanEqualAndFechaFallecimientoGreaterThanEqual(anio, anio);
            if (autores.isEmpty()) {
                System.out.println("No se encontraron autores vivos en el año " + anio + ".");
            } else {
                autores.forEach(a -> System.out.println("\n" + a));
            }
        } catch (NumberFormatException e) {
            System.out.println("Año inválido.");
        }
    }

    private void listarLibrosPorIdioma() {
        String opciones = """
                Ingrese el idioma para buscar los libros:
                es- español
                en- inglés
                """;
        System.out.println(opciones);
        String idioma = teclado.nextLine().trim().toLowerCase();

        if (!idioma.equals("es") && !idioma.equals("en")) {
            System.out.println("Idioma no válido. Use 'es' o 'en'.");
            return;
        }

        List<Libro> libros = libroRepository.findByIdioma(idioma);
        if (libros.isEmpty()) {
            System.out.println("No hay libros registrados en el idioma seleccionado.");
        } else {
            libros.forEach(l -> System.out.println("\n" + l));
        }
    }
}
