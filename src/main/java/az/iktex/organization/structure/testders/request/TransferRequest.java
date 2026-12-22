package az.iktex.organization.structure.testders.request;

import az.iktex.organization.structure.testders.enums.ValidationMessage;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;

public record TransferRequest(
        @NotNull(message = ValidationMessage.Keys.REQUIRED)
        Long departmentId,

        @NotNull(message = ValidationMessage.Keys.REQUIRED)
        @PositiveOrZero(message = ValidationMessage.Keys.NOT_NEGATIVE)
        BigDecimal raisePercent
) {
}
