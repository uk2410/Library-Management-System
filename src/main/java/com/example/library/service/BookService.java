// Service layer applying validation, business rules, and async triggers for books.
package com.example.library.service;

import com.example.library.entity.Book;
import com.example.library.dto.BookDtos;
import com.example.library.repository.BookRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BookService {
    private final BookRepository bookRepository;
    private final NotificationService notificationService;

    public BookService(BookRepository bookRepository, NotificationService notificationService) {
        this.bookRepository = bookRepository;
        this.notificationService = notificationService;
    }

    @Transactional
    public Book create(BookDtos.CreateRequest req) {
        if (bookRepository.existsByIsbnAndDeletedFalse(req.isbn())) {
            throw new IllegalArgumentException("ISBN already exists");
        }
        validateYear(req.publishedYear());
        Book b = new Book();
        b.setTitle(req.title());
        b.setAuthor(req.author());
        b.setIsbn(req.isbn());
        b.setPublishedYear(req.publishedYear());
        if (req.availabilityStatus() != null) b.setAvailabilityStatus(req.availabilityStatus());
        return bookRepository.save(b);
    }

    @Transactional(readOnly = true)
    public Page<Book> list(String author, Integer year, Pageable pageable) {
        return bookRepository.findAllActive(author, year, pageable);
    }

    @Transactional(readOnly = true)
    public Page<Book> search(String q, Pageable pageable) {
        return bookRepository.searchActive(q, pageable);
    }

    @Transactional
    public Book update(Long id, BookDtos.UpdateRequest req) {
        Book b = bookRepository.findByIdAndDeletedFalse(id).orElseThrow(() -> new EntityNotFoundException("Book not found"));
        Book.AvailabilityStatus before = b.getAvailabilityStatus();
        if (req.title() != null) b.setTitle(req.title());
        if (req.author() != null) b.setAuthor(req.author());
        if (req.isbn() != null && !req.isbn().equals(b.getIsbn())) {
            if (bookRepository.existsByIsbnAndDeletedFalse(req.isbn())) {
                throw new IllegalArgumentException("ISBN already exists");
            }
            b.setIsbn(req.isbn());
        }
        if (req.publishedYear() != null) {
            validateYear(req.publishedYear());
            b.setPublishedYear(req.publishedYear());
        }
        if (req.availabilityStatus() != null) b.setAvailabilityStatus(req.availabilityStatus());
        Book saved = bookRepository.save(b);

        // Trigger async notification when returning from BORROWED to AVAILABLE
        if (before == Book.AvailabilityStatus.BORROWED && saved.getAvailabilityStatus() == Book.AvailabilityStatus.AVAILABLE) {
            notificationService.notifyWishlisters(saved);
        }
        return saved;
    }

    @Transactional
    public void softDelete(Long id) {
        Book b = bookRepository.findByIdAndDeletedFalse(id).orElseThrow(() -> new EntityNotFoundException("Book not found"));
        b.setDeleted(true);
        bookRepository.save(b);
    }

    private void validateYear(Integer year) {
        if (year == null || year < 1500 || year > 2025) {
            throw new IllegalArgumentException("Invalid published year");
        }
    }
}


