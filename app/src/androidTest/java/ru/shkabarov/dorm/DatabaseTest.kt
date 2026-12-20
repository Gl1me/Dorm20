package ru.shkabarov.dorm

import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.first
import org.junit.*
import org.junit.Assert.*

class DatabaseTest {
    private lateinit var db:DormDatabase
    private val dao get()=db.dao()
    private val repo get()=StayRepository(db)
    private fun student(no:String)=Student(card_no=no,full_name="Иван",group_name="24")
    @Before fun init(){
        db=androidx.room.Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext(),DormDatabase::class.java)
            .addCallback(DormDatabase.rules).build()
    }
    @After fun close(){ db.close() }
    @Test fun initial()=runBlocking { assertEquals(2,dao.rooms().first().size) }
    @Test fun duplicate()=runBlocking { assertTrue(runCatching { dao.insert(Room(0,"201",3)) }.isFailure) }
    @Test fun missingParent()=runBlocking { assertTrue(runCatching { dao.insert(Payment(0,77,1,1)) }.isFailure) }
    @Test fun edit()=runBlocking {
        val id=dao.insert(student("a"))
        dao.update(student("b").copy(id=id))
        assertEquals("b",dao.students().first().single().card_no)
    }
    @Test fun deleteUnused()=runBlocking {
        val id=dao.insert(student("a"))
        dao.delete(student("a").copy(id=id))
        assertTrue(dao.students().first().isEmpty())
    }
    @Test fun duplicateStay()=runBlocking {
        val id=dao.insert(student("a"))
        repo.checkIn(id,1,100)
        assertTrue(runCatching { repo.checkIn(id,2,100) }.isFailure)
    }
    @Test fun lastPlace()=runBlocking {
        dao.update(Room(1,"201",1))
        val ids=listOf("a","b").map { dao.insert(student(it)) }
        val attempts=ids.map { async(Dispatchers.IO){runCatching {repo.checkIn(it,1,100)}.isSuccess} }
        assertEquals(1,attempts.awaitAll().count { it })
    }
    @Test fun closeAndPay()=runBlocking {
        val id=repo.checkIn(dao.insert(student("a")),1,100,10)
        repo.checkOut(id,12)
        dao.insert(Payment(0,id,13,100))
        assertEquals(2,dao.freePlaces(1))
        assertEquals(100L,dao.payments().first().single().amount)
    }
    @Test fun keepHistory()=runBlocking {
        val id=dao.insert(student("a"))
        repo.checkIn(id,1,100)
        assertTrue(runCatching {dao.delete(student("a").copy(id=id))}.isFailure)
    }
}
