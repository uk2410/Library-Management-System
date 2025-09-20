// Repository for book persistence and custom active queries.
package com.example.library.repository;

import com.example.library.entity.Book;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface BookRepository extends JpaRepository<Book, Long> {
    boolean existsByIsbnAndDeletedFalse(String isbn);

    Optional<Book> findByIdAndDeletedFalse(Long id);

    @Query("select b from Book b where b.deleted = false and (:author is null or b.author = :author) and (:year is null or b.publishedYear = :year)")
    Page<Book> findAllActive(String author, Integer year, Pageable pageable);

    @Query("select b from Book b where b.deleted = false and (lower(b.title) like lower(concat('%', :q, '%')) or lower(b.author) like lower(concat('%', :q, '%')))")
    Page<Book> searchActive(String q, Pageable pageable);
}


