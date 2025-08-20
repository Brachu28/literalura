package com.literalura.literalura.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class GutendexBookDTO {
    private String title;
    private List<GutendexAuthorDTO> authors;
    private List<String> languages;

    @JsonAlias("download_count")
    private Integer downloadCount;

    public String getTitle() { return title; }
    public List<GutendexAuthorDTO> getAuthors() { return authors; }
    public List<String> getLanguages() { return languages; }
    public Integer getDownloadCount() { return downloadCount; }

    public void setTitle(String title) { this.title = title; }
    public void setAuthors(List<GutendexAuthorDTO> authors) { this.authors = authors; }
    public void setLanguages(List<String> languages) { this.languages = languages; }
    public void setDownloadCount(Integer downloadCount) { this.downloadCount = downloadCount; }
}
