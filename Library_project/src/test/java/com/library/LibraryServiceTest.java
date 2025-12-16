package com.library;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.library.model.Book;
import com.library.model.IssueRecord;
import com.library.model.LibraryUser;
import com.library.repository.BookRepository;
import com.library.repository.IssueRepository;
import com.library.repository.UserRepository;
import com.library.service.BookService;
import com.library.service.IssueService;
import com.library.service.UserService;

class LibraryServiceTest {

    private BookService bookService;
    private UserService userService;
    private IssueService issueService;

    @BeforeEach
    void setup() {
        BookRepository bookRepository = new BookRepository();
        UserRepository userRepository = new UserRepository();
        IssueRepository issueRepository = new IssueRepository();
        bookService = new BookService(bookRepository);
        userService = new UserService(userRepository);
        issueService = new IssueService(bookRepository, userRepository, issueRepository, 14, 10);
    }

    @Test
    void addsAndSearchesBooks() {
        Book book = bookService.addBook("Domain-Driven Design", "Eric Evans", "978-0321125217", 3);
        List<Book> byTitle = bookService.searchByTitle("domain");
        List<Book> byAuthor = bookService.searchByAuthor("evans");

        assertEquals(book.getId(), byTitle.get(0).getId());
        assertEquals(book.getId(), byAuthor.get(0).getId());
    }

    @Test
    void updatesBookDetailsAndCopies() {
        Book book = bookService.addBook("Refactoring", "Martin Fowler", "978-0201485677", 2);
        Book updated = bookService.updateBook(book.getId(), "Refactoring 2nd Ed", "Martin Fowler", "978-0134757599", 4);

        assertEquals("Refactoring 2nd Ed", updated.getTitle());
        assertEquals(4, updated.getTotalCopies());
        assertEquals(4, updated.getAvailableCopies());
    }

    @Test
    void issuesAndReturnsWithFineCalculation() {
        Book book = bookService.addBook("Clean Code", "Robert C. Martin", "978-0132350884", 1);
        LibraryUser user = userService.addUser("Alice", "alice@example.com");

        IssueRecord issue = issueService.issueBook(book.getId(), user.getId(), LocalDate.of(2024, 1, 1));
        assertEquals(0, book.getAvailableCopies());

        int fine = issueService.returnBook(issue.getId(), LocalDate.of(2024, 1, 20));

        assertEquals(1, book.getAvailableCopies());
        assertTrue(issue.isReturned());
        assertEquals(50, fine); // 5 days late * 10 per day
    }

    @Test
    void updatesUserInformation() {
        LibraryUser user = userService.addUser("Bob", "bob@oldmail.com");
        LibraryUser updated = userService.updateUser(user.getId(), "Bob Smith", "bob@newmail.com");

        assertEquals("Bob Smith", updated.getName());
        assertEquals("bob@newmail.com", updated.getEmail());
    }
}

