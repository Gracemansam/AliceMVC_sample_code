package com.bookstore.config;

import com.bookstore.catalog.author.Author;
import com.bookstore.catalog.author.AuthorRepository;
import com.bookstore.catalog.book.Book;
import com.bookstore.catalog.book.BookRepository;
import com.bookstore.catalog.category.Category;
import com.bookstore.catalog.category.CategoryRepository;
import com.bookstore.security.Role;
import com.bookstore.security.User;
import com.bookstore.security.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Set;

/** Seeds demo users and a small catalog so the API is usable on first run. */
@Component
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final UserRepository users;
    private final CategoryRepository categories;
    private final AuthorRepository authors;
    private final BookRepository books;
    private final PasswordEncoder encoder;

    public DataSeeder(UserRepository users, CategoryRepository categories,
                      AuthorRepository authors, BookRepository books, PasswordEncoder encoder) {
        this.users = users;
        this.categories = categories;
        this.authors = authors;
        this.books = books;
        this.encoder = encoder;
    }

    @Override
    public void run(String... args) {
        if (users.count() > 0) return;
        // --- Users (password is the same as the username for the demo) ---
        users.save(new User("admin", encoder.encode("admin"), Set.of(Role.ADMIN)));
        users.save(new User("librarian", encoder.encode("librarian"), Set.of(Role.LIBRARIAN)));
        users.save(new User("member", encoder.encode("member"), Set.of(Role.MEMBER)));

        // --- Catalog ---
        Category fiction = categories.save(category("Fiction", "Novels and short stories"));
        Category tech = categories.save(category("Technology", "Software and engineering"));

        Author okorafor = authors.save(author("Nnedi Okorafor", "nnedi-okorafor",
                "Nigerian-American author of science fiction and fantasy."));
        Author bloch = authors.save(author("Joshua Bloch", "joshua-bloch",
                "Author of Effective Java."));

        books.save(book("Who Fears Death", "978-0756406691",
                new BigDecimal("18.99"), 5, LocalDate.of(2010, 6, 1), okorafor, fiction));
        books.save(book("Binti", "978-0765385253",
                new BigDecimal("12.50"), 3, LocalDate.of(2015, 9, 22), okorafor, fiction));
        books.save(book("Effective Java", "978-0134685991",
                new BigDecimal("45.00"), 8, LocalDate.of(2018, 1, 6), bloch, tech));

        log.info("Seeded: {} users, {} categories, {} authors, {} books",
                users.count(), categories.count(), authors.count(), books.count());
        log.info("Login as admin/admin, librarian/librarian, or member/member");
    }

    private Category category(String name, String desc) {
        Category c = new Category();
        c.setName(name);
        c.setDescription(desc);
        return c;
    }

    private Author author(String name, String slug, String bio) {
        Author a = new Author();
        a.setFullName(name);
        a.setSlug(slug);
        a.setBio(bio);
        return a;
    }

    private Book book(String title, String isbn, BigDecimal price, int stock,
                      LocalDate published, Author author, Category category) {
        Book b = new Book();
        b.setTitle(title);
        b.setIsbn(isbn);
        b.setPrice(price);
        b.setStock(stock);
        b.setPublishedOn(published);
        b.setAuthor(author);
        b.setCategory(category);
        return b;
    }
}
