package com.biblioteca;

import java.util.Arrays;
import java.util.List;

public class Libro {
    private int id;
    private String titulo;
    private String autor;
    private String genero;
    private String color;
    private String contenido;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
    public String getAutor() { return autor; }
    public void setAutor(String autor) { this.autor = autor; }
    public String getGenero() { return genero; }
    public void setGenero(String genero) { this.genero = genero; }
    public String getColor() { return color; }
    public void setColor(String color) { this.color = color; }
    public String getContenido() { return contenido; }
    public void setContenido(String contenido) { this.contenido = contenido; }

    // Separa la página del libro en párrafos
    public List<String> getParrafos() {
        return Arrays.stream(contenido.split("\\R+"))
                     .filter(s -> !s.isBlank())
                     .toList();
    }
}
