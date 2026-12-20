package ru.shkabarov.dorm

import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable

@Composable fun Rooms(d:Records,v:StayViewModel,open:(Long)->Unit){
    var free by rememberSaveable { mutableStateOf(false) }
    Page(androidx.compose.ui.res.stringResource(R.string.text_1)){
        Action(androidx.compose.ui.res.stringResource(R.string.text_2)){v.show("room")}
        Entry(if(free)androidx.compose.ui.res.stringResource(R.string.text_3) else androidx.compose.ui.res.stringResource(R.string.text_4)){free=!free}
        val rows=d.rooms.filter { !free || d.free(it)>0 }
        if(rows.isEmpty())Text(androidx.compose.ui.res.stringResource(R.string.text_5))
        rows.forEach { r-> Entry(r.number+androidx.compose.ui.res.stringResource(R.string.text_6)+d.free(r)+androidx.compose.ui.res.stringResource(R.string.text_7)+r.capacity){open(r.id)} }
    }
}

@Composable fun RoomCard(d:Records,v:StayViewModel,id:Long,open:(Long)->Unit){
    val r=d.room(id)?:return
    Page(androidx.compose.ui.res.stringResource(R.string.text_8)+r.number){
        Metric(androidx.compose.ui.res.stringResource(R.string.text_9),d.free(r).toString()+androidx.compose.ui.res.stringResource(R.string.text_7)+r.capacity)
        d.stays.filter { it.room_id==id && it.out_day==null }.forEach { s->
            Entry(d.student(s.student_id)?.full_name.orEmpty()){open(s.student_id)}
        }
        if(d.free(r)>0)Action(androidx.compose.ui.res.stringResource(R.string.text_10)){ v.room=id;v.person=0;v.show("in") }
        else Text(androidx.compose.ui.res.stringResource(R.string.text_11))
        Entry(androidx.compose.ui.res.stringResource(R.string.text_12)){v.show("room",id,r.number,r.capacity.toString())}
        Entry(androidx.compose.ui.res.stringResource(R.string.text_13)){v.show("delRoom",id,r.number)}
    }
}

@Composable fun Students(d:Records,v:StayViewModel,open:(Long)->Unit){
    var query by rememberSaveable { mutableStateOf("") }
    Page(androidx.compose.ui.res.stringResource(R.string.text_14)){
        Action(androidx.compose.ui.res.stringResource(R.string.text_15)){v.show("student")}
        Field(androidx.compose.ui.res.stringResource(R.string.text_16),query){query=it}
        val rows=d.students.filter { it.full_name.contains(query.trim(),true)||it.card_no.contains(query.trim(),true) }
        if(rows.isEmpty())Text(androidx.compose.ui.res.stringResource(R.string.text_17))
        rows.forEach { s->Entry(s.full_name+"\n"+s.card_no+"  •  "+s.group_name){open(s.id)} }
    }
}

@Composable fun StudentCard(d:Records,v:StayViewModel,id:Long){
    val s=d.student(id)?:return
    val current=d.resident(id)
    val balance=v.debt.balances(d.stays,d.payments,today())[id]?:0L
    Page(s.full_name){
        Text(s.card_no+"  •  "+s.group_name)
        Metric(if(balance<0)androidx.compose.ui.res.stringResource(R.string.text_18) else androidx.compose.ui.res.stringResource(R.string.text_19)+date(today()),money(kotlin.math.abs(balance))+androidx.compose.ui.res.stringResource(R.string.text_20))
        if(current==null)Action(androidx.compose.ui.res.stringResource(R.string.text_10)){v.person=id;v.room=0;v.show("in")}
        else Entry(androidx.compose.ui.res.stringResource(R.string.text_21)){v.show("out",current.id,s.full_name)}
        Entry(androidx.compose.ui.res.stringResource(R.string.text_22)){v.show("student",id,s.card_no,s.full_name,s.group_name)}
        Entry(androidx.compose.ui.res.stringResource(R.string.text_23)){v.show("delStudent",id,s.full_name)}
        Text(androidx.compose.ui.res.stringResource(R.string.text_24),style=MaterialTheme.typography.titleLarge)
        d.stays.filter { it.student_id==id }.forEach { st->
            Text(periodTitle(d,st))
            Text(androidx.compose.ui.res.stringResource(R.string.text_25)+money(st.rate)+androidx.compose.ui.res.stringResource(R.string.text_26)+money(DebtCalculator.charge(st,today()))+androidx.compose.ui.res.stringResource(R.string.text_20))
            Action(androidx.compose.ui.res.stringResource(R.string.text_27)){v.period=st.id;v.show("pay",y=date(today()))}
            d.payments.filter { it.stay_id==st.id }.forEach { PaymentRow(d,v,it) }
        }
    }
}
