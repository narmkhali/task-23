package az.iktex.organization.structure.testders.service;

import az.iktex.organization.structure.testders.entity.Employee;
import az.iktex.organization.structure.testders.enums.ErrorCode;
import az.iktex.organization.structure.testders.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SalaryService {

    private static final BigDecimal MAX_SALARY = new BigDecimal("10000");
    private static final BigDecimal HUNDRED = new BigDecimal("100");

    // REQUIRED: transfer-in tranzaksiyasına qoşulur, burada xəta olsa, departament dəyişikliyi də geri qayıdır.
    // Ayrı bean-dədir, çünki this.raise(...) proxy-dən keçmir və propagation işləmir
    @Transactional(propagation = Propagation.REQUIRED)
    public void raise(Employee employee, BigDecimal percent) {
        BigDecimal newSalary = employee.getSalary()
                .multiply(HUNDRED.add(percent))
                .divide(HUNDRED, 2, RoundingMode.HALF_UP);
        if (newSalary.compareTo(MAX_SALARY) > 0) {
            throw new BusinessException(ErrorCode.EMPLOYEE_SALARY_LIMIT, newSalary);
        }
        employee.setSalary(newSalary);
    }
}
