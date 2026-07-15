package com.bookstore.catalog.category;

import com.bookstore.common.BaseEntity;
import io.github.graceman.alicemvc.annotation.SearchField;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;

/**
 * Entity-as-DTO mode: the entity IS the request and response body.
 * No DTOs, no mapper. {@code @SearchField} makes name filterable:
 * {@code GET /api/v1/categories?name=fic}
 */
@Entity
@Table(name = "categories")
public class Category extends BaseEntity {

    @SearchField(operator = SearchField.Operator.LIKE)
    @NotBlank
    @Column(nullable = false, unique = true)
    private String name;

    private String description;

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}
