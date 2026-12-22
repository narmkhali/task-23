package az.iktex.organization.structure.testders.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.web.servlet.LocaleResolver;

import java.util.Locale;
import java.util.Map;

// Dil əvvəlcə ?lang= parametrindən, sonra Accept-Language header-indən oxunur
public class LanguageLocaleResolver implements LocaleResolver {

    private static final String LANG_PARAM = "lang";
    private static final Locale DEFAULT_LOCALE = Locale.of("az");

    private static final Map<String, Locale> LOCALES = Map.of(
            "az", DEFAULT_LOCALE,
            "aze", DEFAULT_LOCALE,
            "en", Locale.ENGLISH,
            "eng", Locale.ENGLISH,
            "ru", Locale.of("ru"),
            "rus", Locale.of("ru")
    );

    @Override
    public Locale resolveLocale(HttpServletRequest request) {
        String language = request.getParameter(LANG_PARAM);
        if (language == null || language.isBlank()) {
            language = request.getHeader(HttpHeaders.ACCEPT_LANGUAGE);
        }
        return parse(language);
    }

    @Override
    public void setLocale(HttpServletRequest request, HttpServletResponse response, Locale locale) {
        throw new UnsupportedOperationException();
    }

    // Browser "en-US,en;q=0.9" formatında göndərir, siyahıdan tanıdığımız ilk dili götürürük
    private Locale parse(String value) {
        if (value == null) {
            return DEFAULT_LOCALE;
        }
        for (String part : value.split(",")) {
            String language = part.split(";")[0].split("-")[0].trim().toLowerCase(Locale.ROOT);
            Locale locale = LOCALES.get(language);
            if (locale != null) {
                return locale;
            }
        }
        return DEFAULT_LOCALE;
    }
}
