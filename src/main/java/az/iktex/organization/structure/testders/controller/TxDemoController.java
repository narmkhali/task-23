package az.iktex.organization.structure.testders.controller;

import az.iktex.organization.structure.testders.service.EnrollmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "TxDemo", description = "Propagation nümunəsi")
@RestController
@RequestMapping("/api/tx-demo")
@RequiredArgsConstructor
public class TxDemoController {

    private final EnrollmentService enrollmentService;

    // Burada tranzaksiya yoxdur, ona görə MANDATORY həmişə IllegalTransactionStateException atır
    @Operation(summary = "MANDATORY metodunu tranzaksiyasız çağır",
            description = "Həmişə 409 (ERR-1009): bu əməliyyat yalnız mövcud tranzaksiya daxilində çağırıla bilər")
    @PostMapping("/reserve-seat/{courseId}")
    public void reserveSeat(@PathVariable Long courseId) {
        enrollmentService.reserveSeat(courseId);
    }
}
