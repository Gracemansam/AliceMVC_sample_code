package com.bookstore.catalog.book.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;

public class BookDtos {

    public record CreateBookRequest(
            @NotBlank String title,
            String isbn,                                  // optional — auto-generated if blank
            @NotNull @Positive BigDecimal price,
            @PositiveOrZero int stock,
            LocalDate publishedOn,
            @NotNull Long authorId,
            @NotNull Long categoryId) { }

    public record UpdateBookRequest(
            String title,
            String isbn,
            BigDecimal price,
            Integer stock,
            LocalDate publishedOn,
            Long authorId,
            Long categoryId) { }

    /** Flattened response — relations exposed as names, not nested entities. */
    public record BookResponse(
            Long id,
            String title,
            String isbn,
            BigDecimal price,
            int stock,
            LocalDate publishedOn,
            String authorName,
            String categoryName) { }
}
