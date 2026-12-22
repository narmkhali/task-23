package az.iktex.organization.structure.testders.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

// Ara cədvəl ayrıca entity-dir ki, sonradan sütun (məsələn, müəllifin rolu) əlavə etmək mümkün olsun
@Entity
@Table(name = "author_book",
        uniqueConstraints = @UniqueConstraint(name = "uk_author_book", columnNames = {"author_id", "book_id"}))
@Cacheable
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE, region = "author-books")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AuthorBook {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    // cascade yoxdur: bu sətir silinəndə müəllif qalmalıdır
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "author_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_ab_author"))
    private Author author;

    // cascade yoxdur: bu sətir silinəndə kitab qalmalıdır
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "book_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_ab_book"))
    private Book book;
}
