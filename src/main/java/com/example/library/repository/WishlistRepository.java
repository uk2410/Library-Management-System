// Repository for accessing wishlists by book.
package com.example.library.repository;

import com.example.library.entity.Wishlist;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface WishlistRepository extends JpaRepository<Wishlist, Long> {
    List<Wishlist> findByBookId(Long bookId);
}


