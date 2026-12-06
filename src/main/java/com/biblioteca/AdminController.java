package com.biblioteca;

import static java.nio.charset.StandardCharsets.UTF_8;

import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AdminController {

    @Value("${admin.clave}")
    private String claveAdmin;

    private static final Path TEMPLATES = Paths.get("src/main/resources/templates");
    private static final Path JAVA = Paths.get("src/main/java/com/biblioteca");

    // Archivos que el admin puede ver y editar
    private static final Map<String, Path> ARCHIVOS = new LinkedHashMap<>();
    static {
        ARCHIVOS.put("index.html", TEMPLATES.resolve("index.html"));
        ARCHIVOS.put("libro.html", TEMPLATES.resolve("libro.html"));
        ARCHIVOS.put("LibroController.java", JAVA.resolve("LibroController.java"));
        ARCHIVOS.put("LibroRepository.java", JAVA.resolve("LibroRepository.java"));
        ARCHIVOS.put("Libro.java", JAVA.resolve("Libro.java"));
    }

    private boolean esAdmin(HttpSession s) {
        return Boolean.TRUE.equals(s.getAttribute("admin"));
    }

    @GetMapping("/admin")
    public String admin(HttpSession s) {
        return esAdmin(s) ? "redirect:/admin/editor" : "admin-login";
    }

    @PostMapping("/admin/login")
    public String login(@RequestParam("clave") String ingresada, HttpSession s, RedirectAttributes ra) {
        if (MessageDigest.isEqual(claveAdmin.getBytes(UTF_8), ingresada.getBytes(UTF_8))) {
            s.setAttribute("admin", true);
            s.setAttribute("csrf", UUID.randomUUID().toString());
            return "redirect:/admin/editor";
        }
        ra.addFlashAttribute("error", "Clave incorrecta");
        return "redirect:/admin";
    }

    @GetMapping("/admin/salir")
    public String salir(HttpSession s) {
        s.invalidate();
        return "redirect:/";
    }

    @GetMapping("/admin/editor")
    public String editor(@RequestParam(defaultValue = "index.html") String f,
                         HttpSession s, Model m) throws IOException {
        if (!esAdmin(s)) {
            return "redirect:/admin";
        }
        if (!ARCHIVOS.containsKey(f)) {
            f = "index.html";
        }
        Path p = ARCHIVOS.get(f);
        m.addAttribute("archivos", ARCHIVOS.keySet());
        m.addAttribute("actual", f);
        m.addAttribute("csrf", s.getAttribute("csrf"));
        m.addAttribute("existe", Files.exists(p));
        m.addAttribute("codigo", Files.exists(p)
            ? Files.readString(p, UTF_8)
            : "No se encontró el archivo: " + p.toAbsolutePath());
        m.addAttribute("esJava", f.endsWith(".java"));
        return "admin";
    }

    @PostMapping("/admin/guardar")
    public String guardar(@RequestParam String f, @RequestParam String codigo,
                          @RequestParam String csrf, HttpSession s,
                          RedirectAttributes ra) throws IOException {
        if (!esAdmin(s) || !csrf.equals(s.getAttribute("csrf"))) {
            return "redirect:/admin";
        }
        Path p = ARCHIVOS.get(f);
        if (p == null || !Files.exists(p)) {
            return "redirect:/admin/editor";
        }
        // copia de respaldo y guardado
        Files.copy(p, Paths.get(p.toString() + ".bak"), StandardCopyOption.REPLACE_EXISTING);
        Files.writeString(p, codigo, UTF_8);
        ra.addFlashAttribute("msg", "Guardado. Respaldo anterior: " + f + ".bak");
        return "redirect:/admin/editor?f=" + f;
    }
}
