package com.bookstore.catalog.category;

import io.github.graceman.alicemvc.annotation.AlicePermission;
import io.github.graceman.alicemvc.controller.SimpleAliceController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Full CRUD in ~6 lines. Reads are open to any authenticated user; writes
 * require LIBRARIAN or ADMIN. AliceMVC matches "LIBRARIAN" against the
 * granted authority "ROLE_LIBRARIAN" automatically.
 *
 * <p>Generated endpoints:
 * GET /api/v1/categories, GET /{id}, POST /, PUT /{id}, PATCH /{id}, DELETE /{id}</p>
 */
@RestController
@RequestMapping("/api/v1/categories")
@AlicePermission(
        create        = {"LIBRARIAN", "ADMIN"},
        update        = {"LIBRARIAN", "ADMIN"},
        partialUpdate = {"LIBRARIAN", "ADMIN"},
        delete        = {"ADMIN"}
)
public class CategoryController extends SimpleAliceController<Category, Long> {
    public CategoryController(CategoryService service) {
        super(service);
    }
}
