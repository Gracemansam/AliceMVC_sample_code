package com.bookstore.security;

/**
 * Application roles. These map directly to the authority strings checked by
 * AliceMVC's {@code @AlicePermission}. The JWT filter grants them as
 * {@code ROLE_ADMIN}, {@code ROLE_LIBRARIAN}, {@code ROLE_MEMBER} — and
 * AliceMVC's checker matches both "ADMIN" and "ROLE_ADMIN" forms.
 */
public enum Role {
    MEMBER,     // can browse catalog + borrow books
    LIBRARIAN,  // can manage catalog (categories, authors, books)
    ADMIN       // full access
}
