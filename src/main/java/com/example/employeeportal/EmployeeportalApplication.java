
package com.example.employeeportal;

import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@ComponentScan(basePackages = "com.example")
@EnableJpaRepositories(basePackages = "com.example.repository")
@EntityScan(basePackages = "com.example.entity")
@EnableScheduling
public class EmployeeportalApplication {

    public static void main(String[] args) {
        configureRenderDatabaseUrl();
        SpringApplication.run(EmployeeportalApplication.class, args);
    }

    /**
     * Converts a cloud-style DATABASE_URL (e.g. Render's postgres://user:pass@host:port/db)
     * into Spring Boot JDBC properties when DB_URL is not explicitly set.
     */
    private static void configureRenderDatabaseUrl() {
        String existingDbUrl = System.getenv("DB_URL");
        String databaseUrl = System.getenv("DATABASE_URL");
        if ((existingDbUrl != null && !existingDbUrl.isBlank())
                || databaseUrl == null || databaseUrl.isBlank()
                || databaseUrl.startsWith("jdbc:")) {
            return;
        }

        URI uri = URI.create(databaseUrl);
        String scheme = uri.getScheme();
        if ("postgres".equalsIgnoreCase(scheme) || "postgresql".equalsIgnoreCase(scheme)) {
            String host = uri.getHost();
            int port = uri.getPort();
            String portPart = port > 0 ? ":" + port : "";
            String query = uri.getRawQuery() != null ? "?" + uri.getRawQuery() : "";
            String jdbcUrl = "jdbc:postgresql://" + host + portPart + uri.getRawPath() + query;

            System.setProperty("DB_URL", jdbcUrl);
            System.setProperty("DB_DRIVER", "org.postgresql.Driver");
        } else if ("mysql".equalsIgnoreCase(scheme)) {
            String host = uri.getHost();
            int port = uri.getPort();
            String portPart = port > 0 ? ":" + port : "";
            String query = uri.getRawQuery() != null ? "?" + uri.getRawQuery() : "";
            String jdbcUrl = "jdbc:mysql://" + host + portPart + uri.getRawPath() + query;

            System.setProperty("DB_URL", jdbcUrl);
            System.setProperty("DB_DRIVER", "com.mysql.cj.jdbc.Driver");
        }

        String userInfo = uri.getRawUserInfo();
        if (userInfo != null && !userInfo.isEmpty()) {
            String[] parts = userInfo.split(":", 2);
            System.setProperty("DB_USERNAME", URLDecoder.decode(parts[0], StandardCharsets.UTF_8));
            if (parts.length > 1) {
                System.setProperty("DB_PASSWORD", URLDecoder.decode(parts[1], StandardCharsets.UTF_8));
            }
        }
    }
}
