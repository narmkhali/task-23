package az.iktex.organization.structure.testders.service;

import az.iktex.organization.structure.testders.entity.Course;
import az.iktex.organization.structure.testders.entity.Student;
import az.iktex.organization.structure.testders.repository.CourseRepository;
import az.iktex.organization.structure.testders.repository.StudentRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EnrollmentService {

    private final CourseRepository courseRepository;
    private final StudentRepository studentRepository;

    // MANDATORY: yer yoxlaması və kursa yazılma eyni tranzaksiyada olmalıdır, tək çağırılsa mənası yoxdur
    @Transactional(propagation = Propagation.MANDATORY)
    public void reserveSeat(Long courseId) {
        Course course = findCourse(courseId);
        if (studentRepository.countByCoursesId(courseId) >= course.getCapacity()) {
            throw new IllegalStateException("Kursda boş yer yoxdur: " + course.getTitle());
        }
    }

    // NESTED: savepoint açılır, bir kursda xəta olsa, əvvəl yazılan kurslar qalır.
    // reserveSeat burada bilərəkdən birbaşa (proxy-siz) çağırılır: proxy-dən keçsəydi,
    // onun atdığı xəta bütün tranzaksiyanı rollback-only edərdi
    @Transactional(propagation = Propagation.NESTED)
    public void enrollNested(Student student, Long courseId) {
        Course course = findCourse(courseId);
        if (studentRepository.existsByIdAndCoursesId(student.getId(), courseId)) {
            throw new IllegalStateException("Tələbə artıq bu kursa yazılıb: " + course.getTitle());
        }
        reserveSeat(courseId);
        student.addCourse(course);
        studentRepository.flush();
    }

    private Course findCourse(Long id) {
        return courseRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Kurs tapılmadı: " + id));
    }
}
