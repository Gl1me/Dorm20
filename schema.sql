PRAGMA foreign_keys=ON;
BEGIN;
CREATE TABLE Room (
 id INTEGER PRIMARY KEY, number TEXT NOT NULL UNIQUE CHECK(length(trim(number))>0),
 capacity INTEGER NOT NULL CHECK(typeof(capacity)='integer' AND capacity>0)
);
CREATE TABLE Student (
 id INTEGER PRIMARY KEY, card_no TEXT NOT NULL UNIQUE CHECK(length(trim(card_no))>0),
 full_name TEXT NOT NULL CHECK(length(trim(full_name))>0),
 group_name TEXT NOT NULL CHECK(length(trim(group_name))>0)
);
-- Даты хранятся как целое число дней от 01.01.1970 (LocalDate.toEpochDay).
CREATE TABLE Stay (
 id INTEGER PRIMARY KEY, student_id INTEGER NOT NULL REFERENCES Student(id),
 room_id INTEGER NOT NULL REFERENCES Room(id),
 in_day INTEGER NOT NULL CHECK(typeof(in_day)='integer'),
 out_day INTEGER CHECK(out_day IS NULL OR
   (typeof(out_day)='integer' AND out_day>=in_day)),
 rate INTEGER NOT NULL CHECK(typeof(rate)='integer' AND rate>0)
);
CREATE UNIQUE INDEX one_open_stay ON Stay(student_id) WHERE out_day IS NULL;
CREATE INDEX room_stays ON Stay(room_id,out_day);
CREATE TABLE Payment (
 id INTEGER PRIMARY KEY, stay_id INTEGER NOT NULL REFERENCES Stay(id),
 paid_day INTEGER NOT NULL CHECK(typeof(paid_day)='integer'),
 amount INTEGER NOT NULL CHECK(typeof(amount)='integer' AND amount>0)
);
CREATE INDEX payments_on_day ON Payment(stay_id,paid_day);
CREATE TRIGGER room_limit BEFORE INSERT ON Stay WHEN NEW.out_day IS NULL
 AND (SELECT count(*) FROM Stay WHERE room_id=NEW.room_id AND out_day IS NULL)
 >= (SELECT capacity FROM Room WHERE id=NEW.room_id)
BEGIN SELECT RAISE(ABORT,'В комнате нет свободных мест'); END;
CREATE TRIGGER capacity_limit BEFORE UPDATE OF capacity ON Room
WHEN NEW.capacity<(SELECT count(*) FROM Stay
 WHERE room_id=OLD.id AND out_day IS NULL)
BEGIN SELECT RAISE(ABORT,'Вместимость меньше числа жильцов'); END;
CREATE TRIGGER close_only BEFORE UPDATE ON Stay
WHEN OLD.out_day IS NOT NULL OR NEW.out_day IS NULL OR NEW.id<>OLD.id
 OR NEW.student_id<>OLD.student_id OR NEW.room_id<>OLD.room_id
 OR NEW.rate<>OLD.rate OR NEW.in_day<>OLD.in_day
BEGIN SELECT RAISE(ABORT,'Разрешено только закрыть заселение'); END;
CREATE TRIGGER keep_stay BEFORE DELETE ON Stay
BEGIN SELECT RAISE(ABORT,'История проживания сохраняется'); END;
-- Учебный набор. Нумерация дней соответствует календарю 2026 года.
WITH RECURSIVE n(i) AS (VALUES(1) UNION ALL SELECT i+1 FROM n WHERE i<10)
INSERT INTO Room SELECT i,CAST(200+i AS TEXT),2 FROM n;
WITH RECURSIVE n(i) AS (VALUES(1) UNION ALL SELECT i+1 FROM n WHERE i<10)
INSERT INTO Student SELECT i,printf('СТ-%03d',i),'Студент '||i,'24ит17' FROM n;
WITH RECURSIVE n(i) AS (VALUES(1) UNION ALL SELECT i+1 FROM n WHERE i<10)
INSERT INTO Stay SELECT i,i,i,20788,CASE WHEN i=1 THEN 20791 END,10000 FROM n;
WITH RECURSIVE n(i) AS (VALUES(1) UNION ALL SELECT i+1 FROM n WHERE i<10)
INSERT INTO Payment SELECT i,i,20790,20000 FROM n;
COMMIT;
