CREATE DATABASE IF NOT EXISTS location_voitures;
USE location_voitures;

CREATE TABLE users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    role ENUM('ADMIN','CLIENT') DEFAULT 'CLIENT',
    phone VARCHAR(20),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE cars (
    id INT AUTO_INCREMENT PRIMARY KEY,
    brand VARCHAR(50) NOT NULL,
    model VARCHAR(50) NOT NULL,
    year INT,
    license_plate VARCHAR(20) UNIQUE,
    daily_price DECIMAL(10,2) NOT NULL,
    status ENUM('AVAILABLE','RENTED','MAINTENANCE') DEFAULT 'AVAILABLE',
    image_path VARCHAR(255),
    description TEXT
);

CREATE TABLE reservations (
    id INT AUTO_INCREMENT PRIMARY KEY,
    client_id INT NOT NULL,
    car_id INT NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    total_price DECIMAL(10,2),
    status ENUM('PENDING','CONFIRMED','CANCELLED','COMPLETED') DEFAULT 'PENDING',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (client_id) REFERENCES users(id),
    FOREIGN KEY (car_id) REFERENCES cars(id)
);

CREATE TABLE payments (
    id INT AUTO_INCREMENT PRIMARY KEY,
    reservation_id INT NOT NULL,
    amount DECIMAL(10,2),
    method ENUM('CARD','CASH') DEFAULT 'CASH',
    status ENUM('PENDING','SUCCESS','FAILED') DEFAULT 'PENDING',
    paid_at TIMESTAMP,
    FOREIGN KEY (reservation_id) REFERENCES reservations(id)
);

INSERT INTO users (full_name, email, password, role, phone)
VALUES ('Admin', 'admin@location.ma', '$2a$10$H5kqEjmYq8b.JEjV7lUQgeKsE.9HJ/w0wV9kLNvFkWU.PcdFfL4bW', 'ADMIN', '+212 600 000 000');

x