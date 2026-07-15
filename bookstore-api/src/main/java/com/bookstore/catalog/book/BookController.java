package com.bookstore.catalog.book;

import com.bookstore.catalog.book.dto.BookDtos.BookResponse;
import com.bookstore.catalog.book.dto.BookDtos.CreateBookRequest;
import com.bookstore.catalog.book.dto.BookDtos.UpdateBookRequest;
import io.github.graceman.alicemvc.annotation.AlicePermission;
import io.github.graceman.alicemvc.controller.AliceController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequestMapping("/api/v1/books")
@AlicePermission(
        create        = {"LIBRARIAN", "ADMIN"},
        update        = {"LIBRARIAN", "ADMIN"},
        partialUpdate = {"LIBRARIAN", "ADMIN"},
        delete        = {"ADMIN"}
)
public class BookController
        extends AliceController<Book, Long, BookResponse, CreateBookRequest, UpdateBookRequest> {

    public BookController(BookService service) {
        super(service);
    }

    @Override protected int getDefaultPageSize() { return 10; }
    @Override protected int getMaxPageSize() { return 50; }
    @Override protected String getDefaultSortField() { return "title"; }
    @Override protected String getDefaultSortDirection() { return "asc"; }
}
