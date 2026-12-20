package ru.shkabarov.dorm

import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable fun Pick(title:String,id:Long,items:List<Pair<Long,String>>,onPick:(Long)->Unit){
    var expanded by remember { mutableStateOf(false) }
    Text(title)
    if(items.isEmpty()){Text("Нет доступных записей");return}
    Box {
        OutlinedButton({expanded=true}){Text(items.find { it.first==id }?.second?:"Выбрать")}
        DropdownMenu(expanded,{expanded=false}){
            items.forEach { (k,label)->DropdownMenuItem({Text(label)},{onPick(k);expanded=false}) }
        }
    }
}

@Composable fun Forms(v:StayViewModel,d:Records,back:()->Unit)=with(v){
    val title=when(form){
        "room"->if(key==0L)"Новая комната" else "Изменить комнату"
        "student"->if(key==0L)"Новый студент" else "Данные студента"
        "in"->"Заселение"
        "out"->"Выселить студента?"
        "view"->"Оплата № "+key
        "pay"->if(key==0L)"Новая оплата" else "Изменить оплату"
        else->"Удалить запись?"
    }
    AlertDialog(onDismissRequest={show("")},title={Text(title)},text={
        Column(Modifier.verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(8.dp)){
            Inputs(v,d)
            if(error.isNotBlank())Text(error,color=MaterialTheme.colorScheme.error)
        }
    },confirmButton={
        TextButton({submit(d,back)},enabled=!busy){
            Text(when(form){
                "view"->"Изменить сумму"
                "in","out"->"Подтвердить"
                "delRoom","delStudent","delPay"->"Удалить"
                else->"Сохранить"
            })
        }
    },dismissButton={TextButton({show("")},enabled=!busy){Text("Отмена")}})
}

@Composable fun Inputs(v:StayViewModel,d:Records)=with(v){
    when(form){
        "room"->{
            Field("Номер",a){a=it}
            Field("Вместимость",b){b=it}
        }
        "student"->{
            Field("Номер билета",a){a=it}
            Field("ФИО",b){b=it}
            Field("Группа",c){c=it}
        }
        "in"->{
            Text(date(today()))
            Pick("Студент",person,d.students.filter { d.resident(it.id)==null }.map { it.id to (it.full_name+" • "+it.card_no) }){person=it}
            Pick("Комната",room,d.rooms.filter { d.free(it)>0 }.map { it.id to (it.number+" • Свободно "+d.free(it)) }){room=it}
            Field("Тариф за сутки, ₽",a){a=it}
        }
        "out"->Text(a+"\nКомната "+d.room(d.stay(key)?.room_id?:0)?.number+"\nДата выезда "+date(today()))
        "pay","view","delPay"->PaymentInputs(v,d)
        else->Text(a)
    }
}

@Composable fun PaymentInputs(v:StayViewModel,d:Records)=with(v){
    val st=d.stay(period)
    if(key==0L){
        Pick("Заселение",period,d.stays.map { it.id to (d.student(it.student_id)?.full_name+" • "+periodTitle(d,it)) }){period=it}
        Field("Дата платежа",b){b=it}
    }else if(st!=null){
        Text(d.student(st.student_id)?.full_name.orEmpty())
        Text(periodTitle(d,st))
        Text(b)
    }
    if(form=="pay") Field("Сумма, ₽",a){a=it}
    else Text(a+" ₽")
    if(form=="view")TextButton({show("delPay",key,a,b)}){Text("Удалить оплату")}
}

