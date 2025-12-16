package com.library.controller;

import java.time.LocalDate;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.library.model.Book;
import com.library.model.IssueRecord;
import com.library.repository.BookRepository;
import com.library.repository.IssueRepository;
import com.library.repository.UserRepository;
import com.library.service.BookService;
import com.library.service.IssueService;
import com.library.service.UserService;

public class LibraryApplication {
    private static final Logger log = LoggerFactory.getLogger(LibraryApplication.class);

    public static void main(String[] args) {
        BookRepository bookRepository = new BookRepository();
        UserRepository userRepository = new UserRepository();
        IssueRepository issueRepository = new IssueRepository();

        BookService bookService = new BookService(bookRepository);
        UserService userService = new UserService(userRepository);
        IssueService issueService = new IssueService(bookRepository, userRepository, issueRepository, 14, 10);

        LibraryController controller = new LibraryController(bookService, userService, issueService);

        Book cleanCode = controller.addBook("Clean Code", "Robert C. Martin", "978-0132350884", 2);
        var alice = controller.addUser("Alice", "alice@example.com");
        IssueRecord issueRecord = controller.issueBook(cleanCode.getId(), alice.getId(), LocalDate.now());

        log.info("Issued '{}' to {} due {}", cleanCode.getTitle(), alice.getName(), issueRecord.getDueDate());

        int fine = controller.returnBook(issueRecord.getId(), LocalDate.now().plusDays(16));
        log.info("Returned with fine: {}", fine);
    }
}

