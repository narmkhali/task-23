package az.iktex.organization.structure.testders.enums;

import az.iktex.organization.structure.testders.exception.InvalidRequestException;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Arrays;

@Getter
@RequiredArgsConstructor
public enum Gender {
    MALE(1),
    FEMALE(2);

    private final Integer dbCode;

    public static Gender findByDbCode(Integer dbCode) {
        return Arrays.stream(values())
                .filter(gender -> gender.dbCode.equals(dbCode))
                .findFirst()
                .orElseThrow(() -> new InvalidRequestException(ErrorCode.GENDER_CODE_INVALID, dbCode));
    }
}
