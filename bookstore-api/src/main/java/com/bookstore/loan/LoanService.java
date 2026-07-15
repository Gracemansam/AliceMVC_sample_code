package com.bookstore.loan;

import com.bookstore.catalog.book.BookRepository;
import io.github.graceman.alicemvc.exception.BusinessException;
import io.github.graceman.alicemvc.exception.ResourceNotFoundException;
import io.github.graceman.alicemvc.service.SimpleAliceService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LoanService extends SimpleAliceService<Loan, Long> {

    private final LoanRepository loanRepository;
    private final BookRepository bookRepository;

    public LoanService(LoanRepository loanRepository, BookRepository bookRepository) {
        super(loanRepository);
        this.loanRepository = loanRepository;
        this.bookRepository = bookRepository;
    }

    /** Domain action backing the custom POST /{id}/return endpoint. */
    @Transactional
    public Loan returnLoan(Long id, String requester) {
        Loan loan = loanRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Loan", id));
        if (!loan.getMemberUsername().equals(requester)) {
            throw new BusinessException("You can only return your own loans");
        }
        if (loan.isReturned()) {
            throw new BusinessException("This loan was already returned");
        }
        loan.setReturned(true);
        loanRepository.save(loan);
        bookRepository.findById(loan.getBookId()).ifPresent(book -> {
            book.setStock(book.getStock() + 1);
            bookRepository.save(book);
        });
        return loan;
    }
}
