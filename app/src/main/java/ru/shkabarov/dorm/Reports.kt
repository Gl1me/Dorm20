package ru.shkabarov.dorm

import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable

fun periodTitle(d:Records,s:Stay)="Комната "+d.room(s.room_id)?.number+"  •  "+date(s.in_day)+" — "+(s.out_day?.let(::date)?:"по настоящее время")

@Composable fun PaymentRow(d:Records,v:StayViewModel,p:Payment){
    val s=d.stay(p.stay_id)?:return
    Entry(date(p.paid_day)+"  •  "+money(p.amount)+" ₽\n"+d.student(s.student_id)?.full_name){
        v.period=s.id
        v.show("view",p.id,money(p.amount),date(p.paid_day))
    }
}
@Composable fun Payments(d:Records,v:StayViewModel){
    Page("Журнал оплат"){
        Action("Внести оплату"){v.period=0;v.show("pay",y=date(today()))}
        if(d.payments.isEmpty())Text("Платежей пока нет")
        d.payments.forEach { PaymentRow(d,v,it) }
    }
}
@Composable fun Debts(d:Records,v:StayViewModel,open:(Long)->Unit){
    var input by rememberSaveable { mutableStateOf(date(today())) }
    Page("Должники"){
        Field("Дата отчёта • ДД.ММ.ГГГГ",input){input=it}
        val day=parseDay(input)
        if(day==null){Text("Проверьте дату",color=MaterialTheme.colorScheme.error);return@Page}
        val rows=remember(d,day){ v.debt.debtorsOn(v.debt.balances(d.stays,d.payments,day)) }
        Metric("Общий долг",money(rows.sumOf { it.value })+" ₽")
        Text(if(rows.isEmpty())"На эту дату долгов нет" else "По убыванию долга")
        rows.forEach { (id,sum)->Entry(d.student(id)?.full_name.orEmpty()+"  •  "+money(sum)+" ₽"){open(id)} }
    }
}
