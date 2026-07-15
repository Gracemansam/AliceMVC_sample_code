package com.bookstore.catalog.author;

import com.bookstore.catalog.author.dto.AuthorDtos.AuthorResponse;
import com.bookstore.catalog.author.dto.AuthorDtos.CreateAuthorRequest;
import com.bookstore.catalog.author.dto.AuthorDtos.UpdateAuthorRequest;
import com.bookstore.catalog.book.BookRepository;
import com.bookstore.catalog.book.dto.BookDtos.BookResponse;
import io.github.graceman.alicemvc.annotation.AlicePermission;
import io.github.graceman.alicemvc.controller.AliceController;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@RequestMapping("/api/v1/authors")
@AlicePermission(
        create        = {"LIBRARIAN", "ADMIN"},
        update        = {"LIBRARIAN", "ADMIN"},
        partialUpdate = {"LIBRARIAN", "ADMIN"},
        delete        = {"ADMIN"}
)
public class AuthorController
        extends AliceController<Author, Long, AuthorResponse, CreateAuthorRequest, UpdateAuthorRequest> {

    private final BookRepository bookRepository;

    public AuthorController(AuthorService service, BookRepository bookRepository) {
        super(service);
        this.bookRepository = bookRepository;
    }


    @GetMapping("/{id}/books")
    public ResponseEntity<List<BookResponse>> booksByAuthor(@PathVariable("id") Long id) {
        List<BookResponse> books = bookRepository.findByAuthorId(id).stream()
                .map(b -> new BookResponse(
                        b.getId(), b.getTitle(), b.getIsbn(), b.getPrice(), b.getStock(),
                        b.getPublishedOn(),
                        b.getAuthor() != null ? b.getAuthor().getFullName() : null,
                        b.getCategory() != null ? b.getCategory().getName() : null))
                .toList();
        return ResponseEntity.ok(books);
    }
}
