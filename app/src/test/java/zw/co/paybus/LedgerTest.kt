package zw.co.paybus

import org.junit.Assert.*
import org.junit.Test
import kotlin.random.Random

class LedgerTest {
    private val bread=Product("bread","Bread","Bakery",100,85,20)
    private val oil=Product("oil","Oil","Groceries",350,310,20)
    @Test fun cashSaleAndChangeCreditBalance(){val s=Ledger.sale(listOf(BasketLine(bread,1),BasketLine(oil,1)),listOf(Tender("USD cash",500)),true);assertEquals(450,s.total);assertEquals(395,s.cost);assertEquals(50,s.change);assertEquals(50,s.lines.first{it.account=="Customer credit"}.credit);Ledger.validate(s.lines)}
    @Test fun splitCurrencyRetainsCentPrecision(){val s=Ledger.sale(listOf(BasketLine(oil,1)),listOf(Tender("USD cash",100),Tender("ZiG cash",6700,"26.80")),false);assertEquals(350,s.total);assertEquals(0,s.change)}
    @Test fun decimalParsingAvoidsFloatingPoint(){assertEquals(29,Money.parse("0.29"));assertEquals(100001,Money.parse("1000.01"));assertEquals(100,Money.convert(2680,"26.80"));assertEquals(-100,Money.convert(-2680,"26.80"))}
    @Test fun roundingIsHalfUp(){assertEquals(1,Money.convert(1,"2"));assertEquals(2,Money.convert(3,"2"))}
    @Test fun invalidAmountsRejected(){listOf("-1","NaN","1.001","1e4","","999999999").forEach{v->assertThrows(IllegalArgumentException::class.java){Money.parse(v)}}}
    @Test fun underpaymentRejected(){assertThrows(IllegalArgumentException::class.java){Ledger.sale(listOf(BasketLine(oil,1)),listOf(Tender("USD cash",349)),false)}}
    @Test fun oversellingAndNegativeQuantitiesRejected(){for(q in listOf(-1,0,21))assertThrows(IllegalArgumentException::class.java){Ledger.sale(listOf(BasketLine(bread,q)),listOf(Tender("USD cash",5000)),false)}}
    @Test fun electronicOverpaymentCannotCreateCash(){assertThrows(IllegalArgumentException::class.java){Ledger.sale(listOf(BasketLine(bread,1)),listOf(Tender("Card demo",200)),false)}}
    @Test fun unbalancedJournalRejected(){assertThrows(IllegalArgumentException::class.java){Ledger.validate(listOf(JournalLine("Cash",100),JournalLine("Sales",credit=99)))}}
    @Test fun thousandMixedSalesConserveMoney(){val random=Random(42);repeat(1000){val price=random.nextLong(1,100000);val qty=random.nextInt(1,100);val p=Product("x","Item","Test",price,price/2,100);val total=price*qty;val cash=random.nextLong(0,total+1);val remainder=total-cash;val change=random.nextLong(0,1000);val tenders=mutableListOf<Tender>();if(cash+change>0)tenders+=Tender("USD cash",cash+change);if(remainder>0)tenders+=Tender("EcoCash record",remainder);val plan=Ledger.sale(listOf(BasketLine(p,qty)),tenders,it%2==0);assertEquals(total,plan.total);assertEquals(change,plan.change);Ledger.validate(plan.lines)}}
}
