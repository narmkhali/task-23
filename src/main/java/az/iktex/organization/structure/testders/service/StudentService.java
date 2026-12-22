package az.iktex.organization.structure.testders.service;

import az.iktex.organization.structure.testders.entity.Course;
import az.iktex.organization.structure.testders.entity.Student;
import az.iktex.organization.structure.testders.enums.ErrorCode;
import az.iktex.organization.structure.testders.exception.AlreadyExistsException;
import az.iktex.organization.structure.testders.exception.BaseException;
import az.iktex.organization.structure.testders.exception.BusinessException;
import az.iktex.organization.structure.testders.exception.NotFoundException;
import az.iktex.organization.structure.testders.mapper.StudentMapper;
import az.iktex.organization.structure.testders.repository.CourseRepository;
import az.iktex.organization.structure.testders.repository.StudentRepository;
import az.iktex.organization.structure.testders.request.BulkEnrollRequest;
import az.iktex.organization.structure.testders.request.StudentRequest;
import az.iktex.organization.structure.testders.response.BulkEnrollResponse;
import az.iktex.organization.structure.testders.response.StudentResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class StudentService {

    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;
    private final StudentMapper studentMapper;
    private final EnrollmentService enrollmentService;

    @Transactional(propagation = Propagation.REQUIRED)
    public StudentResponse create(StudentRequest request) {
        Student student = studentRepository.save(studentMapper.toEntity(request));
        return studentMapper.toResponse(student);
    }

    public StudentResponse getById(Long id) {
        return studentMapper.toDetailResponse(findStudentWithCourses(id));
    }

    public List<StudentResponse> getAll() {
        return studentMapper.toResponseList(studentRepository.findAll());
    }

    public List<StudentResponse> getAllWithoutCourses() {
        return studentMapper.toResponseList(studentRepository.findAllWithoutCourses());
    }

    @Transactional(propagation = Propagation.REQUIRED)
    public StudentResponse update(Long id, StudentRequest request) {
        Student student = findStudent(id);
        studentMapper.updateEntity(request, student);
        return studentMapper.toResponse(student);
    }

    @Transactional(propagation = Propagation.REQUIRED)
    public void delete(Long id) {
        studentRepository.delete(findStudent(id));
    }

    @Transactional(propagation = Propagation.REQUIRED)
    public StudentResponse enroll(Long studentId, Long courseId) {
        Student student = findStudentWithCourses(studentId);
        Course course = findCourse(courseId);
        if (studentRepository.existsByIdAndCoursesId(studentId, courseId)) {
            throw new AlreadyExistsException(ErrorCode.STUDENT_ALREADY_ENROLLED, course.getTitle());
        }
        enrollmentService.reserveSeat(courseId);
        student.addCourse(course);
        return studentMapper.toDetailResponse(student);
    }

    @Transactional(propagation = Propagation.REQUIRED)
    public BulkEnrollResponse enrollBulk(Long studentId, BulkEnrollRequest request) {
        Student student = findStudentWithCourses(studentId);
        List<Long> enrolled = new ArrayList<>();
        Map<Long, String> skipped = new LinkedHashMap<>();
        for (Long courseId : request.courseIds()) {
            try {
                enrollmentService.enrollNested(student, courseId);
                enrolled.add(courseId);
            } catch (BaseException e) {
                skipped.put(courseId, e.getErrorCode().getCode());
            }
        }
        return new BulkEnrollResponse(enrolled, skipped);
    }

    @Transactional(propagation = Propagation.REQUIRED)
    public void unenroll(Long studentId, Long courseId) {
        Student student = findStudentWithCourses(studentId);
        Course course = findCourse(courseId);
        if (!studentRepository.existsByIdAndCoursesId(studentId, courseId)) {
            throw new BusinessException(ErrorCode.STUDENT_NOT_ENROLLED, course.getTitle());
        }
        student.removeCourse(course);
    }

    private Student findStudent(Long id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> new NotFoundException(ErrorCode.STUDENT_NOT_FOUND, id));
    }

    private Student findStudentWithCourses(Long id) {
        return studentRepository.findByIdWithCourses(id)
                .orElseThrow(() -> new NotFoundException(ErrorCode.STUDENT_NOT_FOUND, id));
    }

    private Course findCourse(Long id) {
        return courseRepository.findById(id)
                .orElseThrow(() -> new NotFoundException(ErrorCode.COURSE_NOT_FOUND, id));
    }
}
