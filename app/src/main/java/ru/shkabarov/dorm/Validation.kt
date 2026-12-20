package ru.shkabarov.dorm

fun StayViewModel.submit(d:Records,back:()->Unit){
    error=""
    when(form){
        "room"->{
            val count=b.trim().toIntOrNull()?:0
            if(a.isBlank()||count<=0)error=getApplication<android.app.Application>().getString(R.string.text_80)
            else commit { catalog.save(Room(key,a.trim(),count)) }
        }
        "student"->{
            if(listOf(a,b,c).any { it.isBlank() })error=getApplication<android.app.Application>().getString(R.string.text_81)
            else commit { catalog.save(Student(key,a.trim(),b.trim(),c.trim())) }
        }
        "in"->{
            val rate=amount(a)
            if(person==0L||room==0L)error=getApplication<android.app.Application>().getString(R.string.text_82)
            else if(rate==null)error=getApplication<android.app.Application>().getString(R.string.text_83)
            else commit { stayRepo.checkIn(person,room,rate) }
        }
        "out"->commit { stayRepo.checkOut(key) }
        "view"->show("pay",key,a,b)
        "pay"->savePayment(d)
        "delRoom"->commit(back){catalog.remove(requireNotNull(d.room(key)))}
        "delStudent"->commit(back){catalog.remove(requireNotNull(d.student(key)))}
        "delPay"->commit { payments.deleteConfirmed(d.payments.first { it.id==key }) }
    }
}

private fun StayViewModel.savePayment(d:Records){
    val sum=amount(a)
    val day=parseDay(b)
    val stay=d.stay(period)
    when {
        stay==null->error=getApplication<android.app.Application>().getString(R.string.text_84)
        sum==null->error=getApplication<android.app.Application>().getString(R.string.text_85)
        day==null||day<stay.in_day||day>today()->error=getApplication<android.app.Application>().getString(R.string.text_86)
        else->commit { payments.save(Payment(key,period,day,sum)) }
    }
}
