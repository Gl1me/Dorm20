package ru.shkabarov.dorm

import androidx.room.withTransaction

/** Все проверки последнего места повторяются в транзакции. */
class StayRepository(private val db:DormDatabase){
    private val dao=db.dao()
    suspend fun checkIn(student:Long,room:Long,rate:Long,day:Long=today())=db.withTransaction{
        require(rate>0)
        require(dao.active(student)==0) { "active" }
        require((dao.freePlaces(room)?:0)>0) { "full" }
        dao.insertStay(Stay(student_id=student,room_id=room,in_day=day,rate=rate))
    }
    suspend fun checkOut(id:Long,day:Long=today()){
        require(dao.closeStay(id,day)==1) { "closed" }
    }
}

class CatalogRepository(private val dao:DormDao){
    suspend fun save(room:Room){
        require(room.number.isNotBlank() && room.capacity>0)
        if(room.id==0L) dao.insert(room) else check(dao.update(room)==1)
    }
    suspend fun save(student:Student){
        require(listOf(student.card_no,student.group_name,student.full_name).none { it.isBlank() })
        if(student.id==0L) dao.insert(student) else check(dao.update(student)==1)
    }
    suspend fun remove(room:Room)=dao.delete(room)
    suspend fun remove(student:Student)=dao.delete(student)
}

class PaymentRepository(private val dao:DormDao){
    suspend fun save(payment:Payment){
        require(payment.amount>0)
        if(payment.id==0L) dao.insert(payment) else check(dao.update(payment)==1)
    }
    suspend fun deleteConfirmed(payment:Payment)=dao.delete(payment)
}
