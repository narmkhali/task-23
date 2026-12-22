package az.iktex.organization.structure.testders.controller;

import az.iktex.organization.structure.testders.service.EnrollmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/tx-demo")
@RequiredArgsConstructor
public class TxDemoController {

    private final EnrollmentService enrollmentService;

    // Burada tranzaksiya yoxdur, ona görə MANDATORY həmişə IllegalTransactionStateException atır
    @PostMapping("/reserve-seat/{courseId}")
    public void reserveSeat(@PathVariable Long courseId) {
        enrollmentService.reserveSeat(courseId);
    }
}
