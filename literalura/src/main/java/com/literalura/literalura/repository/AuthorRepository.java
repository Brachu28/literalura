package com.literalura.literalura.repository;

import com.literalura.literalura.model.Author;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AuthorRepository extends JpaRepository<Author, Long> {

    Optional<Author> findFirstByNameIgnoreCase(String name);

    // (birth <= year AND death IS NULL) OR (birth <= year AND death >= year)
    List<Author> findByBirthYearLessThanEqualAndDeathYearIsNullOrBirthYearLessThanEqualAndDeathYearGreaterThanEqual(
            Integer year1, Integer year2, Integer year3
    );
}
