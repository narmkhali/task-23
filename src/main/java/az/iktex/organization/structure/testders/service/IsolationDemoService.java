package az.iktex.organization.structure.testders.service;

import az.iktex.organization.structure.testders.entity.Course;
import az.iktex.organization.structure.testders.entity.Employee;
import az.iktex.organization.structure.testders.entity.Student;
import az.iktex.organization.structure.testders.enums.ErrorCode;
import az.iktex.organization.structure.testders.exception.AlreadyExistsException;
import az.iktex.organization.structure.testders.exception.BusinessException;
import az.iktex.organization.structure.testders.exception.NotFoundException;
import az.iktex.organization.structure.testders.mapper.EmployeeMapper;
import az.iktex.organization.structure.testders.mapper.StudentMapper;
import az.iktex.organization.structure.testders.repository.CourseRepository;
import az.iktex.organization.structure.testders.repository.EmployeeRepository;
import az.iktex.organization.structure.testders.repository.StudentRepository;
import az.iktex.organization.structure.testders.response.EmployeeResponse;
import az.iktex.organization.structure.testders.response.SalaryReportResponse;
import az.iktex.organization.structure.testders.response.StudentResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

// Annotasiyada isolation sabit yazılır, ona görə hər səviyyə üçün ayrıca metod var
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class IsolationDemoService {

    private final EmployeeRepository employeeRepository;
    private final CourseRepository courseRepository;
    private final StudentRepository studentRepository;
    private final EmployeeMapper employeeMapper;
    private final StudentMapper studentMapper;

    // ---------- D1: non-repeatable read ----------

    @Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.READ_COMMITTED, readOnly = true)
    public SalaryReportResponse salaryReportReadCommitted(Long departmentId, long delayMs) {
        return salaryReport(departmentId, delayMs, Isolation.READ_COMMITTED);
    }

    @Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ, readOnly = true)
    public SalaryReportResponse salaryReportRepeatableRead(Long departmentId, long delayMs) {
        return salaryReport(departmentId, delayMs, Isolation.REPEATABLE_READ);
    }

    // ---------- D2: lost update ----------

    @Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.READ_COMMITTED)
    public EmployeeResponse raiseReadCommitted(Long employeeId, BigDecimal amount, long delayMs) {
        return raise(employeeId, amount, delayMs);
    }

    @Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
    public EmployeeResponse raiseRepeatableRead(Long employeeId, BigDecimal amount, long delayMs) {
        return raise(employeeId, amount, delayMs);
    }

    // ---------- D3: write skew ----------

    @Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
    public StudentResponse enrollRepeatableRead(Long courseId, Long studentId, long delayMs) {
        return enroll(courseId, studentId, delayMs);
    }

    @Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.SERIALIZABLE)
    public StudentResponse enrollSerializable(Long courseId, Long studentId, long delayMs) {
        return enroll(courseId, studentId, delayMs);
    }

    // Entity yox, avg sorğusu: entity ikinci dəfə first-level cache-dən gələrdi və fərq görünməzdi
    private SalaryReportResponse salaryReport(Long departmentId, long delayMs, Isolation isolation) {
        Double firstAvg = employeeRepository.findAverageSalary(departmentId);
        pause(delayMs);
        Double secondAvg = employeeRepository.findAverageSalary(departmentId);
        return new SalaryReportResponse(firstAvg, secondAvg, isolation.name());
    }

    private EmployeeResponse raise(Long employeeId, BigDecimal amount, long delayMs) {
        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new NotFoundException(ErrorCode.EMPLOYEE_NOT_FOUND, employeeId));
        pause(delayMs);
        // maaş gözləmədən əvvəl oxunub, bu vaxt başqa tranzaksiya onu dəyişibsə, xəbərimiz yoxdur
        employee.setSalary(employee.getSalary().add(amount));
        return employeeMapper.toResponse(employee);
    }

    private StudentResponse enroll(Long courseId, Long studentId, long delayMs) {
        Student student = studentRepository.findByIdWithCourses(studentId)
                .orElseThrow(() -> new NotFoundException(ErrorCode.STUDENT_NOT_FOUND, studentId));
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new NotFoundException(ErrorCode.COURSE_NOT_FOUND, courseId));
        if (studentRepository.existsByIdAndCoursesId(studentId, courseId)) {
            throw new AlreadyExistsException(ErrorCode.STUDENT_ALREADY_ENROLLED, course.getTitle());
        }
        long count = studentRepository.countByCoursesId(courseId);
        pause(delayMs);
        if (count >= course.getCapacity()) {
            throw new BusinessException(ErrorCode.COURSE_FULL, course.getTitle());
        }
        student.addCourse(course);
        return studentMapper.toDetailResponse(student);
    }

    private void pause(long delayMs) {
        try {
            Thread.sleep(delayMs);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new BusinessException(ErrorCode.INTERNAL_ERROR);
        }
    }
}
