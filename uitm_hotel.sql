-- -------------------------------------------------------------
-- SQL Database Schema for Hotel UiTM Campus Portal
-- Target Engine: MySQL 8.0+ / MariaDB
-- Designed for: Integration with users, staff, bookings, and audits
-- -------------------------------------------------------------

CREATE DATABASE IF NOT EXISTS `uitm_hotel_db` CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE `uitm_hotel_db`;

-- 1. LOGIN TABLE
DROP TABLE IF EXISTS `logins`;
CREATE TABLE `logins` (
  `userID` VARCHAR(10) NOT NULL,
  `userName` VARCHAR(50) NOT NULL UNIQUE,
  `userPassword` VARCHAR(100) NOT NULL,
  `userRole` ENUM('customer', 'staff', 'admin') NOT NULL,
  PRIMARY KEY (`userID`)
) ENGINE=InnoDB;

-- 2. CUSTOMER TABLE
DROP TABLE IF EXISTS `customers`;
CREATE TABLE `customers` (
  `custID` VARCHAR(10) NOT NULL,
  `custName` VARCHAR(100) NOT NULL,
  `custPhone` VARCHAR(30) NOT NULL,
  `custEmail` VARCHAR(100) NOT NULL,
  `userID` VARCHAR(10) NOT NULL,
  PRIMARY KEY (`custID`),
  CONSTRAINT `fk_cust_login` FOREIGN KEY (`userID`) REFERENCES `logins` (`userID`) ON DELETE CASCADE
) ENGINE=InnoDB;

-- 3. ADMIN TABLE
DROP TABLE IF EXISTS `admins`;
CREATE TABLE `admins` (
  `adminID` VARCHAR(10) NOT NULL,
  `adminName` VARCHAR(100) NOT NULL,
  `adminEmail` VARCHAR(100) NOT NULL,
  `userID` VARCHAR(10) NOT NULL,
  PRIMARY KEY (`adminID`),
  CONSTRAINT `fk_admin_login` FOREIGN KEY (`userID`) REFERENCES `logins` (`userID`) ON DELETE CASCADE
) ENGINE=InnoDB;

-- 4. CONTRACT STAFF TABLE
DROP TABLE IF EXISTS `contract_staff`;
CREATE TABLE `contract_staff` (
  `staffID` VARCHAR(10) NOT NULL,
  `staffName` VARCHAR(100) NOT NULL,
  `staffPosition` VARCHAR(100) NOT NULL,
  `userID` VARCHAR(10) NOT NULL,
  PRIMARY KEY (`staffID`),
  CONSTRAINT `fk_staff_login` FOREIGN KEY (`userID`) REFERENCES `logins` (`userID`) ON DELETE CASCADE
) ENGINE=InnoDB;

-- 5. ROOM TABLE
DROP TABLE IF EXISTS `rooms`;
CREATE TABLE `rooms` (
  `roomID` VARCHAR(10) NOT NULL,
  `numGuest` INT NOT NULL,
  `type` VARCHAR(100) NOT NULL,
  PRIMARY KEY (`roomID`)
) ENGINE=InnoDB;

-- 6. HALL TABLE
DROP TABLE IF EXISTS `halls`;
CREATE TABLE `halls` (
  `hallID` VARCHAR(10) NOT NULL,
  `capacity` INT NOT NULL,
  `name` VARCHAR(100) NOT NULL,
  PRIMARY KEY (`hallID`)
) ENGINE=InnoDB;

-- 7. BOOKING TABLE
DROP TABLE IF EXISTS `bookings`;
CREATE TABLE `bookings` (
  `bookID` VARCHAR(10) NOT NULL,
  `bookDate` DATE NOT NULL,
  `checkInTime` TIME NOT NULL,
  `checkOutTime` TIME NOT NULL,
  `bookStatus` ENUM('pending_payment', 'paid', 'verified', 'cancelled') NOT NULL DEFAULT 'pending_payment',
  `bookType` ENUM('room', 'hall') NOT NULL,
  `rate` DECIMAL(10,2) NOT NULL,
  `custID` VARCHAR(10) NOT NULL,
  `itemId` VARCHAR(10) NOT NULL,
  `itemName` VARCHAR(100) NOT NULL,
  PRIMARY KEY (`bookID`),
  CONSTRAINT `fk_booking_customer` FOREIGN KEY (`custID`) REFERENCES `customers` (`custID`) ON DELETE CASCADE
) ENGINE=InnoDB;

-- 8. PAYMENT TABLE
DROP TABLE IF EXISTS `payments`;
CREATE TABLE `payments` (
  `paymentID` VARCHAR(10) NOT NULL,
  `bookID` VARCHAR(10) NOT NULL,
  `paymentDate` DATE NOT NULL,
  `paymentStatus` ENUM('pending', 'verified', 'rejected', 'refunded', 'forfeited') NOT NULL DEFAULT 'pending',
  `paymentMethod` VARCHAR(100) NOT NULL,
  PRIMARY KEY (`paymentID`),
  CONSTRAINT `fk_payment_booking` FOREIGN KEY (`bookID`) REFERENCES `bookings` (`bookID`) ON DELETE CASCADE
) ENGINE=InnoDB;

-- 9. FEEDBACk TABLE
DROP TABLE IF EXISTS `feedbacks`;
CREATE TABLE `feedbacks` (
  `feedbackID` VARCHAR(10) NOT NULL,
  `custID` VARCHAR(10) NOT NULL,
  `custName` VARCHAR(100) NOT NULL,
  `feedbackDate` DATE NOT NULL,
  `feedbackReview` TEXT NOT NULL,
  PRIMARY KEY (`feedbackID`),
  CONSTRAINT `fk_feedback_customer` FOREIGN KEY (`custID`) REFERENCES `customers` (`custID`) ON DELETE CASCADE
) ENGINE=InnoDB;

-- 10. SCHEDULE TABLE
DROP TABLE IF EXISTS `schedules`;
CREATE TABLE `schedules` (
  `scheduleID` VARCHAR(10) NOT NULL,
  `shiftTime` VARCHAR(50) NOT NULL,
  `shiftType` VARCHAR(50) NOT NULL,
  `staffID` VARCHAR(10) NOT NULL,
  `staffName` VARCHAR(100) NOT NULL,
  `date` DATE NOT NULL,
  PRIMARY KEY (`scheduleID`),
  CONSTRAINT `fk_schedule_staff` FOREIGN KEY (`staffID`) REFERENCES `contract_staff` (`staffID`) ON DELETE CASCADE
) ENGINE=InnoDB;

-- 11. LEAVE TABLE
DROP TABLE IF EXISTS `leaves`;
CREATE TABLE `leaves` (
  `leaveID` VARCHAR(10) NOT NULL,
  `leaveDuration` INT NOT NULL,
  `leaveType` VARCHAR(50) NOT NULL,
  `leaveStatus` ENUM('pending', 'approved', 'rejected') NOT NULL DEFAULT 'pending',
  `leaveReason` TEXT NOT NULL,
  `leaveDate` DATE NOT NULL,
  `staffID` VARCHAR(10) NOT NULL,
  `staffName` VARCHAR(100) NOT NULL,
  PRIMARY KEY (`leaveID`),
  CONSTRAINT `fk_leave_staff` FOREIGN KEY (`staffID`) REFERENCES `contract_staff` (`staffID`) ON DELETE CASCADE
) ENGINE=InnoDB;

-- 12. ATTENDANCE TABLE
DROP TABLE IF EXISTS `attendance`;
CREATE TABLE `attendance` (
  `attendanceID` VARCHAR(10) NOT NULL,
  `checkInTime` VARCHAR(10) NOT NULL,
  `checkInOut` VARCHAR(10) NOT NULL,
  `attendDate` DATE NOT NULL,
  `attendStatus` ENUM('present', 'absent') NOT NULL,
  `absentReason` TEXT DEFAULT NULL,
  `staffID` VARCHAR(10) NOT NULL,
  `staffName` VARCHAR(100) NOT NULL,
  PRIMARY KEY (`attendanceID`),
  CONSTRAINT `fk_attendance_staff` FOREIGN KEY (`staffID`) REFERENCES `contract_staff` (`staffID`) ON DELETE CASCADE
) ENGINE=InnoDB;


-- Seed data is intentionally omitted. Add only anonymized test records locally.
