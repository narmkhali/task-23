package az.iktex.organization.structure.testders.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.LocaleResolver;

@Configuration
public class LocaleConfig {

    // Spring bu bean-i adına görə axtarır, ona görə metodun adı dəyişməməlidir
    @Bean
    public LocaleResolver localeResolver() {
        return new LanguageLocaleResolver();
    }
}
