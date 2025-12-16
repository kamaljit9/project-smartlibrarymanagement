package com.library.model;

import java.time.LocalDate;
import java.util.Objects;

public class IssueRecord {
    private final String id;
    private final String bookId;
    private final String userId;
    private final LocalDate issueDate;
    private final LocalDate dueDate;
    private LocalDate returnDate;

    public IssueRecord(String id, String bookId, String userId, LocalDate issueDate, LocalDate dueDate) {
        this.id = Objects.requireNonNull(id, "id");
        this.bookId = Objects.requireNonNull(bookId, "bookId");
        this.userId = Objects.requireNonNull(userId, "userId");
        this.issueDate = Objects.requireNonNull(issueDate, "issueDate");
        this.dueDate = Objects.requireNonNull(dueDate, "dueDate");
    }

    public String getId() {
        return id;
    }

    public String getBookId() {
        return bookId;
    }

    public String getUserId() {
        return userId;
    }

    public LocalDate getIssueDate() {
        return issueDate;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public LocalDate getReturnDate() {
        return returnDate;
    }

    public boolean isReturned() {
        return returnDate != null;
    }

    public void markReturned(LocalDate returnDate) {
        if (this.returnDate != null) {
            throw new IllegalStateException("Issue already closed");
        }
        this.returnDate = Objects.requireNonNull(returnDate, "returnDate");
    }
}

