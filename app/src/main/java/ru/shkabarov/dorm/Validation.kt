package ru.shkabarov.dorm

fun StayViewModel.submit(d:Records,back:()->Unit){
    error=""
    when(form){
        "room"->{
            val count=b.trim().toIntOrNull()?:0
            if(a.isBlank()||count<=0)error="Введите номер и положительную целую вместимость"
            else commit { catalog.save(Room(key,a.trim(),count)) }
        }
        "student"->{
            if(listOf(a,b,c).any { it.isBlank() })error="Заполните билет, ФИО и группу"
            else commit { catalog.save(Student(key,a.trim(),b.trim(),c.trim())) }
        }
        "in"->{
            val rate=amount(a)
            if(person==0L||room==0L)error="Выберите студента и свободную комнату"
            else if(rate==null)error="Введите положительный тариф с точностью до копейки"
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
        stay==null->error="Выберите заселение"
        sum==null->error="Введите сумму больше нуля с точностью до копейки"
        day==null||day<stay.in_day||day>today()->error="Укажите дату от въезда до сегодняшнего дня"
        else->commit { payments.save(Payment(key,period,day,sum)) }
    }
}
