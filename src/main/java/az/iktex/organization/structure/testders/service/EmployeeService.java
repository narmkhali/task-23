package az.iktex.organization.structure.testders.service;

import az.iktex.organization.structure.testders.entity.Department;
import az.iktex.organization.structure.testders.entity.Employee;
import az.iktex.organization.structure.testders.enums.AuditStatus;
import az.iktex.organization.structure.testders.enums.ErrorCode;
import az.iktex.organization.structure.testders.exception.AlreadyExistsException;
import az.iktex.organization.structure.testders.exception.InvalidRequestException;
import az.iktex.organization.structure.testders.exception.NotFoundException;
import az.iktex.organization.structure.testders.mapper.EmployeeMapper;
import az.iktex.organization.structure.testders.repository.DepartmentRepository;
import az.iktex.organization.structure.testders.repository.EmployeeRepository;
import az.iktex.organization.structure.testders.request.EmployeeRequest;
import az.iktex.organization.structure.testders.request.TransferRequest;
import az.iktex.organization.structure.testders.response.EmployeeResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final DepartmentRepository departmentRepository;
    private final EmployeeMapper employeeMapper;
    private final SalaryService salaryService;
    private final AuditLogService auditLogService;

    @Transactional(propagation = Propagation.REQUIRED)
    public EmployeeResponse create(EmployeeRequest request) {
        Department department = findDepartment(request.departmentId());
        if (employeeRepository.existsByNameAndSurnameAndDepartmentId(
                request.name(), request.surname(), department.getId())) {
            throw new AlreadyExistsException(ErrorCode.EMPLOYEE_ALREADY_EXISTS, request.name(), request.surname());
        }
        Employee employee = employeeMapper.toEntity(request);
        employee.setDepartment(department);
        return employeeMapper.toResponse(employeeRepository.save(employee));
    }

    public EmployeeResponse getById(Long id) {
        return employeeMapper.toResponse(findEmployee(id));
    }

    public List<EmployeeResponse> getAllByDepartment(Long departmentId) {
        checkDepartmentExists(departmentId);
        return employeeMapper.toResponseList(employeeRepository.findAllByDepartmentId(departmentId));
    }

    public List<EmployeeResponse> getAllBySalaryRange(BigDecimal min, BigDecimal max) {
        if (min.compareTo(max) > 0) {
            throw new InvalidRequestException(ErrorCode.EMPLOYEE_SALARY_RANGE, min, max);
        }
        return employeeMapper.toResponseList(employeeRepository.findAllBySalaryBetween(min, max));
    }

    public BigDecimal getAverageSalary(Long departmentId) {
        checkDepartmentExists(departmentId);
        Double average = employeeRepository.findAverageSalary(departmentId);
        // işçi yoxdursa avg null qaytarır
        return average == null
                ? BigDecimal.ZERO
                : BigDecimal.valueOf(average).setScale(2, RoundingMode.HALF_UP);
    }

    @Transactional(propagation = Propagation.REQUIRED)
    public EmployeeResponse update(Long id, EmployeeRequest request) {
        Employee employee = findEmployee(id);
        Department department = findDepartment(request.departmentId());
        if (employeeRepository.existsByNameAndSurnameAndDepartmentIdAndIdNot(
                request.name(), request.surname(), department.getId(), id)) {
            throw new AlreadyExistsException(ErrorCode.EMPLOYEE_ALREADY_EXISTS, request.name(), request.surname());
        }
        employeeMapper.updateEntity(request, employee);
        // removeEmployee() çağırmırıq, orphanRemoval işçini köhnə departamentdən çıxaranda silərdi
        employee.setDepartment(department);
        return employeeMapper.toResponse(employee);
    }

    @Transactional(propagation = Propagation.REQUIRED)
    public void delete(Long id) {
        employeeRepository.delete(findEmployee(id));
    }

    @Transactional(propagation = Propagation.REQUIRED)
    public EmployeeResponse transfer(Long id, TransferRequest request) {
        Employee employee;
        try {
            employee = findEmployee(id);
            Department department = findDepartment(request.departmentId());
            if (employeeRepository.existsByNameAndSurnameAndDepartmentIdAndIdNot(
                    employee.getName(), employee.getSurname(), department.getId(), id)) {
                throw new AlreadyExistsException(ErrorCode.EMPLOYEE_ALREADY_EXISTS, employee.getName(), employee.getSurname());
            }
            employee.setDepartment(department);
            salaryService.raise(employee, request.raisePercent());
            // UPDATE burada getsin ki, bazadan xəta gəlsə, audit-ə FAILED yazılsın
            employeeRepository.flush();
        } catch (RuntimeException e) {
            auditLogService.log("SALARY_RAISE", "Employee", id, AuditStatus.FAILED, e.getMessage());
            throw e;
        }
        auditLogService.log("SALARY_RAISE", "Employee", id, AuditStatus.SUCCESS,
                "Yeni departament: " + request.departmentId() + ", yeni maaş: " + employee.getSalary());
        return employeeMapper.toResponse(employee);
    }

    private Employee findEmployee(Long id) {
        return employeeRepository.findByIdWithDepartment(id)
                .orElseThrow(() -> new NotFoundException(ErrorCode.EMPLOYEE_NOT_FOUND, id));
    }

    private Department findDepartment(Long id) {
        return departmentRepository.findById(id)
                .orElseThrow(() -> new NotFoundException(ErrorCode.DEPARTMENT_NOT_FOUND, id));
    }

    private void checkDepartmentExists(Long id) {
        if (!departmentRepository.existsById(id)) {
            throw new NotFoundException(ErrorCode.DEPARTMENT_NOT_FOUND, id);
        }
    }
}
