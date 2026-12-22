package az.iktex.organization.structure.testders.service;

import az.iktex.organization.structure.testders.exception.SerializationFailure;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.function.Supplier;

// Burada @Transactional yoxdur: hər cəhd action-un içində yeni tranzaksiya açmalıdır
@Slf4j
@Service
@RequiredArgsConstructor
public class RetryService {

    private static final int MAX_ATTEMPTS = 3;

    public <T> T execute(Supplier<T> action) {
        for (int attempt = 1; ; attempt++) {
            try {
                return action.get();
            } catch (RuntimeException e) {
                if (!SerializationFailure.matches(e) || attempt == MAX_ATTEMPTS) {
                    throw e;
                }
                log.warn("Paralel dəyişiklik, cəhd {} uğursuz oldu, təkrar edilir", attempt);
            }
        }
    }
}
