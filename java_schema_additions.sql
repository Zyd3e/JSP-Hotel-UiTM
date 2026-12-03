USE `uitm_hotel_db`;

ALTER TABLE `bookings`
  ADD COLUMN `checkOutDate` DATE NULL,
  ADD COLUMN `createdAt` DATETIME NULL,
  ADD COLUMN `totalPrice` DECIMAL(10,2) NULL,
  ADD COLUMN `cancellationReason` VARCHAR(24) NULL;

ALTER TABLE `feedbacks`
  ADD COLUMN `bookID` VARCHAR(10) NULL;

ALTER TABLE `schedules`
  ADD COLUMN `startShift` VARCHAR(10) NULL,
  ADD COLUMN `endShift` VARCHAR(10) NULL,
  ADD COLUMN `totalHours` VARCHAR(10) NULL;

ALTER TABLE `leaves`
  ADD COLUMN `leaveStart` DATE NULL,
  ADD COLUMN `leaveEnd` DATE NULL,
  ADD COLUMN `attachment` LONGTEXT NULL;

ALTER TABLE `attendance`
  ADD COLUMN `selfie` LONGTEXT NULL;

ALTER TABLE `payments`
  MODIFY COLUMN `paymentStatus` ENUM('pending', 'verified', 'rejected', 'refunded', 'forfeited') NOT NULL DEFAULT 'pending',
  ADD COLUMN `cancellationDate` DATE NULL,
  ADD COLUMN `refundDate` DATE NULL,
  ADD COLUMN `refundAmount` DECIMAL(10,2) NULL;

CREATE TABLE IF NOT EXISTS `invoices` (
  `invoiceID` VARCHAR(10) NOT NULL,
  `invoiceDate` DATE NOT NULL,
  `description` TEXT NOT NULL,
  `paymentMethod` VARCHAR(100) NOT NULL,
  `bookID` VARCHAR(10) NOT NULL,
  PRIMARY KEY (`invoiceID`),
  CONSTRAINT `fk_invoice_booking` FOREIGN KEY (`bookID`) REFERENCES `bookings` (`bookID`) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS `tickets` (
  `ticketID` VARCHAR(10) NOT NULL,
  `custID` VARCHAR(10) NOT NULL,
  `guestName` VARCHAR(100) NOT NULL,
  `guestEmail` VARCHAR(100) NOT NULL,
  `subject` VARCHAR(255) NOT NULL,
  `message` TEXT NOT NULL,
  `status` ENUM('pending', 'resolved') NOT NULL DEFAULT 'pending',
  `createdAt` DATE NOT NULL,
  PRIMARY KEY (`ticketID`)
) ENGINE=InnoDB;
