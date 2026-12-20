package ru.shkabarov.dorm

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.compose.runtime.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class Records(val rooms:List<Room> = emptyList(),val students:List<Student> = emptyList(),
    val stays:List<Stay> = emptyList(),val payments:List<Payment> = emptyList(),
    val occupancy:List<Occupancy> = emptyList()){
    fun room(id:Long)=rooms.find { it.id==id }
    fun student(id:Long)=students.find { it.id==id }
    fun stay(id:Long)=stays.find { it.id==id }
    fun free(r:Room)=r.capacity-(occupancy.find { it.number==r.number }?.used?:0)
    fun resident(id:Long)=stays.find { it.student_id==id && it.out_day==null }
}

/** Общее состояние связанных экранов сохраняет черновик при повороте. */
class StayViewModel(app:Application):AndroidViewModel(app){
    private val db=DormDatabase.open(app)
    private val dao=db.dao()
    val catalog=CatalogRepository(dao)
    val stayRepo=StayRepository(db)
    val payments=PaymentRepository(dao)
    val debt=DebtRepository()
    val records=combine(dao.rooms(),dao.students(),dao.stays(),dao.payments(),dao.occupancy(),::Records)
        .stateIn(viewModelScope,SharingStarted.Eagerly,Records())
    var form by mutableStateOf("")
    var key by mutableLongStateOf(0)
    var person by mutableLongStateOf(0)
    var room by mutableLongStateOf(0)
    var period by mutableLongStateOf(0)
    var a by mutableStateOf("")
    var b by mutableStateOf("")
    var c by mutableStateOf("")
    var error by mutableStateOf("")
    var busy by mutableStateOf(false)
    var message by mutableStateOf("")
    fun show(kind:String,id:Long=0,x:String="",y:String="",z:String=""){
        if(busy)return
        key=id
        a=x
        b=y
        c=z
        error=""
        form=kind
    }
    fun commit(done:()->Unit={},write:suspend ()->Unit){
        if(busy)return
        busy=true
        viewModelScope.launch {
            try {
                write()
                form=""
                message=getApplication<android.app.Application>().getString(R.string.text_72)
                done()
            } catch(e:Exception){
                error=when {
                    e.message=="active" -> getApplication<android.app.Application>().getString(R.string.text_73)
                    e.message=="full" -> getApplication<android.app.Application>().getString(R.string.text_74)
                    e.message=="closed" -> getApplication<android.app.Application>().getString(R.string.text_75)
                    e.message.orEmpty().contains("capacity") -> getApplication<android.app.Application>().getString(R.string.text_76)
                    e.message.orEmpty().contains("UNIQUE") -> getApplication<android.app.Application>().getString(R.string.text_77)
                    form.startsWith("del") -> getApplication<android.app.Application>().getString(R.string.text_78)
                    else -> getApplication<android.app.Application>().getString(R.string.text_79)
                }
            } finally { busy=false }
        }
    }
    override fun onCleared(){ db.close() }
}
