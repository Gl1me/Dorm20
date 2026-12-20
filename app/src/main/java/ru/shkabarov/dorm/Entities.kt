package ru.shkabarov.dorm

import androidx.room.*

/** Номер комнаты уникален во всём общежитии. */
@Entity(indices=[Index(value=["number"],unique=true)])
data class Room(@PrimaryKey(autoGenerate=true) val id:Long=0,val number:String,val capacity:Int)

@Entity(indices=[Index(value=["card_no"],unique=true)])
data class Student(@PrimaryKey(autoGenerate=true) val id:Long=0,val card_no:String,
    val full_name:String,val group_name:String)

/** Даты в днях Unix, тариф в копейках. */
@Entity(foreignKeys=[
    ForeignKey(entity=Student::class,parentColumns=["id"],childColumns=["student_id"]),
    ForeignKey(entity=Room::class,parentColumns=["id"],childColumns=["room_id"])],
    indices=[Index("student_id"),Index("room_id","out_day")])
data class Stay(@PrimaryKey(autoGenerate=true) val id:Long=0,val student_id:Long,
    val room_id:Long,val in_day:Long,val out_day:Long?=null,val rate:Long)

@Entity(foreignKeys=[ForeignKey(entity=Stay::class,parentColumns=["id"],childColumns=["stay_id"])],
    indices=[Index("stay_id","paid_day")])
data class Payment(@PrimaryKey(autoGenerate=true) val id:Long=0,val stay_id:Long,
    val paid_day:Long,val amount:Long)
