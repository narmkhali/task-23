package az.iktex.organization.structure.testders.repository;

import az.iktex.organization.structure.testders.entity.User;
import az.iktex.organization.structure.testders.enums.Gender;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    // ---------- ORM (derived query) ----------

    boolean existsByEmail(String email);

    boolean existsByEmailAndIdNot(String email, Long id);

    // passport inverse tərəfdir, LAZY olsa da hər user üçün ayrıca SELECT gedir. EntityGraph onu JOIN ilə gətirir
    @EntityGraph(attributePaths = "passport")
    Optional<User> findByEmail(String email);

    @EntityGraph(attributePaths = "passport")
    List<User> findAllByGender(Gender gender);

    // ---------- JPQL ----------

    @Query("select u from User u left join fetch u.passport where u.id = :id")
    Optional<User> findByIdWithPassport(@Param("id") Long id);

    @Query("select u from User u left join fetch u.passport")
    List<User> findAllWithPassport();

    @Query("select u from User u left join fetch u.passport p where p.id is null")
    List<User> findAllWithoutPassport();
}
