package com.bookstore.catalog.category;

import io.github.graceman.alicemvc.exception.BusinessException;
import io.github.graceman.alicemvc.hook.HookContext;
import io.github.graceman.alicemvc.service.SimpleAliceService;
import org.springframework.stereotype.Service;

/**
 * SimpleAliceService = entity-as-DTO service. You still get every hook.
 */
@Service
public class CategoryService extends SimpleAliceService<Category, Long> {

    private final CategoryRepository repository;

    public CategoryService(CategoryRepository repository) {
        super(repository);
        this.repository = repository;
    }

    /** Business rule: category names are unique (case-insensitive). */
    @Override
    protected void beforeCreate(HookContext<Category, Long> context) {
        String name = context.getEntity().getName();
        if (name != null && repository.existsByNameIgnoreCase(name)) {
            throw new BusinessException("Category '" + name + "' already exists");
        }
    }

    /**
     * In entity-as-DTO mode the framework loads the managed entity and (by
     * design) does not auto-copy the request body. Override applyUpdate to
     * map the editable fields — this makes PUT/PATCH work cleanly.
     */
    @Override
    protected void applyUpdate(Category request, Category entity) {
        entity.setName(request.getName());
        entity.setDescription(request.getDescription());
    }
}
