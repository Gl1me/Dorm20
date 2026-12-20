package ru.shkabarov.dorm

import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable

@Composable fun periodTitle(d:Records,s:Stay)=androidx.compose.ui.res.stringResource(R.string.text_8)+d.room(s.room_id)?.number+"  •  "+date(s.in_day)+" — "+(s.out_day?.let(::date)?:androidx.compose.ui.res.stringResource(R.string.text_64))

@Composable fun PaymentRow(d:Records,v:StayViewModel,p:Payment){
    val s=d.stay(p.stay_id)?:return
    Entry(date(p.paid_day)+"  •  "+money(p.amount)+androidx.compose.ui.res.stringResource(R.string.text_65)+d.student(s.student_id)?.full_name){
        v.period=s.id
        v.show("view",p.id,money(p.amount),date(p.paid_day))
    }
}
@Composable fun Payments(d:Records,v:StayViewModel){
    Page(androidx.compose.ui.res.stringResource(R.string.text_62)){
        Action(androidx.compose.ui.res.stringResource(R.string.text_27)){v.period=0;v.show("pay",y=date(today()))}
        if(d.payments.isEmpty())Text(androidx.compose.ui.res.stringResource(R.string.text_66))
        d.payments.forEach { PaymentRow(d,v,it) }
    }
}
@Composable fun Debts(d:Records,v:StayViewModel,open:(Long)->Unit){
    var input by rememberSaveable { mutableStateOf(date(today())) }
    Page(androidx.compose.ui.res.stringResource(R.string.text_63)){
        Field(androidx.compose.ui.res.stringResource(R.string.text_67),input){input=it}
        val day=parseDay(input)
        if(day==null){Text(androidx.compose.ui.res.stringResource(R.string.text_68),color=MaterialTheme.colorScheme.error);return@Page}
        val rows=remember(d,day){ v.debt.debtorsOn(v.debt.balances(d.stays,d.payments,day)) }
        Metric(androidx.compose.ui.res.stringResource(R.string.text_69),money(rows.sumOf { it.value })+androidx.compose.ui.res.stringResource(R.string.text_20))
        Text(if(rows.isEmpty())androidx.compose.ui.res.stringResource(R.string.text_70) else androidx.compose.ui.res.stringResource(R.string.text_71))
        rows.forEach { (id,sum)->Entry(d.student(id)?.full_name.orEmpty()+"  •  "+money(sum)+androidx.compose.ui.res.stringResource(R.string.text_20)){open(id)} }
    }
}
