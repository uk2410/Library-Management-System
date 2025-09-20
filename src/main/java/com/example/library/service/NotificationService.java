// Async service that prepares notifications for wishlisters when books return.
package com.example.library.service;

import com.example.library.entity.Book;
import com.example.library.repository.WishlistRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class NotificationService {
    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);
    private final WishlistRepository wishlistRepository;

    public NotificationService(WishlistRepository wishlistRepository) {
        this.wishlistRepository = wishlistRepository;
    }

    // Simulate async background processing for notifications
    @Async
    public void notifyWishlisters(Book book) {
        wishlistRepository.findByBookId(book.getId()).forEach(w ->
                log.info("Notification prepared for user_id: {}: Book [{}] is now available.", w.getUserId(), book.getTitle())
        );
    }
}


