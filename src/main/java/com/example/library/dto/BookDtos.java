// DTOs for book create/update requests and API responses.
package com.example.library.dto;

import com.example.library.entity.Book;
import jakarta.validation.constraints.*;

public class BookDtos {
    public record CreateRequest(
            @NotBlank @Size(max = 255) String title,
            @NotBlank @Size(max = 255) String author,
            @NotBlank @Size(max = 20) String isbn,
            @NotNull @Min(1500) @Max(2025) Integer publishedYear,
            Book.AvailabilityStatus availabilityStatus
    ) {}

    public record UpdateRequest(
            @Size(max = 255) String title,
            @Size(max = 255) String author,
            @Size(max = 20) String isbn,
            @Min(1500) @Max(2025) Integer publishedYear,
            Book.AvailabilityStatus availabilityStatus
    ) {}

    public record Response(
            Long id,
            String title,
            String author,
            String isbn,
            Integer publishedYear,
            Book.AvailabilityStatus availabilityStatus
    ) {}

    public static Response toResponse(Book b) {
        return new Response(b.getId(), b.getTitle(), b.getAuthor(), b.getIsbn(), b.getPublishedYear(), b.getAvailabilityStatus());
    }
}


