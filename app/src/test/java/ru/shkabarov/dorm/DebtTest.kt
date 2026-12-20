package ru.shkabarov.dorm

import org.junit.Assert.*
import org.junit.Test

class DebtTest {
    private val stay=Stay(1,1,1,10,13,10000)
    private val pay=Payment(1,1,12,20000)
    private val repo=DebtRepository()
    private fun balance(day:Long)=DebtCalculator.balanceOn(stay,listOf(pay),day)
    @Test fun beforeArrival()=assertEquals(0L,balance(9))
    @Test fun firstDay()=assertEquals(10000L,balance(10))
    @Test fun noFuturePayment()=assertEquals(20000L,balance(11))
    @Test fun paymentDay()=assertEquals(10000L,balance(12))
    @Test fun exitExcluded()=assertEquals(10000L,balance(13))
    @Test fun frozen()=assertEquals(10000L,balance(100))
    @Test fun sameDay()=assertEquals(0L,DebtCalculator.charge(stay.copy(out_day=10),11))
    @Test fun openStay()=assertEquals(40000L,DebtCalculator.charge(stay.copy(out_day=null),13))
    @Test fun otherStay()=assertEquals(30000L,DebtCalculator.balanceOn(stay,listOf(pay.copy(stay_id=2)),14))
    @Test fun overpaid()=assertEquals(-10000L,DebtCalculator.balanceOn(stay,listOf(pay,pay.copy(id=2)),15))
    @Test fun multipleStays()=assertEquals(20000L,repo.balances(listOf(stay,Stay(2,1,2,14,null,10000)),listOf(pay),14)[1L])
    @Test fun order()=assertEquals(listOf(3L,1L,2L),repo.debtorsOn(mapOf(2L to 1L,1L to 1L,3L to 2L)).map{it.key})
    @Test fun nonPositive()=assertTrue(repo.debtorsOn(mapOf(1L to 0L,2L to -1L)).isEmpty())
    @Test fun cent()=assertEquals(1L,amount("0,01"))
    @Test fun dot()=assertEquals(105L,amount("1.05"))
    @Test fun negative()=assertNull(amount("-10"))
    @Test fun zero()=assertNull(amount("0"))
    @Test fun precision()=assertNull(amount("1,234"))
    @Test fun invalidDay()=assertNull(parseDay("31.02.2026"))
    @Test fun leapDay()=assertEquals("29.02.2024",date(parseDay("29.02.2024")!!))
}
