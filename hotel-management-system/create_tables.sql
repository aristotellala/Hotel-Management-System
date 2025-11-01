
CREATE TABLE Rooms (
    id INT IDENTITY(1,1) PRIMARY KEY,
    number VARCHAR(50) NOT NULL,
    type VARCHAR(50) NOT NULL,
    capacity INT NOT NULL,
    price FLOAT NOT NULL,
    available BIT NOT NULL
);

CREATE TABLE Clients (
    id INT IDENTITY(1,1) PRIMARY KEY,
    firstName VARCHAR(100) NOT NULL,
    lastName VARCHAR(100) NOT NULL,
    phone VARCHAR(50) NOT NULL,
    email VARCHAR(100) NOT NULL
);

CREATE TABLE Reservations (
    id INT IDENTITY(1,1) PRIMARY KEY,
    roomId INT NOT NULL FOREIGN KEY REFERENCES Rooms(id) ON DELETE CASCADE,
    clientId INT NOT NULL FOREIGN KEY REFERENCES Clients(id) ON DELETE CASCADE,
    checkIn DATE NOT NULL,
    checkOut DATE NOT NULL,
    totalPrice FLOAT NOT NULL
);

CREATE TABLE Admins (
    id INT IDENTITY(1,1) PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL
);

-- Insert a default admin account.  Replace the password with a secure
-- value before deploying the system.
INSERT INTO Admins (username, password) VALUES ('admin', 'admin');