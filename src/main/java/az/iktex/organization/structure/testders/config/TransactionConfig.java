package az.iktex.organization.structure.testders.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.transaction.PlatformTransactionManager;

@Configuration
public class TransactionConfig {

    // JpaTransactionManager-də NESTED (savepoint) susmaya görə bağlıdır
    @Autowired
    public void allowNested(PlatformTransactionManager transactionManager) {
        if (transactionManager instanceof JpaTransactionManager jpaTransactionManager) {
            jpaTransactionManager.setNestedTransactionAllowed(true);
        }
    }
}
