-- MyBlog sample data: statuses, categories and tags.
-- INSERT IGNORE keeps this script idempotent (it runs on every startup).

INSERT IGNORE INTO statuses (id, name) VALUES
    (1, 'Active'),
    (2, 'Inactive');

INSERT IGNORE INTO categories (id, name) VALUES
    (1, 'Technology'),
    (2, 'Lifestyle'),
    (3, 'Travel'),
    (4, 'Food'),
    (5, 'Education');

INSERT IGNORE INTO tags (id, name) VALUES
    (1, 'Java'),
    (2, 'Spring Boot'),
    (3, 'MyBatis'),
    (4, 'Web Development'),
    (5, 'Database'),
    (6, 'Tutorial'),
    (7, 'News'),
    (8, 'Tips');
