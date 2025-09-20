# Library Management System

A comprehensive Spring Boot REST API for managing library book inventory with async notifications for wishlisted books.

## Features

- **CRUD Operations**: Complete book management (Create, Read, Update, Delete)
- **Pagination & Filtering**: Efficient data retrieval with optional filters
- **Search**: Partial matching on book title and author
- **Async Notifications**: Background processing when wishlisted books become available
- **Soft Delete**: Audit trail with recoverable deletions
- **Input Validation**: Comprehensive validation for data integrity
- **RESTful Design**: Clean API with proper HTTP status codes

## Tech Stack

- **Java 17**
- **Spring Boot 3.3.3**
- **Spring Data JPA**
- **H2 Database** (in-memory)
- **Maven**

## Quick Start

### Prerequisites
- Java 17+
- Maven 3.6+

### Running the Application

1. **Clone the repository**
```bash
git clone https://github.com/YOUR_USERNAME/Library-Management-System.git
cd Library-Management-System
```

2. **Run the application**
```bash
mvn spring-boot:run
```

3. **Access the application**
- API Base URL: `http://localhost:8080`
- H2 Console: `http://localhost:8080/h2-console`
  - JDBC URL: `jdbc:h2:mem:librarydb`
  - Username: `sa`
  - Password: (leave blank)

## API Endpoints

### Books Management

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/books` | Create a new book |
| GET | `/api/books` | List books (paginated) |
| GET | `/api/books/search` | Search books by title/author |
| PUT | `/api/books/{id}` | Update book details |
| DELETE | `/api/books/{id}` | Soft delete a book |

### Query Parameters

- **Pagination**: `page` (default: 0), `size` (default: 10)
- **Filtering**: `author`, `publishedYear`
- **Search**: `q` (search term)

## Example Usage

### Create a Book
```bash
curl -X POST http://localhost:8080/api/books \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Clean Code",
    "author": "Robert C. Martin",
    "isbn": "9780132350884",
    "publishedYear": 2008
  }'
```

### List Books with Filters
```bash
curl "http://localhost:8080/api/books?author=Robert%20C.%20Martin&page=0&size=10"
```

### Search Books
```bash
curl "http://localhost:8080/api/books/search?q=clean&page=0&size=10"
```

### Update Book Status (triggers async notifications)
```bash
curl -X PUT http://localhost:8080/api/books/1 \
  -H "Content-Type: application/json" \
  -d '{"availabilityStatus": "BORROWED"}'

# Return book (triggers notifications)
curl -X PUT http://localhost:8080/api/books/1 \
  -H "Content-Type: application/json" \
  -d '{"availabilityStatus": "AVAILABLE"}'
```

## Async Notifications

When a book's status changes from `BORROWED` to `AVAILABLE`, the system:
1. Detects the status transition
2. Triggers background notification processing
3. Finds all users who wishlisted the book
4. Logs notification messages for each user

To test notifications:
1. Add a wishlist entry in H2 console:
```sql
INSERT INTO wishlists (user_id, book_id) VALUES (101, 1);
```
2. Change book status from BORROWED to AVAILABLE
3. Check application logs for notification messages

## Project Structure

```
src/main/java/com/example/library/
├── LibraryApiApplication.java          # Spring Boot entry point
├── controller/
│   └── BookController.java             # REST endpoints
├── entity/
│   ├── Book.java                      # Book JPA entity
│   └── Wishlist.java                  # Wishlist JPA entity
├── repository/
│   ├── BookRepository.java            # Book data access
│   └── WishlistRepository.java        # Wishlist data access
├── service/
│   ├── BookService.java               # Business logic
│   └── NotificationService.java       # Async notifications
├── dto/
│   └── BookDtos.java                  # API contracts
└── exception/
    └── GlobalExceptionHandler.java    # Error handling
```

## Key Features Explained

### Soft Delete
Books are marked as `deleted=true` instead of being removed from the database, maintaining an audit trail.

### Async Processing
Notifications are processed in the background using `@Async` annotation, ensuring API responses are immediate.

### Input Validation
- Unique ISBN validation
- Year range validation (1500-2025)
- Field length and format validation

### Database Design
- Indexes on frequently queried columns (author, published_year, title)
- Unique constraints on ISBN
- Foreign key relationships for wishlists

## Development

### Running Tests
```bash
mvn test
```

### Building JAR
```bash
mvn clean package
java -jar target/library-api-0.0.1-SNAPSHOT.jar
```

## License

This project is open source and available under the [MIT License](LICENSE).