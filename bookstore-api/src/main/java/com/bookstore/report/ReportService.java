package com.bookstore.report;

import com.bookstore.catalog.author.AuthorRepository;
import com.bookstore.catalog.book.Book;
import com.bookstore.catalog.book.BookRepository;
import com.bookstore.catalog.category.CategoryRepository;
import com.bookstore.loan.LoanRepository;
import com.bookstore.order.OrderRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

/**
 * A PLAIN Spring Boot service — nothing from AliceMVC here.
 *
 * <p>This proves the two styles coexist: AliceMVC handles the CRUD resources,
 * while bespoke read-models / aggregations are written the ordinary way. It
 * simply reuses the same repositories the Alice services use.</p>
 */
@Service
public class ReportService {

    private final BookRepository books;
    private final AuthorRepository authors;
    private final CategoryRepository categories;
    private final LoanRepository loans;
    private final OrderRepository orders;

    public ReportService(BookRepository books, AuthorRepository authors,
                         CategoryRepository categories, LoanRepository loans,
                         OrderRepository orders) {
        this.books = books;
        this.authors = authors;
        this.categories = categories;
        this.loans = loans;
        this.orders = orders;
    }

    public CatalogSummary catalogSummary() {
        List<Book> allBooks = books.findAll();

        int totalStockUnits = allBooks.stream().mapToInt(Book::getStock).sum();

        BigDecimal inventoryValue = allBooks.stream()
                .map(b -> b.getPrice().multiply(BigDecimal.valueOf(b.getStock())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        long activeLoans = loans.findAll().stream()
                .filter(loan -> !loan.isReturned())
                .count();

        return new CatalogSummary(
                books.count(),
                authors.count(),
                categories.count(),
                totalStockUnits,
                inventoryValue,
                loans.count(),
                activeLoans,
                orders.count());
    }

    /** Plain response shape — note it is NOT wrapped in AliceMVC's envelope. */
    public record CatalogSummary(
            long totalBooks,
            long totalAuthors,
            long totalCategories,
            int totalStockUnits,
            BigDecimal inventoryValue,
            long totalLoans,
            long activeLoans,
            long totalOrders) { }
}
