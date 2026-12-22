package az.iktex.organization.structure.testders.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.regex.Pattern;

public class AzPhoneNumberValidator implements ConstraintValidator<AzPhoneNumber, String> {

    private static final Pattern PHONE = Pattern.compile("^\\+994(50|51|55|70|77|99)\\d{7}$");

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        // boş dəyəri @NotBlank yoxlayır, burada yalnız format yoxlanır
        if (value == null || value.isBlank()) {
            return true;
        }
        return PHONE.matcher(value.replace(" ", "")).matches();
    }
}
