package az.iktex.organization.structure.testders.service;

import az.iktex.organization.structure.testders.entity.Course;
import az.iktex.organization.structure.testders.entity.Student;
import az.iktex.organization.structure.testders.enums.ErrorCode;
import az.iktex.organization.structure.testders.exception.AlreadyExistsException;
import az.iktex.organization.structure.testders.exception.BusinessException;
import az.iktex.organization.structure.testders.exception.NotFoundException;
import az.iktex.organization.structure.testders.repository.CourseRepository;
import az.iktex.organization.structure.testders.repository.StudentRepository;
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
            throw new BusinessException(ErrorCode.COURSE_FULL, course.getTitle());
        }
    }

    // NESTED: savepoint açılır, bir kursda xəta olsa, əvvəl yazılan kurslar qalır.
    // reserveSeat burada bilərəkdən birbaşa (proxy-siz) çağırılır: proxy-dən keçsəydi,
    // onun atdığı xəta bütün tranzaksiyanı rollback-only edərdi
    @Transactional(propagation = Propagation.NESTED)
    public void enrollNested(Student student, Long courseId) {
        Course course = findCourse(courseId);
        if (studentRepository.existsByIdAndCoursesId(student.getId(), courseId)) {
            throw new AlreadyExistsException(ErrorCode.STUDENT_ALREADY_ENROLLED, course.getTitle());
        }
        reserveSeat(courseId);
        student.addCourse(course);
        studentRepository.flush();
    }

    private Course findCourse(Long id) {
        return courseRepository.findById(id)
                .orElseThrow(() -> new NotFoundException(ErrorCode.COURSE_NOT_FOUND, id));
    }
}
