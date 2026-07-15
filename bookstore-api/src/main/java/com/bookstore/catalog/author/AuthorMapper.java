package com.bookstore.catalog.author;

import com.bookstore.catalog.author.dto.AuthorDtos.AuthorResponse;
import com.bookstore.catalog.author.dto.AuthorDtos.CreateAuthorRequest;
import com.bookstore.catalog.author.dto.AuthorDtos.UpdateAuthorRequest;
import com.bookstore.catalog.book.BookRepository;
import io.github.graceman.alicemvc.mapper.EntityMapper;
import org.springframework.stereotype.Component;


@Component
public class AuthorMapper
        implements EntityMapper<Author, AuthorResponse, CreateAuthorRequest, UpdateAuthorRequest> {

    private final BookRepository bookRepository;

    public AuthorMapper(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    @Override
    public AuthorResponse toResponse(Author a) {
        long count = bookRepository.countByAuthorId(a.getId());
        return new AuthorResponse(a.getId(), a.getFullName(), a.getBio(), a.getSlug(), count);
    }

    @Override
    public Author fromCreateRequest(CreateAuthorRequest req) {
        Author a = new Author();
        a.setFullName(req.fullName());
        a.setBio(req.bio());
        return a;
    }


    @Override
    public void applyUpdate(UpdateAuthorRequest req, Author entity) {
        entity.setFullName(req.fullName());
        entity.setBio(req.bio());
    }


    @Override
    public void applyPartialUpdate(UpdateAuthorRequest req, Author entity) {
        if (req.fullName() != null) entity.setFullName(req.fullName());
        if (req.bio() != null) entity.setBio(req.bio());
    }
}
