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
    if(items.isEmpty()){Text(androidx.compose.ui.res.stringResource(R.string.text_28));return}
    Box {
        OutlinedButton({expanded=true}){Text(items.find { it.first==id }?.second?:androidx.compose.ui.res.stringResource(R.string.text_29))}
        DropdownMenu(expanded,{expanded=false}){
            items.forEach { (k,label)->DropdownMenuItem({Text(label)},{onPick(k);expanded=false}) }
        }
    }
}

@Composable fun Forms(v:StayViewModel,d:Records,back:()->Unit)=with(v){
    val title=when(form){
        "room"->if(key==0L)androidx.compose.ui.res.stringResource(R.string.text_30) else androidx.compose.ui.res.stringResource(R.string.text_31)
        "student"->if(key==0L)androidx.compose.ui.res.stringResource(R.string.text_32) else androidx.compose.ui.res.stringResource(R.string.text_33)
        "in"->androidx.compose.ui.res.stringResource(R.string.text_34)
        "out"->androidx.compose.ui.res.stringResource(R.string.text_35)
        "view"->androidx.compose.ui.res.stringResource(R.string.text_36)+key
        "pay"->if(key==0L)androidx.compose.ui.res.stringResource(R.string.text_37) else androidx.compose.ui.res.stringResource(R.string.text_38)
        else->androidx.compose.ui.res.stringResource(R.string.text_39)
    }
    AlertDialog(onDismissRequest={show("")},title={Text(title)},text={
        Column(Modifier.verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(8.dp)){
            Inputs(v,d)
            if(error.isNotBlank())Text(error,color=MaterialTheme.colorScheme.error)
        }
    },confirmButton={
        TextButton({submit(d,back)},enabled=!busy){
            Text(when(form){
                "view"->androidx.compose.ui.res.stringResource(R.string.text_40)
                "in","out"->androidx.compose.ui.res.stringResource(R.string.text_41)
                "delRoom","delStudent","delPay"->androidx.compose.ui.res.stringResource(R.string.text_42)
                else->androidx.compose.ui.res.stringResource(R.string.text_43)
            })
        }
    },dismissButton={TextButton({show("")},enabled=!busy){Text(androidx.compose.ui.res.stringResource(R.string.text_44))}})
}

@Composable fun Inputs(v:StayViewModel,d:Records)=with(v){
    when(form){
        "room"->{
            Field(androidx.compose.ui.res.stringResource(R.string.text_45),a){a=it}
            Field(androidx.compose.ui.res.stringResource(R.string.text_46),b){b=it}
        }
        "student"->{
            Field(androidx.compose.ui.res.stringResource(R.string.text_47),a){a=it}
            Field(androidx.compose.ui.res.stringResource(R.string.text_48),b){b=it}
            Field(androidx.compose.ui.res.stringResource(R.string.text_49),c){c=it}
        }
        "in"->{
            Text(date(today()))
            Pick(androidx.compose.ui.res.stringResource(R.string.text_50),person,d.students.filter { d.resident(it.id)==null }.map { it.id to (it.full_name+" • "+it.card_no) }){person=it}
            Pick(androidx.compose.ui.res.stringResource(R.string.text_51),room,d.rooms.filter { d.free(it)>0 }.map { it.id to (it.number+androidx.compose.ui.res.stringResource(R.string.text_52)+d.free(it)) }){room=it}
            Field(androidx.compose.ui.res.stringResource(R.string.text_53),a){a=it}
        }
        "out"->Text(a+androidx.compose.ui.res.stringResource(R.string.text_54)+d.room(d.stay(key)?.room_id?:0)?.number+androidx.compose.ui.res.stringResource(R.string.text_55)+date(today()))
        "pay","view","delPay"->PaymentInputs(v,d)
        else->Text(a)
    }
}

@Composable fun PaymentInputs(v:StayViewModel,d:Records)=with(v){
    val st=d.stay(period)
    if(key==0L){
        Pick(androidx.compose.ui.res.stringResource(R.string.text_34),period,d.stays.map { it.id to (d.student(it.student_id)?.full_name+" • "+periodTitle(d,it)) }){period=it}
        Field(androidx.compose.ui.res.stringResource(R.string.text_56),b){b=it}
    }else if(st!=null){
        Text(d.student(st.student_id)?.full_name.orEmpty())
        Text(periodTitle(d,st))
        Text(b)
    }
    if(form=="pay") Field(androidx.compose.ui.res.stringResource(R.string.text_57),a){a=it}
    else Text(a+androidx.compose.ui.res.stringResource(R.string.text_20))
    if(form=="view")TextButton({show("delPay",key,a,b)}){Text(androidx.compose.ui.res.stringResource(R.string.text_58))}
}

