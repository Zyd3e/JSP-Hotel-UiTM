USE `uitm_hotel_db`;

ALTER TABLE `payments`
  MODIFY COLUMN `paymentStatus` ENUM('pending', 'verified', 'rejected', 'refunded', 'forfeited') NOT NULL DEFAULT 'pending',
  ADD COLUMN `cancellationDate` DATE NULL,
  ADD COLUMN `refundDate` DATE NULL,
  ADD COLUMN `refundAmount` DECIMAL(10,2) NULL;

ALTER TABLE `bookings`
  ADD COLUMN `cancellationReason` VARCHAR(24) NULL;
