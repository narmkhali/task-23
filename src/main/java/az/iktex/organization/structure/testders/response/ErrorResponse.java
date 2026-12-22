package az.iktex.organization.structure.testders.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;
import java.util.Map;

public record ErrorResponse(

        @Schema(description = "HTTP status", example = "404")
        int status,

        @Schema(description = "Xəta kodu, dildən asılı deyil", example = "ERR-2000")
        String code,

        @Schema(description = "Seçilmiş dildə mesaj", example = "Tələbə tapılmadı: 99999")
        String message,

        @Schema(description = "Sahə üzrə xətalar, yalnız validasiyada dolu olur", example = "{}")
        Map<String, String> errors,

        @Schema(description = "X-Trace-Id header-i ilə eynidir", example = "test-12345")
        String traceId,

        @Schema(description = "Xətanın vaxtı", example = "2026-11-03T09:58:08.290767")
        LocalDateTime timestamp
) {
}
