package az.iktex.organization.structure.testders.exception;

import org.springframework.dao.ConcurrencyFailureException;

import java.sql.SQLException;
import java.util.Set;

public final class SerializationFailure {

    // 40001 - serialization failure, 40P01 - deadlock
    private static final Set<String> SQL_STATES = Set.of("40001", "40P01");

    private SerializationFailure() {
    }

    // SERIALIZABLE xətası bəzən COMMIT-də gəlir və Spring onu ConcurrencyFailureException-a çevirmir,
    // ona görə SQLState də yoxlanılır
    public static boolean matches(Throwable e) {
        for (Throwable cause = e; cause != null; cause = cause.getCause()) {
            if (cause instanceof ConcurrencyFailureException) {
                return true;
            }
            if (cause instanceof SQLException sqlException && SQL_STATES.contains(sqlException.getSQLState())) {
                return true;
            }
        }
        return false;
    }
}
