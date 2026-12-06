# Biblioteca

Aplicación web monolítica hecha con **Spring Boot**, **JDBC** (`JdbcTemplate`) y **Thymeleaf**, con base de datos **MySQL**. Muestra una biblioteca de libros de dominio público; de cada libro se puede leer **una sola página**.

## Funcionalidades
- Listado de libros con portada, autor y género.
- Filtro por género (categorías).
- Lectura de una página de muestra por libro.
- Botón **Colocar Nuevo Libro**: abre un formulario (título, autor, género y texto). Si el género no existe, se crea como nueva categoría.
- Panel de administrador (`/admin`) para ver y editar el código desde la página.

## Tecnologías
- Java 17
- Spring Boot 3.3
- Spring JDBC (`JdbcTemplate`)
- Thymeleaf
- MySQL 8 / MariaDB (XAMPP + phpMyAdmin)
- Maven, Apache NetBeans

## Estructura
```
biblioteca-spring/
├── pom.xml
├── database/
│   └── biblioteca.sql          # Script de la base de datos
├── src/main/java/com/biblioteca/
│   ├── BibliotecaApplication.java
│   ├── Libro.java              # Modelo
│   ├── LibroRepository.java    # Acceso a datos con JDBC
│   ├── LibroController.java    # Rutas de la biblioteca
│   └── AdminController.java    # Panel de administrador
└── src/main/resources/
    ├── application.properties  # Conexión a MySQL y clave de admin
    └── templates/              # Vistas Thymeleaf
        ├── index.html
        ├── libro.html
        ├── admin.html
        └── admin-login.html
```

## Diagrama Entidad-Relación (DER)
```mermaid
erDiagram
    GENEROS ||--o{ LIBROS : "tiene"
    LIBROS ||--|| PAGINAS : "contiene"

    GENEROS {
        int id PK
        varchar nombre UK
    }
    LIBROS {
        int id PK
        varchar titulo
        varchar autor
        int genero_id FK
        varchar color_portada
    }
    PAGINAS {
        int id PK
        int libro_id FK, UK
        text contenido
    }
```

## Cómo ejecutarlo
1. Instalar **JDK 17 o superior**, **XAMPP** y **Apache NetBeans**.
2. Encender **MySQL** en XAMPP.
3. Abrir `http://localhost/phpmyadmin`, ir a la pestaña **SQL**, pegar el contenido de `database/biblioteca.sql` y ejecutar.
4. Revisar `src/main/resources/application.properties` (usuario y contraseña de MySQL).
5. Abrir el proyecto en NetBeans (**File → Open Project**), hacer **Clean and Build** y ejecutar `BibliotecaApplication.java` (**Run File**).
6. Abrir `http://localhost:8080`.

## Administrador
Entrar a `http://localhost:8080/admin`. La clave se configura en `application.properties` (`admin.clave`).

## Video de sustentación
https://drive.google.com/file/d/1II9Y8o7q7F-zsVugxLptZk-WjGRIMnKC/view?usp=drive_link

## Autor
Silvia Juliana Vargas Mendoza
