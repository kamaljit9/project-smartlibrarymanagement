package com.library.service;

import java.util.List;
import java.util.Optional;

import com.library.model.Book;
import com.library.repository.BookRepository;
import com.library.utils.IdGenerator;

public class BookService {
    private final BookRepository bookRepository;

    public BookService(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    public Book addBook(String title, String author, String isbn, int totalCopies) {
        Book book = new Book(IdGenerator.newId(), title, author, isbn, totalCopies);
        return bookRepository.save(book);
    }

    public Optional<Book> findById(String id) {
        return bookRepository.findById(id);
    }

    public List<Book> searchByTitle(String title) {
        return bookRepository.searchByTitle(title);
    }

    public List<Book> searchByAuthor(String author) {
        return bookRepository.searchByAuthor(author);
    }

    public List<Book> listAll() {
        return bookRepository.findAll();
    }

    public Book updateBook(String id, String title, String author, String isbn, int totalCopies) {
        Book existing = bookRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Book not found: " + id));
        existing.setTitle(title);
        existing.setAuthor(author);
        existing.setIsbn(isbn);
        existing.updateCopies(totalCopies);
        return existing;
    }

    public void deleteBook(String id) {
        bookRepository.delete(id);
    }

    public boolean isAvailable(String id) {
        return bookRepository.findById(id)
                .map(book -> book.getAvailableCopies() > 0)
                .orElse(false);
    }
}

