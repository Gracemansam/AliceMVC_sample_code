package com.bookstore.loan;

import com.bookstore.common.BaseEntity;
import io.github.graceman.alicemvc.annotation.SearchField;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

/**
 * A borrowing record. Entity-as-DTO mode. The client only sends {@code bookId};
 * everything else is filled in by the standalone {@link LoanPolicyHook}.
 */
@Entity
@Table(name = "loans")
public class Loan extends BaseEntity {

    @NotNull
    @Column(nullable = false)
    private Long bookId;

    private String bookTitle;     // snapshot, set by the hook

    @SearchField(operator = SearchField.Operator.EQUALS)
    private String memberUsername;   // set from the JWT, not the request body

    private LocalDate borrowedAt;
    private LocalDate dueDate;
    private boolean returned = false;

    public Long getBookId() { return bookId; }
    public void setBookId(Long bookId) { this.bookId = bookId; }
    public String getBookTitle() { return bookTitle; }
    public void setBookTitle(String bookTitle) { this.bookTitle = bookTitle; }
    public String getMemberUsername() { return memberUsername; }
    public void setMemberUsername(String memberUsername) { this.memberUsername = memberUsername; }
    public LocalDate getBorrowedAt() { return borrowedAt; }
    public void setBorrowedAt(LocalDate borrowedAt) { this.borrowedAt = borrowedAt; }
    public LocalDate getDueDate() { return dueDate; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }
    public boolean isReturned() { return returned; }
    public void setReturned(boolean returned) { this.returned = returned; }
}
