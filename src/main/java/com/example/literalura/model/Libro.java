package com.example.literalura.model;

import jakarta.persistence.*;

@Entity
@Table(name = "libros")
public class Libro {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(unique = true)
    private String titulo;
    private String autor;
    private Integer fechaDeNacimiento;
    private Integer fechaDeFallecimiento;
    private String idioma;
    private Double numeroDeDescargas;

    public Libro() {}

    public Libro(DatosLibro datosLibro) {
        this.titulo = datosLibro.titulo();
        this.idioma = datosLibro.idiomas().get(0);
        this.numeroDeDescargas = datosLibro.numeroDeDescargas();
        if (!datosLibro.autor().isEmpty()) {
            DatosAutor autorDatos = datosLibro.autor().get(0);
            this.autor = autorDatos.nombre();
            this.fechaDeNacimiento = Integer.valueOf(autorDatos.fechaDeNacimiento());
            this.fechaDeFallecimiento = (autorDatos.fechaDeFallecimiento() != null) ?
                    Integer.valueOf(autorDatos.fechaDeFallecimiento()) : null;
        }
    }

    // Getters
    public String getTitulo() { return titulo; }
    public String getAutor() { return autor; }
    public String getIdioma() { return idioma; }

    @Override
    public String toString() {
        return String.format("----- LIBRO -----\nTitulo: %s\nAutor: %s\nIdioma: %s\nDescargas: %.2f\n-----------------",
                titulo, autor, idioma, numeroDeDescargas);
    }
}