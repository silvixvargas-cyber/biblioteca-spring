package com.biblioteca;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class LibroController {

    private final LibroRepository repo;

    public LibroController(LibroRepository repo) {
        this.repo = repo;
    }

    @GetMapping("/")
    public String inicio(@RequestParam(required = false) String genero, Model model) {
        model.addAttribute("libros",
            (genero == null || genero.isBlank()) ? repo.buscarTodos() : repo.buscarPorGenero(genero));
        model.addAttribute("generos", repo.listarGeneros());
        model.addAttribute("actual", genero);
        return "index";
    }

    @GetMapping("/libro/{id}")
    public String leer(@PathVariable int id, Model model) {
        Libro libro = repo.buscarPorId(id);
        if (libro == null) {
            return "redirect:/";
        }
        model.addAttribute("libro", libro);
        return "libro";
    }

    @PostMapping("/libro/nuevo")
    public String nuevo(@RequestParam String titulo,
                        @RequestParam String autor,
                        @RequestParam String genero,
                        @RequestParam String contenido) {
        if (titulo.isBlank() || autor.isBlank() || genero.isBlank() || contenido.isBlank()) {
            return "redirect:/";
        }
        repo.guardar(titulo.trim(), autor.trim(), genero.trim(), contenido.trim());
        return "redirect:/";
    }
}
