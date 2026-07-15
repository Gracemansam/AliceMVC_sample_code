package com.bookstore;

import io.github.graceman.alicemvc.annotation.EnableAliceMVC;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/**
 * Bookstore API — a production-style showcase for AliceMVC.
 *
 * <p>{@code @EnableAliceMVC} activates the framework's auto-configuration:
 * the default response envelope, the global exception handler, and the
 * hook/event machinery. {@code @EnableJpaAuditing} powers createdAt/updatedAt
 * on {@link com.bookstore.common.BaseEntity}.</p>
 */
@SpringBootApplication
@EnableAliceMVC
@EnableJpaAuditing
public class BookstoreApplication {
    public static void main(String[] args) {
        SpringApplication.run(BookstoreApplication.class, args);
    }
}
