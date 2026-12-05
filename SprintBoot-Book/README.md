# SprintBoot-Book

Spring Boot 3 (3.3.13), Java 17, Maven REST API for books using Web, MyBatis and H2.
Follows the tab-indentation style and package layout of `SpingBoot-Andador` and `SpringBoot-DIT`.

## Stack

- Spring Boot 3.3.13 (spring-boot-starter-web)
- MyBatis (mybatis-spring-boot-starter 3.0.4)
- Bean Validation (spring-boot-starter-validation)
- H2 in-memory database (jdbc:h2:mem:bookdb)
- Lombok

## Database

No external database is required. H2 runs in memory and `src/main/resources/schema.sql` creates the
`book` table automatically on startup:

```sql
CREATE TABLE IF NOT EXISTS book (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    isbn VARCHAR(20) NOT NULL UNIQUE,
    title VARCHAR(255),
    author VARCHAR(255),
    price DOUBLE,
    published_on DATE,
    quantity INT
);
```

H2 console (while running): http://localhost:8080/h2-console — JDBC URL `jdbc:h2:mem:bookdb`,
user `sa`, no password. In Spring Boot 3 the console is auto-configured from
`spring.h2.console.enabled=true` (already set in application.properties).

## Run

```
mvnw.cmd spring-boot:run
```

or build a jar and run it:

```
mvnw.cmd -DskipTests package
java -jar target/SprintBoot-Book-0.0.1-SNAPSHOT.jar
```

Base URL: http://localhost:8080/api/books

## Endpoints

| Method | Path | Success | Notes |
| --- | --- | --- | --- |
| POST | /api/books | 201 + generated id | 400 invalid, 409 duplicate isbn |
| GET | /api/books | 200 list | includes yearsSincePublished |
| GET | /api/books/{id} | 200 one | 404 not found |
| PUT | /api/books/{id} | 200 | 404 not found, 409 duplicate isbn |
| DELETE | /api/books/{id} | 204 | 404 not found |

## Postman body (CREATE)

```json
{
  "isbn": "978-971-0001",
  "title": "Noli Me Tangere",
  "author": "Jose Rizal",
  "price": 350.00,
  "publishedOn": "1887-03-21",
  "quantity": 10
}
```

- Validation: isbn, title, author must not be blank; price and quantity must not be negative (400).
- yearsSincePublished is computed from publishedOn in the response DTO.
