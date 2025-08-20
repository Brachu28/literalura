package com.literalura.literalura.repository;

import com.literalura.literalura.model.Book;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BookRepository extends JpaRepository<Book, Long> {

    List<Book> findByLanguageCodeIgnoreCase(String languageCode);

    long countByLanguageCodeIgnoreCase(String languageCode);

    boolean existsByTitleIgnoreCaseAndAuthor_NameIgnoreCase(String title, String authorName);
}
