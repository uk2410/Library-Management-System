// REST controller exposing CRUD, search, pagination and filter endpoints for books.
package com.example.library.controller;

import com.example.library.entity.Book;
import com.example.library.dto.BookDtos;
import com.example.library.service.BookService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/books")
public class BookController {
    private final BookService bookService;

    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    @PostMapping
    public ResponseEntity<BookDtos.Response> create(@Valid @RequestBody BookDtos.CreateRequest req) {
        Book created = bookService.create(req);
        return ResponseEntity.status(HttpStatus.CREATED).body(BookDtos.toResponse(created));
    }

    @GetMapping
    public Page<BookDtos.Response> list(@RequestParam(required = false) String author,
                                        @RequestParam(required = false) Integer publishedYear,
                                        @RequestParam(defaultValue = "0") int page,
                                        @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("title").ascending());
        return bookService.list(author, publishedYear, pageable).map(BookDtos::toResponse);
    }

    @GetMapping("/search")
    public Page<BookDtos.Response> search(@RequestParam String q,
                                          @RequestParam(defaultValue = "0") int page,
                                          @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("title").ascending());
        return bookService.search(q, pageable).map(BookDtos::toResponse);
    }

    @PutMapping("/{id}")
    public BookDtos.Response update(@PathVariable Long id, @Valid @RequestBody BookDtos.UpdateRequest req) {
        return BookDtos.toResponse(bookService.update(id, req));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        bookService.softDelete(id);
    }
}


