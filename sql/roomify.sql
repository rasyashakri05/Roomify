CREATE TABLE students (
 student_id VARCHAR(40) NOT NULL,
 student_name VARCHAR(100) NOT NULL,
 student_email VARCHAR(100) NOT NULL,
 student_password VARCHAR(64) NOT NULL,
 PRIMARY KEY (student_id)
);

CREATE TABLE librarians (
 librarian_id VARCHAR(40) NOT NULL,
 librarian_name VARCHAR(100) NOT NULL,
 librarian_email VARCHAR(100) NOT NULL,
 librarian_password VARCHAR(64) NOT NULL,
 PRIMARY KEY (librarian_id)
);

CREATE TABLE rooms (
 room_id INT NOT NULL GENERATED ALWAYS AS IDENTITY (START WITH 1, INCREMENT BY 1),
 room_name VARCHAR(50) NOT NULL,
 room_type VARCHAR(50) NOT NULL,
 room_location VARCHAR(50) NOT NULL,
 room_capacity INT NOT NULL,
 room_status VARCHAR(20) NOT NULL,
 room_status_reason VARCHAR(150),
 updated_by VARCHAR(40),
 PRIMARY KEY (room_id),
 FOREIGN KEY (updated_by) REFERENCES librarians (librarian_id)
);

CREATE TABLE bookings (
 booking_id INT NOT NULL GENERATED ALWAYS AS IDENTITY (START WITH 1, INCREMENT BY 1),
 student_id VARCHAR(40) NOT NULL,
 room_id INT NOT NULL,
 booking_date DATE NOT NULL,
 start_time TIME NOT NULL,
 end_time TIME NOT NULL,
 duration_hours INT NOT NULL,
 purpose VARCHAR(255) NOT NULL,
 status VARCHAR(20) NOT NULL,
 PRIMARY KEY (booking_id),
 FOREIGN KEY (student_id) REFERENCES students (student_id),
 FOREIGN KEY (room_id) REFERENCES rooms (room_id)
);

INSERT INTO librarians VALUES ('LIB001', 'Admin Librarian', 'admin@roomify.com',
 '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9');

INSERT INTO rooms (room_name, room_type, room_location, room_capacity, room_status, updated_by)
 VALUES ('Room 01', 'Study Room', 'Ground Floor', 4, 'Available', 'LIB001');

INSERT INTO rooms (room_name, room_type, room_location, room_capacity, room_status, updated_by)
 VALUES ('Room 02', 'Study Room', 'Level 1', 6, 'Available', 'LIB001');

INSERT INTO rooms (room_name, room_type, room_location, room_capacity, room_status, updated_by)
 VALUES ('Room 03', 'Presentation Lab', 'Level 1', 10, 'Available', 'LIB001');

INSERT INTO rooms (room_name, room_type, room_location, room_capacity, room_status, updated_by)
 VALUES ('Room 04', 'Computer Lab', 'Level 2', 20, 'Available', 'LIB001');
