-- Hammad Albalawi 202340110
-- Trainer, Class and Enrollment. Run SaeedPart.sql first.

USE zybooksdb;

DROP TABLE IF EXISTS Enrollment;
DROP TABLE IF EXISTS Class;
DROP TABLE IF EXISTS Trainer;

CREATE TABLE Trainer (
  TrainerID INT AUTO_INCREMENT PRIMARY KEY,
  TrainerName VARCHAR(50) NOT NULL UNIQUE,
  TrainerSpecialty VARCHAR(30) NOT NULL,
  TrainerContact VARCHAR(50) NOT NULL
);

CREATE TABLE Class (
  ClassID INT AUTO_INCREMENT PRIMARY KEY,
  ClassName VARCHAR(50) NOT NULL UNIQUE,
  ClassSchedule VARCHAR(20) NOT NULL,
  ClassCapacity INT NOT NULL CHECK (ClassCapacity > 0),
  TrainerID INT NOT NULL,
  FOREIGN KEY (TrainerID) REFERENCES Trainer (TrainerID)
);

CREATE TABLE Enrollment (
  EnrollmentID INT AUTO_INCREMENT PRIMARY KEY,
  MemberID INT NOT NULL,
  ClassID INT NOT NULL,
  EnrollmentDate DATE NOT NULL,
  EnrollmentStatus VARCHAR(10) NOT NULL CHECK (EnrollmentStatus IN ('Confirmed', 'Cancelled')),
  FOREIGN KEY (MemberID) REFERENCES Member (MemberID)
    ON DELETE RESTRICT ON UPDATE CASCADE,
  FOREIGN KEY (ClassID) REFERENCES Class (ClassID)
    ON DELETE RESTRICT ON UPDATE CASCADE
);

INSERT INTO Trainer (TrainerName, TrainerSpecialty, TrainerContact) VALUES
  ('Sara', 'Yoga', 'sara@gym.example'),
  ('Nora', 'Pilates', 'nora@gym.example'),
  ('Ahmed', 'Boxing', 'ahmed@gym.example');

-- Advanced Boxing has capacity 2 so it can be shown as full
INSERT INTO Class (ClassName, ClassSchedule, ClassCapacity, TrainerID) VALUES
  ('Yoga', 'Mon 17:00', 20, 1),
  ('Pilates', 'Tue 18:00', 15, 2),
  ('Boxing', 'Wed 19:00', 12, 3),
  ('Morning Yoga', 'Thu 08:00', 18, 1),
  ('Advanced Boxing', 'Fri 17:00', 2, 3);

-- MemberID 1 to 4 are Ali Hassan, Reem Saleh, Omar Fahad and Lina Ahmed
INSERT INTO Enrollment (MemberID, ClassID, EnrollmentDate, EnrollmentStatus) VALUES
  (1, 1, '2026-10-12', 'Confirmed'),
  (1, 3, '2026-10-15', 'Confirmed'),
  (2, 1, '2026-10-13', 'Confirmed'),
  (4, 2, '2026-10-17', 'Confirmed'),
  (2, 4, '2026-10-19', 'Confirmed'),
  (3, 5, '2026-10-20', 'Confirmed'),
  (4, 5, '2026-10-21', 'Confirmed'),
  (3, 2, '2026-10-22', 'Cancelled');
