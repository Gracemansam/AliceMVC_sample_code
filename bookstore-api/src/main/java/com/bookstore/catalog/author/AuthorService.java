package com.bookstore.catalog.author;

import com.bookstore.catalog.author.dto.AuthorDtos.AuthorResponse;
import com.bookstore.catalog.author.dto.AuthorDtos.CreateAuthorRequest;
import com.bookstore.catalog.author.dto.AuthorDtos.UpdateAuthorRequest;
import io.github.graceman.alicemvc.hook.HookContext;
import io.github.graceman.alicemvc.service.AliceService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.Locale;
import java.util.Map;


@Service
public class AuthorService
        extends AliceService<Author, Long, AuthorResponse, CreateAuthorRequest, UpdateAuthorRequest> {

    private final AuthorRepository repository;

    public AuthorService(AuthorRepository repository, AuthorMapper mapper) {
        super(repository, mapper);
        this.repository = repository;
    }


    @Override
    protected void beforeCreate(HookContext<Author, Long> context) {
        Author author = context.getEntity();
        author.setSlug(uniqueSlug(slugify(author.getFullName())));
    }


    @Override
    protected void performDelete(Author entity, Long id) {
        entity.setDeleted(true);
        repository.save(entity);
    }


    @Override
    protected Specification<Author> getCustomSpecification(
            Map<String, String> filters, HttpServletRequest request) {
        return (root, query, cb) -> cb.isFalse(root.get("deleted"));
    }

    private String slugify(String input) {
        return input == null ? "author"
                : input.toLowerCase(Locale.ROOT).trim().replaceAll("[^a-z0-9]+", "-")
                       .replaceAll("(^-|-$)", "");
    }

    private String uniqueSlug(String base) {
        String slug = base;
        int suffix = 2;
        while (repository.existsBySlug(slug)) {
            slug = base + "-" + suffix++;
        }
        return slug;
    }
}
