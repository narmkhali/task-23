package az.iktex.organization.structure.testders.request;

import az.iktex.organization.structure.testders.enums.ValidationMessage;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record BulkEnrollRequest(
        @NotEmpty(message = ValidationMessage.Keys.REQUIRED)
        List<Long> courseIds
) {
}
