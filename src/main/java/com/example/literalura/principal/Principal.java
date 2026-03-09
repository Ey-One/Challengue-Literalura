package com.example.literalura.principal;

import com.example.literalura.model.Datos;
import com.example.literalura.model.DatosLibro;
import com.example.literalura.model.Libro;
import com.example.literalura.repository.LibroRepository;
import com.example.literalura.service.ConsumoAPI;
import com.example.literalura.service.ConvierteDatos;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class Principal {
    private Scanner lectura = new Scanner(System.in);
    private ConsumoAPI consumoApi = new ConsumoAPI();
    private ConvierteDatos conversor = new ConvierteDatos();
    private final String URL_BASE = "https://gutendex.com/books/?search=";
    private LibroRepository repositorio;

    public Principal(LibroRepository repository) {
        this.repositorio = repository;
    }

    public void muestraElMenu() {
        var opcion = -1;
        while (opcion != 0) {
            var menu = """
                    **************************************************
                    1 - Buscar libro por título 
                    2 - Listar libros registrados
                    3 - Listar autores registrados
                    4 - Listar autores vivos en un determinado año
                    5 - Listar libros por idioma
                                  
                    0 - Salir
                    **************************************************
                    """;
            System.out.println(menu);

            try {
                opcion = lectura.nextInt();
                lectura.nextLine();
            } catch (Exception e) {
                System.out.println("Opción inválida. Por favor, ingresa un número.");
                lectura.nextLine();
                continue;
            }

            switch (opcion) {
                case 1 -> buscarLibroWeb();
                case 2 -> listarLibrosRegistrados();
                case 3 -> listarAutoresRegistrados();
                case 4 -> listarAutoresVivos();
                case 5 -> listarLibrosPorIdioma();
                case 0 -> System.out.println("Cerrando la aplicación...");
                default -> System.out.println("Opción inválida.");
            }
        }
    }

    private void buscarLibroWeb() {
        System.out.println("Escribe el nombre del libro que deseas buscar:");
        var nombreLibro = lectura.nextLine();
        var json = consumoApi.obtenerDatos(URL_BASE + nombreLibro.replace(" ", "+"));
        var datosBusqueda = conversor.obtenerDatos(json, Datos.class);

        if (datosBusqueda.resultados() != null && !datosBusqueda.resultados().isEmpty()) {
            DatosLibro primerLibro = datosBusqueda.resultados().get(0);

            // Validación de duplicados en BD
            Optional<Libro> libroExistente = repositorio.findByTituloContainsIgnoreCase(primerLibro.titulo());

            if (libroExistente.isPresent()) {
                System.out.println("\n[AVISO] El libro '" + primerLibro.titulo() + "' ya está en tu biblioteca.\n");
            } else {
                Libro libro = new Libro(primerLibro);
                repositorio.save(libro);
                System.out.println("\n--- [EXITO] LIBRO GUARDADO ---");
                System.out.println(libro);
            }
        } else {
            System.out.println("Libro no encontrado.");
        }
    }

    private void listarLibrosRegistrados() {
        List<Libro> libros = repositorio.findAll();
        if (libros.isEmpty()) {
            System.out.println("No hay libros registrados.");
        } else {
            System.out.println("\n--- LIBROS REGISTRADOS ---");
            libros.stream()
                    .sorted(Comparator.comparing(Libro::getTitulo))
                    .forEach(System.out::println);
        }
    }

    private void listarAutoresRegistrados() {
        List<Libro> libros = repositorio.findAll();
        if (libros.isEmpty()) {
            System.out.println("No hay autores registrados.");
        } else {
            System.out.println("\n--- AUTORES REGISTRADOS ---");
            libros.stream()
                    .map(Libro::getAutor)
                    .distinct()
                    .forEach(System.out::println);
        }
    }

    private void listarAutoresVivos() {
        System.out.println("Ingresa el año para buscar autores vivos:");
        try {
            var anio = lectura.nextInt();
            lectura.nextLine();
            List<Libro> libros = repositorio.buscarAutoresVivosEnAnio(anio);

            if (libros.isEmpty()) {
                System.out.println("No se encontraron autores vivos para el año " + anio);
            } else {
                System.out.println("\n--- AUTORES VIVOS EN EL AÑO " + anio + " ---");
                libros.stream()
                        .map(Libro::getAutor)
                        .distinct()
                        .forEach(System.out::println);
            }
        } catch (Exception e) {
            System.out.println("Año inválido.");
            lectura.nextLine();
        }
    }

    private void listarLibrosPorIdioma() {
        System.out.println("""
                Ingrese el código del idioma:
                es - español
                en - inglés
                fr - francés
                pt - portugués
                """);
        var idioma = lectura.nextLine();
        List<Libro> libros = repositorio.findByIdioma(idioma);

        if (libros.isEmpty()) {
            System.out.println("No hay libros en ese idioma.");
        } else {
            System.out.println("\n--- LIBROS EN EL IDIOMA '" + idioma + "' ---");
            libros.forEach(System.out::println);
        }
    }
}