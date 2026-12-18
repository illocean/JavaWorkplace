# MyBlog — User and Blog Management System

MyBlog is a Spring Boot 3 web application for managing users, blogs, comments and a Trash
(recycle bin). It exposes a JSON REST API (testable with Postman) and a server-rendered web UI.

- **Backend:** Spring Boot 3.5.16, Java 17, Maven, MyBatis 3, MySQL 8
- **Web UI:** Thymeleaf templates + plain JavaScript (no external JS/CSS libraries or CDNs)
- **HTML sanitization:** jsoup (`Safelist.relaxed` plus `s`, `strike`, `del`, `ins`, `u`, `hr`)
- **Tests:** JUnit 5 + Spring Boot Test + MockMvc

## Features

Users (`/users`)
- Table with Name, Email, Status, Blogs (blog count, e.g. "2 posts") and Actions
- Search by name or email (case-insensitive), status filter ("All statuses" + Active/Inactive), Filter and Reset
- Pagination, 10 users per page
- Status badges: green for Active, grey for Inactive and "No status"
- `/users/new` and `/users/{id}/edit` forms: required name ≤ 255, required valid unique email,
  optional status ("No status" is the first option), inline field errors with values kept,
  "Save user" / "Save changes", Cancel returns to the list

Blogs (`/blogs`)
- Card grid, 9 blogs per page, newest first
- Search title, filter by author, category and tag (all combine); clicking a tag on a blog detail filters by it
- Cards show category (hidden when none), title (links to detail), description shortened to ~90 characters,
  author name (still shown when the author is in Trash), date written, Edit and Delete actions
- Pagination keeps the active filters in its links
- `/blogs/new` and `/blogs/{id}/edit`: Author (active users only, required), Category ("No category" optional),
  Title (required ≤ 255), Description (optional ≤ 255), Tags (checkboxes, any number, replaced on each save),
  rich text Body (bold, italic, strikethrough, link, heading, quote, bullet list, numbered list, undo, redo)
  stored as sanitized HTML and shown formatted when editing
- `/blogs/{id}`: title, author, category, tags (each links to `/blogs?tag_id=…`), date, sanitized body,
  "Comments (n)" heading, comments newest first with commenter name, time-ago and text, comment form
  ("Comment as" active user, text required ≤ 1000, "Post comment")

Trash (`/trash`)
- Users section: name, deleted time-ago, Restore, Delete forever
- Blogs section: title, author name (even if the author is also in Trash), deleted time-ago, Restore, Delete forever
- Trash link is always visible in the top menu

Deleting always asks for confirmation in a reusable dialog:
- Users and blogs are moved to Trash and can be restored ("Delete").
- Comments and items already in Trash are permanently removed ("Delete forever", or "Delete" for comments).

## Getting started

Prerequisites: JDK 17 or newer, Maven 3.9+ (or the IDE's bundled Maven), MySQL 8 running on
`localhost:3306`.

The datasource is configured in `src/main/resources/application.properties`:

```
spring.datasource.url=jdbc:mysql://localhost:3306/myblog?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&characterEncoding=UTF-8
spring.datasource.username=root
spring.datasource.password=1234
```

On startup the application creates the `myblog` database if needed and runs two idempotent scripts:
- `schema.sql` — tables `statuses`, `users`, `categories`, `blogs`, `tags`, `blog_tag`, `comments`
- `data.sql` — sample statuses (Active, Inactive), 5 categories and 8 tags

Run the application:

```bash
mvn spring-boot:run
# or
mvn clean package
java -jar target/myblog-1.0.0.jar
```

Open http://localhost:8080 (redirects to `/users`). The REST API is served under `/api`.

## REST API

All request and response bodies are JSON with snake_case properties. Success codes:
200 for reads/updates/restores, 201 for creates, 204 for deletes.

### Users

| Method | Path | Description |
| --- | --- | --- |
| GET | `/api/users?q=&status_id=&page=` | Paged list (10 per page). `q` matches name/email; `status_id` filters by status; `page` starts at 1 |
| POST | `/api/users` | Create a user. Body: `{ "name", "email", "status_id" }` |
| GET | `/api/users/{id}` | Get one active user |
| PUT | `/api/users/{id}` | Update a user (same body as POST) |
| DELETE | `/api/users/{id}` | Soft delete — moves the user to Trash |
| GET | `/api/users/options` | Active users as `[{ "id", "name" }]` for dropdowns |

User response:
```json
{ "id": 1, "name": "Jane Doe", "email": "jane@example.com", "status_id": 1, "status_name": "Active", "blog_count": 2 }
```
`status_id`, `status_name` are `null` when no status is set. `blog_count` counts blogs not in Trash.

### Blogs, comments, lookups

| Method | Path | Description |
| --- | --- | --- |
| GET | `/api/blogs?q=&author_id=&category_id=&tag_id=&page=` | Paged list (9 per page, newest first). All filters combine |
| POST | `/api/blogs` | Create a blog. Body: `{ "user_id", "category_id", "title", "description", "body", "tag_ids": [] }` |
| GET | `/api/blogs/{id}` | Blog detail including `body` and `tags` |
| PUT | `/api/blogs/{id}` | Update a blog (tag links are replaced by `tag_ids`) |
| DELETE | `/api/blogs/{id}` | Soft delete — moves the blog to Trash |
| GET | `/api/blogs/{id}/comments` | Comments for a blog, newest first |
| POST | `/api/blogs/{id}/comments` | Add a comment. Body: `{ "user_id", "body" }` |
| DELETE | `/api/comments/{id}` | Permanently delete a comment |
| GET | `/api/statuses` | Statuses as `[{ "id", "name" }]` |
| GET | `/api/categories` | Categories as `[{ "id", "name" }]` |
| GET | `/api/tags` | Tags as `[{ "id", "name" }]` |

Paged responses have the shape:
```json
{ "items": [], "page": 1, "total_pages": 1, "total_items": 0 }
```

Blog list item: `{ "id", "title", "description", "author_id", "author_name", "category_id", "category_name", "created_at" }`.
Blog detail adds `"body"` (sanitized HTML) and `"tags": [{ "id", "name" }]`.
Comment: `{ "id", "blog_id", "user_id", "user_name", "body", "created_at" }`.

### Trash

| Method | Path | Description |
| --- | --- | --- |
| GET | `/api/trash/users` | Soft-deleted users: `[{ "id", "name", "email", "deleted_at" }]` |
| DELETE | `/api/trash/users/{id}` | Permanently delete a trashed user (also removes their blogs, comments and tag links) |
| POST | `/api/trash/users/{id}/restore` | Restore a trashed user (returns the user) |
| GET | `/api/trash/blogs` | Soft-deleted blogs: `[{ "id", "title", "author_id", "author_name", "deleted_at" }]` |
| DELETE | `/api/trash/blogs/{id}` | Permanently delete a trashed blog (also removes its comments and tag links) |
| POST | `/api/trash/blogs/{id}/restore` | Restore a trashed blog (returns the blog detail) |

Restore and permanent-delete endpoints operate only on records that are in Trash; any other id
returns 404.

### Errors and validation

- `400 Bad Request` — validation failed. Body: `{ "message": "Validation failed", "errors": { "field": "message" } }`.
  Fields: `name`, `email`, `status_id` for users; `user_id`, `category_id`, `title`, `description`,
  `body`, `tag_ids` for blogs; `user_id`, `body` for comments.
- `409 Conflict` — email already exists. Body: `{ "message": "Email already exists", "errors": { "email": "..." } }`.
  A soft-deleted user's email stays reserved until the user is permanently deleted.
- `400 Bad Request` (non-validation) — e.g. `{ "message": "Malformed request body" }`, invalid query value or missing parameter.
- `404 Not Found` — `{ "message": "User not found" | "Blog not found" | "Comment not found" | "User not found in Trash" | "Blog not found in Trash" | "Not found" }`.
- `500` — `{ "message": "Internal server error" }`.

Business rules:
- Email uniqueness is case-insensitive; a user may keep their own email when updating.
- Soft-deleted users and blogs are hidden from normal lists, detail pages, dropdowns and referential
  checks, but the blog author name is still shown while a blog remains active.
- Deleting a user does not delete their blogs, and restoring does not cascade.
- Permanent deletion removes related rows in the correct order (comments, tag links, blogs, then the user).
- Blog bodies are sanitized on save with jsoup; comments are stored and shown as plain text.
- `body` must contain visible text (empty or tags-only HTML is rejected with 400).

## UI routes

| Route | Screen |
| --- | --- |
| `/` | Redirects to `/users` |
| `/users` | Users list: search `q`, status filter, 10 per page, Add / Edit / Delete |
| `/users/new`, `/users/{id}/edit` | Add / edit user form |
| `/blogs` | Blog cards: search `q`, author, category and tag filters, 9 per page, newest first |
| `/blogs/new`, `/blogs/{id}/edit` | Create / edit blog form with rich text editor and tag checkboxes |
| `/blogs/{id}` | Blog detail, comments (newest first), comment form, delete comment |
| `/trash` | Deleted users and blogs: Restore, Delete forever |

Mutations from the UI call the REST API with `fetch` and reload the page with a `?flash=…`
success message. Server-side reads use the same service layer as the API. The page also ships a
styled error page for 400/404/500 responses.

## Delete confirmation dialog

One reusable `<dialog>` component is used on Users, Blogs, blog detail and Trash:
- Users and blogs: "<name>" will be moved to Trash and can be restored later. (red **Delete** button).
- Comments and items in Trash: permanently removed, cannot be undone. In Trash the red button reads
  **Delete forever**; for a trashed user the message also says that the user's blogs and comments
  will be removed.

## Tests

```bash
mvn test
```

Integration tests use `@SpringBootTest` + MockMvc against a separate `myblog_test` database
(`src/test/resources/application-test.properties`, created automatically). Each test runs in a
transaction that is rolled back, so the test database stays clean.

- `UserApiTests` — user CRUD, validation, duplicate email (409), soft delete, search/filter/paging
- `BlogApiTests` — blog CRUD, sanitization, tag replacement, filters/paging, soft delete
- `TrashApiTests` — trash lists, restore, permanent delete and cascade rules
- `UiPagesTests` — server-rendered pages, filters, forms, error page and modal attributes

## Postman

Import `postman/MyBlog.postman_collection.json` into Postman. It contains 29 requests grouped in
five folders: **Lookups**, **Users**, **Blogs**, **Comments** and **Trash**. The collection variable
`baseUrl` defaults to `http://localhost:8080`; change it if the app runs elsewhere. Requests that
need an id use the `:id` path variable, which defaults to `1`; edit its value in the request's
Params tab (Path Variables) before sending.

## Project structure

```
src/main/java/com/myblog
  MyBlogApplication.java
  dto/            request and response DTOs (records)
  exception/      ApiException
  mapper/         MyBatis mapper interfaces
  model/          database row models (not returned by controllers)
  service/        business rules, validation, sanitization
  web/api/        REST controllers and the global API exception handler
  web/ui/         Thymeleaf page controllers, view models and formatting helpers
src/main/resources
  application.properties   datasource, MyBatis, Jackson (snake_case)
  schema.sql, data.sql     idempotent schema creation and sample lookups
  mapper/*.xml             MyBatis SQL (filtering and pagination in SQL)
  static/css, static/js    UI styles and behavior
  templates/               Thymeleaf pages, fragments (layout, badges, delete dialog) and error page
src/test/java/com/myblog     integration tests
postman/                     Postman collection
```

## Notes

- The database `myblog` is created on first start (`createDatabaseIfNotExist=true`). If your MySQL
  runs with different credentials or port, edit `src/main/resources/application.properties` or
  override with `--spring.datasource.url=... --spring.datasource.username=... --spring.datasource.password=...`.
- If `mvn` is not on your `PATH`, run the same Maven goals with the Maven installation shipped
  with your IDE, or build the jar from Eclipse and run `java -jar target/myblog-1.0.0.jar`.
- Spring Boot 3.5.x shows an informational "OSS support ended" marker in Spring Tools; the SRS
  requires Spring Boot 3, so the version is intentionally kept on the 3.5.x line.
