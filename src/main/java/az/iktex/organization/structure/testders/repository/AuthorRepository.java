package az.iktex.organization.structure.testders.repository;

import az.iktex.organization.structure.testders.entity.Author;
import jakarta.persistence.QueryHint;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.QueryHints;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface AuthorRepository extends JpaRepository<Author, Long> {

    // ---------- ORM (derived query) ----------

    boolean existsByNameAndSurname(String name, String surname);

    boolean existsByNameAndSurnameAndIdNot(String name, String surname, Long id);

    // query cache yalnız id-ləri saxlayır, müəlliflərin özü "authors" region-undan gəlir
    @QueryHints(@QueryHint(name = "org.hibernate.cacheable", value = "true"))
    List<Author> findAllByCountry(String country);

    // ---------- JPQL ----------

    @Query("select a from Author a where a.authorBooks is empty")
    List<Author> findAllWithoutBooks();

    @Query("select a from AuthorBook ab join ab.author a where ab.book.id = :bookId")
    List<Author> findAllByBookId(@Param("bookId") Long bookId);
}
