package az.iktex.organization.structure.testders.repository;

import az.iktex.organization.structure.testders.entity.Course;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface CourseRepository extends JpaRepository<Course, Long> {

    // ---------- ORM (derived query) ----------

    boolean existsByTitle(String title);

    boolean existsByTitleAndIdNot(String title, Long id);

    List<Course> findAllByStudentsId(Long studentId);

    // ---------- JPQL ----------

    @Query("select c from Course c left join fetch c.students where c.id = :id")
    Optional<Course> findByIdWithStudents(@Param("id") Long id);

    // bulk update L2 cache-dən yan keçir, ona görə Hibernate bütün "courses" region-unu təmizləyir
    @Modifying
    @Query("update Course c set c.teacher = :newTeacher where c.teacher = :oldTeacher")
    int changeTeacher(@Param("oldTeacher") String oldTeacher, @Param("newTeacher") String newTeacher);

    @Query("select c from Course c where size(c.students) >= :minCount")
    List<Course> findAllWithMinStudents(@Param("minCount") int minCount);
}
