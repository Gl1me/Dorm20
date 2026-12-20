package ru.shkabarov.dorm

import androidx.room.*
import kotlinx.coroutines.flow.Flow

data class Occupancy(val number:String,val used:Int)

/** Изменения наблюдаются через Flow, запись выполняется в корутинах. */
@Dao interface DormDao {
    @Query("SELECT * FROM Room ORDER BY number") fun rooms():Flow<List<Room>>
    @Query("SELECT * FROM Student ORDER BY full_name") fun students():Flow<List<Student>>
    @Query("SELECT * FROM Stay ORDER BY id DESC") fun stays():Flow<List<Stay>>
    @Query("SELECT * FROM Payment ORDER BY paid_day DESC,id DESC") fun payments():Flow<List<Payment>>
    @Query("SELECT r.number,COUNT(s.id) AS used FROM Room r LEFT JOIN Stay s ON r.id=s.room_id AND s.out_day IS NULL GROUP BY r.id")
    fun occupancy():Flow<List<Occupancy>>
    @Query("SELECT capacity-(SELECT COUNT(*) FROM Stay WHERE room_id=:id AND out_day IS NULL) FROM Room WHERE id=:id")
    suspend fun freePlaces(id:Long):Int?
    @Query("SELECT COUNT(*) FROM Stay WHERE student_id=:id AND out_day IS NULL")
    suspend fun active(id:Long):Int
    @Insert suspend fun insert(room:Room):Long
    @Insert suspend fun insert(student:Student):Long
    @Insert suspend fun insertStay(stay:Stay):Long
    @Insert suspend fun insert(payment:Payment):Long
    @Update suspend fun update(room:Room):Int
    @Update suspend fun update(student:Student):Int
    @Update suspend fun update(payment:Payment):Int
    @Delete suspend fun delete(room:Room):Int
    @Delete suspend fun delete(student:Student):Int
    @Delete suspend fun delete(payment:Payment):Int
    @Query("UPDATE Stay SET out_day=:day WHERE id=:id AND out_day IS NULL AND in_day<=:day")
    suspend fun closeStay(id:Long,day:Long):Int
}
