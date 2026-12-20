package ru.shkabarov.dorm

import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable

@Composable fun Rooms(d:Records,v:StayViewModel,open:(Long)->Unit){
    var free by rememberSaveable { mutableStateOf(false) }
    Page("Комнаты"){
        Action("Добавить комнату"){v.show("room")}
        Entry(if(free)"Все комнаты" else "Только свободные"){free=!free}
        val rows=d.rooms.filter { !free || d.free(it)>0 }
        if(rows.isEmpty())Text("Нет подходящих комнат")
        rows.forEach { r-> Entry(r.number+"  •  Свободно "+d.free(r)+" из "+r.capacity){open(r.id)} }
    }
}

@Composable fun RoomCard(d:Records,v:StayViewModel,id:Long,open:(Long)->Unit){
    val r=d.room(id)?:return
    Page("Комната "+r.number){
        Metric("Свободно",d.free(r).toString()+" из "+r.capacity)
        d.stays.filter { it.room_id==id && it.out_day==null }.forEach { s->
            Entry(d.student(s.student_id)?.full_name.orEmpty()){open(s.student_id)}
        }
        if(d.free(r)>0)Action("Заселить"){ v.room=id;v.person=0;v.show("in") }
        else Text("Все места заняты")
        Entry("Изменить вместимость"){v.show("room",id,r.number,r.capacity.toString())}
        Entry("Удалить комнату"){v.show("delRoom",id,r.number)}
    }
}

@Composable fun Students(d:Records,v:StayViewModel,open:(Long)->Unit){
    var query by rememberSaveable { mutableStateOf("") }
    Page("Студенты"){
        Action("Добавить студента"){v.show("student")}
        Field("ФИО или номер билета",query){query=it}
        val rows=d.students.filter { it.full_name.contains(query.trim(),true)||it.card_no.contains(query.trim(),true) }
        if(rows.isEmpty())Text("Студенты не найдены")
        rows.forEach { s->Entry(s.full_name+"\n"+s.card_no+"  •  "+s.group_name){open(s.id)} }
    }
}

@Composable fun StudentCard(d:Records,v:StayViewModel,id:Long){
    val s=d.student(id)?:return
    val current=d.resident(id)
    val balance=v.debt.balances(d.stays,d.payments,today())[id]?:0L
    Page(s.full_name){
        Text(s.card_no+"  •  "+s.group_name)
        Metric(if(balance<0)"Переплата" else "Долг на "+date(today()),money(kotlin.math.abs(balance))+" ₽")
        if(current==null)Action("Заселить"){v.person=id;v.room=0;v.show("in")}
        else Entry("Выселить"){v.show("out",current.id,s.full_name)}
        Entry("Изменить данные"){v.show("student",id,s.card_no,s.full_name,s.group_name)}
        Entry("Удалить карточку"){v.show("delStudent",id,s.full_name)}
        Text("История проживания",style=MaterialTheme.typography.titleLarge)
        d.stays.filter { it.student_id==id }.forEach { st->
            Text(periodTitle(d,st))
            Text("За сутки "+money(st.rate)+" ₽  •  Начислено "+money(DebtCalculator.charge(st,today()))+" ₽")
            Action("Внести оплату"){v.period=st.id;v.show("pay",y=date(today()))}
            d.payments.filter { it.stay_id==st.id }.forEach { PaymentRow(d,v,it) }
        }
    }
}
