CREATE TABLE IF NOT EXISTS `Payment` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `stay_id` INTEGER NOT NULL, `paid_day` INTEGER NOT NULL, `amount` INTEGER NOT NULL, FOREIGN KEY(`stay_id`) REFERENCES `Stay`(`id`) ON UPDATE NO ACTION ON DELETE NO ACTION );
CREATE TABLE IF NOT EXISTS `Room` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `number` TEXT NOT NULL, `capacity` INTEGER NOT NULL);
CREATE TABLE IF NOT EXISTS `Stay` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `student_id` INTEGER NOT NULL, `room_id` INTEGER NOT NULL, `in_day` INTEGER NOT NULL, `out_day` INTEGER, `rate` INTEGER NOT NULL, FOREIGN KEY(`student_id`) REFERENCES `Student`(`id`) ON UPDATE NO ACTION ON DELETE NO ACTION , FOREIGN KEY(`room_id`) REFERENCES `Room`(`id`) ON UPDATE NO ACTION ON DELETE NO ACTION );
CREATE TABLE IF NOT EXISTS `Student` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `card_no` TEXT NOT NULL, `full_name` TEXT NOT NULL, `group_name` TEXT NOT NULL);
CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY,identity_hash TEXT);
CREATE UNIQUE INDEX IF NOT EXISTS `index_Room_number` ON `Room` (`number`);
CREATE UNIQUE INDEX IF NOT EXISTS `index_Student_card_no` ON `Student` (`card_no`);
CREATE UNIQUE INDEX one_open_stay ON Stay(student_id) WHERE out_day IS NULL;
CREATE INDEX IF NOT EXISTS `index_Payment_stay_id_paid_day` ON `Payment` (`stay_id`, `paid_day`);
CREATE INDEX IF NOT EXISTS `index_Stay_room_id_out_day` ON `Stay` (`room_id`, `out_day`);
CREATE INDEX IF NOT EXISTS `index_Stay_student_id` ON `Stay` (`student_id`);
CREATE TRIGGER capacity_limit BEFORE UPDATE OF capacity ON Room
                    WHEN NEW.capacity<(SELECT COUNT(*) FROM Stay WHERE room_id=OLD.id AND out_day IS NULL)
                    BEGIN SELECT RAISE(ABORT,'capacity'); END;
CREATE TRIGGER room_limit BEFORE INSERT ON Stay WHEN NEW.out_day IS NULL
                    AND (SELECT COUNT(*) FROM Stay WHERE room_id=NEW.room_id AND out_day IS NULL)
                    >= (SELECT capacity FROM Room WHERE id=NEW.room_id)
                    BEGIN SELECT RAISE(ABORT,'full'); END;
INSERT INTO Room(number,capacity) VALUES ('201',2),('202',2);
