package az.iktex.organization.structure.testders.response;

import java.util.List;
import java.util.Map;

public record BulkEnrollResponse(
        List<Long> enrolledCourseIds,
        Map<Long, String> skippedCourses
) {
}
