package com.library.controller;

import java.time.LocalDate;
import java.util.List;

import com.library.model.Book;
import com.library.model.IssueRecord;
import com.library.model.LibraryUser;
import com.library.service.BookService;
import com.library.service.IssueService;
import com.library.service.UserService;

public class LibraryController {
    private final BookService bookService;
    private final UserService userService;
    private final IssueService issueService;

    public LibraryController(BookService bookService,
                             UserService userService,
                             IssueService issueService) {
        this.bookService = bookService;
        this.userService = userService;
        this.issueService = issueService;
    }

    public Book addBook(String title, String author, String isbn, int totalCopies) {
        return bookService.addBook(title, author, isbn, totalCopies);
    }

    public Book updateBook(String id, String title, String author, String isbn, int totalCopies) {
        return bookService.updateBook(id, title, author, isbn, totalCopies);
    }

    public void deleteBook(String id) {
        bookService.deleteBook(id);
    }

    public List<Book> searchByTitle(String title) {
        return bookService.searchByTitle(title);
    }

    public List<Book> searchByAuthor(String author) {
        return bookService.searchByAuthor(author);
    }

    public List<Book> listBooks() {
        return bookService.listAll();
    }

    public LibraryUser addUser(String name, String email) {
        return userService.addUser(name, email);
    }

    public LibraryUser updateUser(String id, String name, String email) {
        return userService.updateUser(id, name, email);
    }

    public void deleteUser(String id) {
        userService.deleteUser(id);
    }

    public List<LibraryUser> listUsers() {
        return userService.listUsers();
    }

    public IssueRecord issueBook(String bookId, String userId, LocalDate issueDate) {
        return issueService.issueBook(bookId, userId, issueDate);
    }

    public int returnBook(String issueId, LocalDate returnDate) {
        return issueService.returnBook(issueId, returnDate);
    }

    public List<IssueRecord> listIssues() {
        return issueService.listIssues();
    }

    public List<IssueRecord> activeIssuesForUser(String userId) {
        return issueService.activeIssuesForUser(userId);
    }
}

