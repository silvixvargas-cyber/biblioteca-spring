package com.biblioteca;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import java.util.Random;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public class LibroRepository {

    private final JdbcTemplate jdbc;
    private final Random random = new Random();

    private static final String[] COLORES = {
        "#8a3b12", "#5b3a8c", "#0f6b73", "#1c5fa8",
        "#2f7d4f", "#c2477a", "#3b3b3b", "#7a5c12"
    };

    public LibroRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private static final String BASE =
        "SELECT l.id, l.titulo, l.autor, g.nombre AS genero, l.color_portada, p.contenido " +
        "FROM libros l " +
        "JOIN generos g ON g.id = l.genero_id " +
        "JOIN paginas p ON p.libro_id = l.id ";

    private final RowMapper<Libro> mapper = (rs, n) -> {
        Libro l = new Libro();
        l.setId(rs.getInt("id"));
        l.setTitulo(rs.getString("titulo"));
        l.setAutor(rs.getString("autor"));
        l.setGenero(rs.getString("genero"));
        l.setColor(rs.getString("color_portada"));
        l.setContenido(rs.getString("contenido"));
        return l;
    };

    public List<Libro> buscarTodos() {
        return jdbc.query(BASE + "ORDER BY l.id", mapper);
    }

    public List<Libro> buscarPorGenero(String genero) {
        return jdbc.query(BASE + "WHERE g.nombre = ? ORDER BY l.id", mapper, genero);
    }

    public Libro buscarPorId(int id) {
        List<Libro> r = jdbc.query(BASE + "WHERE l.id = ?", mapper, id);
        return r.isEmpty() ? null : r.get(0);
    }

    public List<String> listarGeneros() {
        return jdbc.queryForList("SELECT nombre FROM generos ORDER BY id", String.class);
    }

    // Guarda un libro nuevo. Si el género no existe, lo crea (así aparece como categoría).
    @Transactional
    public void guardar(String titulo, String autor, String genero, String contenido) {
        List<Integer> ids = jdbc.queryForList(
            "SELECT id FROM generos WHERE nombre = ?", Integer.class, genero);
        int generoId;
        if (ids.isEmpty()) {
            KeyHolder kh = new GeneratedKeyHolder();
            jdbc.update(con -> {
                PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO generos (nombre) VALUES (?)", Statement.RETURN_GENERATED_KEYS);
                ps.setString(1, genero);
                return ps;
            }, kh);
            generoId = kh.getKey().intValue();
        } else {
            generoId = ids.get(0);
        }

        String color = COLORES[random.nextInt(COLORES.length)];
        KeyHolder kh2 = new GeneratedKeyHolder();
        jdbc.update(con -> {
            PreparedStatement ps = con.prepareStatement(
                "INSERT INTO libros (titulo, autor, genero_id, color_portada) VALUES (?, ?, ?, ?)",
                Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, titulo);
            ps.setString(2, autor);
            ps.setInt(3, generoId);
            ps.setString(4, color);
            return ps;
        }, kh2);
        int libroId = kh2.getKey().intValue();

        jdbc.update("INSERT INTO paginas (libro_id, contenido) VALUES (?, ?)", libroId, contenido);
    }
}
