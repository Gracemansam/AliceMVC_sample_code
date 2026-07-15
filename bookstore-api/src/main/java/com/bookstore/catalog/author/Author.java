package com.bookstore.catalog.author;

import com.bookstore.common.BaseEntity;
import io.github.graceman.alicemvc.annotation.SearchField;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "authors")
public class Author extends BaseEntity {

    @SearchField(operator = SearchField.Operator.LIKE)
    @Column(nullable = false)
    private String fullName;

    @Column(length = 2000)
    private String bio;

    @Column(unique = true)
    private String slug;

    private boolean deleted = false;

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getBio() { return bio; }
    public void setBio(String bio) { this.bio = bio; }
    public String getSlug() { return slug; }
    public void setSlug(String slug) { this.slug = slug; }
    public boolean isDeleted() { return deleted; }
    public void setDeleted(boolean deleted) { this.deleted = deleted; }
}
