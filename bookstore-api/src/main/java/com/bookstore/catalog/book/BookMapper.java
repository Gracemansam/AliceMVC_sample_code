package com.bookstore.catalog.book;

import com.bookstore.catalog.author.Author;
import com.bookstore.catalog.author.AuthorRepository;
import com.bookstore.catalog.book.dto.BookDtos.BookResponse;
import com.bookstore.catalog.book.dto.BookDtos.CreateBookRequest;
import com.bookstore.catalog.book.dto.BookDtos.UpdateBookRequest;
import com.bookstore.catalog.category.Category;
import com.bookstore.catalog.category.CategoryRepository;
import io.github.graceman.alicemvc.exception.ResourceNotFoundException;
import io.github.graceman.alicemvc.mapper.EntityMapper;
import org.springframework.stereotype.Component;

@Component
public class BookMapper
        implements EntityMapper<Book, BookResponse, CreateBookRequest, UpdateBookRequest> {

    private final AuthorRepository authorRepository;
    private final CategoryRepository categoryRepository;

    public BookMapper(AuthorRepository authorRepository, CategoryRepository categoryRepository) {
        this.authorRepository = authorRepository;
        this.categoryRepository = categoryRepository;
    }

    @Override
    public BookResponse toResponse(Book b) {
        return new BookResponse(
                b.getId(), b.getTitle(), b.getIsbn(), b.getPrice(), b.getStock(),
                b.getPublishedOn(),
                b.getAuthor() != null ? b.getAuthor().getFullName() : null,
                b.getCategory() != null ? b.getCategory().getName() : null);
    }

    @Override
    public Book fromCreateRequest(CreateBookRequest req) {
        Book b = new Book();
        b.setTitle(req.title());
        b.setIsbn(req.isbn());
        b.setPrice(req.price());
        b.setStock(req.stock());
        b.setPublishedOn(req.publishedOn());
        b.setAuthor(loadAuthor(req.authorId()));
        b.setCategory(loadCategory(req.categoryId()));
        return b;
    }

    @Override
    public void applyUpdate(UpdateBookRequest req, Book b) {
        b.setTitle(req.title());
        b.setIsbn(req.isbn());
        b.setPrice(req.price());
        b.setStock(req.stock() != null ? req.stock() : 0);
        b.setPublishedOn(req.publishedOn());
        if (req.authorId() != null) b.setAuthor(loadAuthor(req.authorId()));
        if (req.categoryId() != null) b.setCategory(loadCategory(req.categoryId()));
    }

    @Override
    public void applyPartialUpdate(UpdateBookRequest req, Book b) {
        if (req.title() != null) b.setTitle(req.title());
        if (req.isbn() != null) b.setIsbn(req.isbn());
        if (req.price() != null) b.setPrice(req.price());
        if (req.stock() != null) b.setStock(req.stock());
        if (req.publishedOn() != null) b.setPublishedOn(req.publishedOn());
        if (req.authorId() != null) b.setAuthor(loadAuthor(req.authorId()));
        if (req.categoryId() != null) b.setCategory(loadCategory(req.categoryId()));
    }

    private Author loadAuthor(Long id) {
        return authorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Author", id));
    }

    private Category loadCategory(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category", id));
    }
}
