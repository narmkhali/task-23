package az.iktex.organization.structure.testders.controller;

import az.iktex.organization.structure.testders.enums.ErrorCode;
import az.iktex.organization.structure.testders.exception.InvalidRequestException;
import az.iktex.organization.structure.testders.response.EmployeeResponse;
import az.iktex.organization.structure.testders.response.SalaryReportResponse;
import az.iktex.organization.structure.testders.response.StudentResponse;
import az.iktex.organization.structure.testders.service.IsolationDemoService;
import az.iktex.organization.structure.testders.service.RetryService;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/isolation")
@RequiredArgsConstructor
public class IsolationDemoController {

    private final IsolationDemoService isolationDemoService;
    private final RetryService retryService;

    @GetMapping("/departments/{id}/salary-report")
    public SalaryReportResponse salaryReport(@PathVariable Long id,
                                             @RequestParam Isolation isolation,
                                             @RequestParam(defaultValue = "0") long delayMs) {
        return switch (isolation) {
            case READ_COMMITTED -> isolationDemoService.salaryReportReadCommitted(id, delayMs);
            case REPEATABLE_READ -> isolationDemoService.salaryReportRepeatableRead(id, delayMs);
            default -> throw unsupported(isolation);
        };
    }

    @PostMapping("/employees/{id}/raise")
    public EmployeeResponse raise(@PathVariable Long id,
                                  @RequestParam BigDecimal amount,
                                  @RequestParam Isolation isolation,
                                  @RequestParam(defaultValue = "0") long delayMs) {
        return switch (isolation) {
            case READ_COMMITTED -> isolationDemoService.raiseReadCommitted(id, amount, delayMs);
            case REPEATABLE_READ -> isolationDemoService.raiseRepeatableRead(id, amount, delayMs);
            default -> throw unsupported(isolation);
        };
    }

    // retry=true olanda 409 əvəzinə əməliyyat 3 dəfəyə qədər təkrarlanır
    @PostMapping("/courses/{courseId}/enroll/{studentId}")
    public StudentResponse enroll(@PathVariable Long courseId,
                                  @PathVariable Long studentId,
                                  @RequestParam Isolation isolation,
                                  @RequestParam(defaultValue = "0") long delayMs,
                                  @RequestParam(defaultValue = "false") boolean retry) {
        if (retry) {
            return retryService.execute(() -> enroll(courseId, studentId, isolation, delayMs));
        }
        return enroll(courseId, studentId, isolation, delayMs);
    }

    private StudentResponse enroll(Long courseId, Long studentId, Isolation isolation, long delayMs) {
        return switch (isolation) {
            case REPEATABLE_READ -> isolationDemoService.enrollRepeatableRead(courseId, studentId, delayMs);
            case SERIALIZABLE -> isolationDemoService.enrollSerializable(courseId, studentId, delayMs);
            default -> throw unsupported(isolation);
        };
    }

    private InvalidRequestException unsupported(Isolation isolation) {
        return new InvalidRequestException(ErrorCode.ISOLATION_NOT_SUPPORTED, isolation);
    }
}
