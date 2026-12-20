package ru.shkabarov.dorm

import android.content.Context
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase

/** Приложение хранит базу только во внутреннем каталоге. */
@Database(entities=[Room::class,Student::class,Stay::class,Payment::class],version=1,exportSchema=false)
abstract class DormDatabase:RoomDatabase() {
    abstract fun dao():DormDao
    companion object {
        val rules=object:Callback(){
            override fun onCreate(db:SupportSQLiteDatabase){
                db.execSQL("CREATE UNIQUE INDEX one_open_stay ON Stay(student_id) WHERE out_day IS NULL")
                db.execSQL("""CREATE TRIGGER room_limit BEFORE INSERT ON Stay WHEN NEW.out_day IS NULL
                    AND (SELECT COUNT(*) FROM Stay WHERE room_id=NEW.room_id AND out_day IS NULL)
                    >= (SELECT capacity FROM Room WHERE id=NEW.room_id)
                    BEGIN SELECT RAISE(ABORT,'full'); END""")
                db.execSQL("""CREATE TRIGGER capacity_limit BEFORE UPDATE OF capacity ON Room
                    WHEN NEW.capacity<(SELECT COUNT(*) FROM Stay WHERE room_id=OLD.id AND out_day IS NULL)
                    BEGIN SELECT RAISE(ABORT,'capacity'); END""")
                db.execSQL("INSERT INTO Room(number,capacity) VALUES ('201',2),('202',2)")
            }
        }
        fun open(context:Context)=androidx.room.Room.databaseBuilder(
            context.applicationContext,DormDatabase::class.java,"dorm.db").addCallback(rules).build()
    }
}
