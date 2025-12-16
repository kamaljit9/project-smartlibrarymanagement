package com.library.service;

import java.time.LocalDate;
import java.util.List;

import com.library.model.Book;
import com.library.model.IssueRecord;
import com.library.repository.BookRepository;
import com.library.repository.IssueRepository;
import com.library.repository.UserRepository;
import com.library.utils.FineCalculator;
import com.library.utils.IdGenerator;

public class IssueService {
    private final BookRepository bookRepository;
    private final UserRepository userRepository;
    private final IssueRepository issueRepository;
    private final int loanPeriodDays;
    private final int finePerLateDay;

    public IssueService(BookRepository bookRepository,
                        UserRepository userRepository,
                        IssueRepository issueRepository,
                        int loanPeriodDays,
                        int finePerLateDay) {
        this.bookRepository = bookRepository;
        this.userRepository = userRepository;
        this.issueRepository = issueRepository;
        this.loanPeriodDays = loanPeriodDays;
        this.finePerLateDay = finePerLateDay;
    }

    public IssueRecord issueBook(String bookId, String userId, LocalDate issueDate) {
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new IllegalArgumentException("Book not found: " + bookId));
        userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));

        if (book.getAvailableCopies() <= 0) {
            throw new IllegalStateException("Book not available");
        }

        book.borrowCopy();
        IssueRecord record = new IssueRecord(
                IdGenerator.newId(),
                bookId,
                userId,
                issueDate,
                issueDate.plusDays(loanPeriodDays)
        );
        return issueRepository.save(record);
    }

    public int returnBook(String issueId, LocalDate returnDate) {
        IssueRecord record = issueRepository.findById(issueId)
                .orElseThrow(() -> new IllegalArgumentException("Issue record not found: " + issueId));
        if (record.isReturned()) {
            throw new IllegalStateException("Book already returned");
        }
        Book book = bookRepository.findById(record.getBookId())
                .orElseThrow(() -> new IllegalStateException("Book missing for record: " + record.getBookId()));

        record.markReturned(returnDate);
        book.returnCopy();
        return FineCalculator.calculateFine(returnDate, record.getDueDate(), finePerLateDay);
    }

    public List<IssueRecord> listIssues() {
        return issueRepository.findAll();
    }

    public List<IssueRecord> activeIssuesForBook(String bookId) {
        return issueRepository.findActiveByBookId(bookId);
    }

    public List<IssueRecord> activeIssuesForUser(String userId) {
        return issueRepository.findActiveByUserId(userId);
    }
}

