package com.literalura.literalura.service;

import com.literalura.literalura.client.GutendexClient;
import com.literalura.literalura.dto.GutendexAuthorDTO;
import com.literalura.literalura.dto.GutendexBookDTO;
import com.literalura.literalura.model.Author;
import com.literalura.literalura.model.Book;
import com.literalura.literalura.repository.AuthorRepository;
import com.literalura.literalura.repository.BookRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class CatalogService {

    private final GutendexClient client;
    private final AuthorRepository authors;
    private final BookRepository books;

    public CatalogService(GutendexClient client, AuthorRepository authors, BookRepository books) {
        this.client = client;
        this.authors = authors;
        this.books = books;
    }

    @Transactional
    public Optional<Book> searchAndSaveFirstBookByTitle(String title) {
        Optional<GutendexBookDTO> dtoOpt = client.searchFirstByTitle(title);
        if (dtoOpt.isEmpty()) return Optional.empty();

        GutendexBookDTO dto = dtoOpt.get();

        // Idioma: tomamos el primero
        String language = null;
        if (dto.getLanguages() != null && !dto.getLanguages().isEmpty()) {
            language = dto.getLanguages().get(0);
        }

        // Autor: tomamos el primero
        String authorName;
        Integer birth;
        Integer death;
        if (dto.getAuthors() != null && !dto.getAuthors().isEmpty()) {
            GutendexAuthorDTO adto = dto.getAuthors().get(0);
            if (adto.getName() != null && !adto.getName().isBlank()) {
                authorName = adto.getName().trim();
            } else {
                authorName = "Autor desconocido";
            }
            birth = adto.getBirthYear();
            death = adto.getDeathYear();
        } else {
            death = null;
            birth = null;
            authorName = "Autor desconocido";
        }

        // Reusar autor por nombre
        Author author = authors.findFirstByNameIgnoreCase(authorName)
                .orElseGet(() -> authors.save(new Author(authorName, birth, death)));

        // Suave actualización si antes estaban null
        boolean updated = false;
        if (author.getBirthYear() == null && birth != null) { author.setBirthYear(birth); updated = true; }
        if (author.getDeathYear() == null && death != null) { author.setDeathYear(death); updated = true; }
        if (updated) authors.save(author);

        // Evitar libro duplicado (título + autor)
        String titleFound = dto.getTitle() == null ? "Sin título" : dto.getTitle().trim();
        if (books.existsByTitleIgnoreCaseAndAuthor_NameIgnoreCase(titleFound, authorName)) {
            return books.findAll().stream()
                    .filter(b -> b.getTitle().equalsIgnoreCase(titleFound)
                            && b.getAuthor().getName().equalsIgnoreCase(authorName))
                    .findFirst();
        }

        Integer downloads = (dto.getDownloadCount() != null) ? dto.getDownloadCount() : 0;
        Book book = new Book(titleFound, language, downloads, author);
        return Optional.of(books.save(book));
    }

    public List<Book> listAllBooks() {
        return books.findAll();
    }

    public List<Book> findBooksByLanguage(String code) {
        return books.findByLanguageCodeIgnoreCase(code);
    }

    public long countBooksByLanguage(String code) {
        return books.countByLanguageCodeIgnoreCase(code);
    }

    public List<Author> listAllAuthors() {
        return authors.findAll();
    }

    public List<Author> findAuthorsAliveInYear(int year) {
        return authors
                .findByBirthYearLessThanEqualAndDeathYearIsNullOrBirthYearLessThanEqualAndDeathYearGreaterThanEqual(
                        year, year, year
                );
    }
}
