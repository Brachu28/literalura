package com.literalura.literalura.model;

import jakarta.persistence.*;

@Entity
@Table(name = "books", uniqueConstraints = {
        @UniqueConstraint(name = "uk_book_title_author", columnNames = {"title", "author_id"})
}, indexes = {
        @Index(name = "idx_book_language", columnList = "language_code")
})
public class Book {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 400)
    private String title;

    @Column(name = "language_code", length = 10)
    private String languageCode;

    private Integer downloadCount;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "author_id", foreignKey = @ForeignKey(name = "fk_book_author"))
    private Author author;

    public Book() {}
    public Book(String title, String languageCode, Integer downloadCount, Author author) {
        this.title = title;
        this.languageCode = languageCode;
        this.downloadCount = downloadCount;
        this.author = author;
    }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public String getLanguageCode() { return languageCode; }
    public Integer getDownloadCount() { return downloadCount; }
    public Author getAuthor() { return author; }
    public void setId(Long id) { this.id = id; }
    public void setTitle(String title) { this.title = title; }
    public void setLanguageCode(String languageCode) { this.languageCode = languageCode; }
    public void setDownloadCount(Integer downloadCount) { this.downloadCount = downloadCount; }
    public void setAuthor(Author author) { this.author = author; }

    @Override
    public String toString() {
        String authorName = (author == null) ? "¿?" : author.getName();
        return "Libro{id=" + id +
                ", título='" + title + '\'' +
                ", autor='" + authorName + '\'' +
                ", idioma='" + languageCode + '\'' +
                ", descargas=" + downloadCount +
                '}';
    }
}

