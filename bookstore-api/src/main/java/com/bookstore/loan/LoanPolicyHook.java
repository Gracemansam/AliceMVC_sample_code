package com.bookstore.loan;

import com.bookstore.catalog.book.Book;
import com.bookstore.catalog.book.BookRepository;
import io.github.graceman.alicemvc.exception.BusinessException;
import io.github.graceman.alicemvc.hook.CrudHook;
import io.github.graceman.alicemvc.hook.HookContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

/**
 * STANDALONE HOOK — the second of AliceMVC's three hook mechanisms.
 *
 * <p>This {@code @Component} implements {@link CrudHook} and targets the Loan
 * entity. It contains all the borrowing policy WITHOUT touching LoanService,
 * keeping cross-cutting business rules decoupled from the CRUD plumbing.</p>
 */
@Component
public class LoanPolicyHook implements CrudHook<Loan, Long> {

    private static final Logger log = LoggerFactory.getLogger(LoanPolicyHook.class);
    private static final int MAX_ACTIVE_LOANS = 3;
    private static final int LOAN_DAYS = 14;

    private final BookRepository bookRepository;
    private final LoanRepository loanRepository;

    public LoanPolicyHook(BookRepository bookRepository, LoanRepository loanRepository) {
        this.bookRepository = bookRepository;
        this.loanRepository = loanRepository;
    }

    @Override
    public Class<Loan> getEntityClass() {
        return Loan.class;
    }

    @Override
    public void beforeCreate(HookContext<Loan, Long> context) {
        Loan loan = context.getEntity();

        // 1. Identify the borrower from the security context (never trust the body).
        String username = currentUsername();
        loan.setMemberUsername(username);

        // 2. Validate the book exists and is in stock.
        Book book = bookRepository.findById(loan.getBookId())
                .orElseThrow(() -> new BusinessException("Book " + loan.getBookId() + " does not exist"));
        if (book.getStock() <= 0) {
            throw new BusinessException("'" + book.getTitle() + "' is out of stock");
        }

        // 3. Enforce the per-member borrowing cap.
        long active = loanRepository.countByMemberUsernameAndReturnedFalse(username);
        if (active >= MAX_ACTIVE_LOANS) {
            throw new BusinessException("Borrowing limit reached (" + MAX_ACTIVE_LOANS + " active loans)");
        }

        // 4. Stamp the loan.
        loan.setBookTitle(book.getTitle());
        loan.setBorrowedAt(LocalDate.now());
        loan.setDueDate(LocalDate.now().plusDays(LOAN_DAYS));
        loan.setReturned(false);
    }

    @Override
    public void afterCreate(HookContext<Loan, Long> context) {
        Loan loan = context.getEntity();
        // Decrement stock now that the loan is committed.
        bookRepository.findById(loan.getBookId()).ifPresent(book -> {
            book.setStock(book.getStock() - 1);
            bookRepository.save(book);
        });
        log.info("LOAN: {} borrowed '{}' (due {})",
                loan.getMemberUsername(), loan.getBookTitle(), loan.getDueDate());
    }

    private String currentUsername() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getName() == null) {
            throw new BusinessException("You must be logged in to borrow a book");
        }
        return auth.getName();
    }
}
