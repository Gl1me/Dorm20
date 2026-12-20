package ru.shkabarov.dorm

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.ResolverStyle

val dateFormat:DateTimeFormatter=DateTimeFormatter.ofPattern("dd.MM.uuuu").withResolverStyle(ResolverStyle.STRICT)
fun today()=LocalDate.now().toEpochDay()
fun date(day:Long)=LocalDate.ofEpochDay(day).format(dateFormat)
fun parseDay(s:String)=runCatching { LocalDate.parse(s.trim(),dateFormat).toEpochDay() }.getOrNull()
fun money(value:Long)=java.math.BigDecimal.valueOf(value,2).toPlainString().replace('.',',')
fun amount(raw:String):Long? {
    val s=raw.trim().replace(',','.')
    if(!Regex("[0-9]{1,8}([.][0-9]{1,2})?").matches(s)) return null
    return s.toBigDecimal().movePointRight(2).longValueExact().takeIf { it>0 }
}

/** Начисляет до даты отчёта включительно и до выезда исключительно. */
object DebtCalculator {
    fun charge(stay:Stay,day:Long):Long {
        val end=minOf(day+1,stay.out_day?:day+1)
        return (end-stay.in_day).coerceAtLeast(0)*stay.rate
    }
    fun balanceOn(stay:Stay,payments:List<Payment>,day:Long)=charge(stay,day)-
        payments.filter { it.stay_id==stay.id && it.paid_day<=day }.sumOf { it.amount }
}
class DebtRepository {
    fun balances(stays:List<Stay>,payments:List<Payment>,day:Long):Map<Long,Long>{
        val paid=payments.filter { it.paid_day<=day }.groupBy { it.stay_id }
        return stays.groupBy { it.student_id }.mapValues { (_,items)->
            items.sumOf { DebtCalculator.balanceOn(it,paid[it.id].orEmpty(),day) }
        }
    }
    fun debtorsOn(values:Map<Long,Long>)=values.entries.filter { it.value>0 }
        .sortedWith(compareByDescending<Map.Entry<Long,Long>> { it.value }.thenBy { it.key })
}
