CREATE TABLE IF NOT EXISTS book (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    isbn VARCHAR(20) NOT NULL UNIQUE,
    title VARCHAR(255),
    author VARCHAR(255),
    price DOUBLE,
    published_on DATE,
    quantity INT
);
