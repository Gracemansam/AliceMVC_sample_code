package com.bookstore.loan;

import io.github.graceman.alicemvc.annotation.AlicePermission;
import io.github.graceman.alicemvc.annotation.DisableOperation;
import io.github.graceman.alicemvc.annotation.DisableOperation.Operation;
import io.github.graceman.alicemvc.controller.SimpleAliceController;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

/**
 * Loans are an immutable ledger: you can create and read them, but not edit or
 * delete. {@code @DisableOperation} turns those endpoints into 405s.
 * Returning a book is a domain action, exposed as a custom endpoint.
 */
@RestController
@RequestMapping("/api/v1/loans")
@DisableOperation({Operation.UPDATE, Operation.PARTIAL_UPDATE, Operation.DELETE})
@AlicePermission(
        list     = {"MEMBER", "LIBRARIAN", "ADMIN"},
        retrieve = {"MEMBER", "LIBRARIAN", "ADMIN"},
        create   = {"MEMBER", "LIBRARIAN", "ADMIN"}
)
public class LoanController extends SimpleAliceController<Loan, Long> {

    private final LoanService loanService;

    public LoanController(LoanService loanService) {
        super(loanService);
        this.loanService = loanService;
    }

    @PostMapping("/{id}/return")
    public ResponseEntity<Loan> returnBook(@PathVariable("id") Long id, Authentication auth) {
        return ResponseEntity.ok(loanService.returnLoan(id, auth.getName()));
    }
}
