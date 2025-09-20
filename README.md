# Library Management System

Backend system using Spring Boot for managing books with CRUD, pagination/filtering, search, validation, soft delete, and async wishlist notifications.

## Run

1. Java 17 and Maven required.
2. From project root:

```
mvn spring-boot:run
```

H2 console: `/h2-console` (JDBC: `jdbc:h2:mem:librarydb`).

## Endpoints

- POST `/api/books` create
- GET `/api/books` list with `author`, `publishedYear`, `page`, `size`
- GET `/api/books/search?q=term` search title/author
- PUT `/api/books/{id}` update (including `availabilityStatus`)
- DELETE `/api/books/{id}` soft delete

Async: When updating from BORROWED to AVAILABLE, background task logs notifications for all users who wishlisted the book.
