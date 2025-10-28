package com.example.lhubackend.config;

// import org.flywaydb.core.Flyway;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;

import javax.sql.DataSource;

/**
 * 獨立的 Flyway 配置，避免與 JPA 產生循環依賴
 * 暫時禁用 - 需要 Flyway 依賴
 */
// @Configuration
// @ConditionalOnProperty(value = "spring.flyway.enabled", havingValue = "true", matchIfMissing = false)
public class FlywayConfig {

    @Value("${spring.flyway.baseline-version:1}")
    private String baselineVersion;

    /*
    @Bean(initMethod = "migrate")
    @Order(1) // 確保在 JPA 之前執行
    public Flyway flyway(DataSource dataSource) {
        return Flyway.configure()
                .dataSource(dataSource)
                .locations("classpath:db/migration")
                .baselineOnMigrate(true)
                .baselineVersion(baselineVersion)
                .encoding("UTF-8")
                .validateOnMigrate(true)
                .load();
    }
    */
}
