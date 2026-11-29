package zw.co.paybus

import java.math.BigDecimal
import java.math.RoundingMode
import java.security.MessageDigest
import java.util.Locale

object Money {
    fun parse(value: String): Long {
        require(value.matches(Regex("[0-9]{1,8}(\\.[0-9]{1,2})?"))) { "Enter an amount with up to two decimal places" }
        return BigDecimal(value).movePointRight(2).longValueExact()
    }
    fun usd(cents: Long) = String.format(Locale.US, "$%,.2f", cents / 100.0)
    fun decimal(cents: Long) = BigDecimal.valueOf(cents, 2).toPlainString()
    fun convert(zig: Long, rate: String): Long {
        val r = BigDecimal(rate)
        require(r > BigDecimal.ZERO && r <= BigDecimal("100000")) { "Enter a valid exchange rate" }
        return BigDecimal(zig).divide(r, 0, RoundingMode.HALF_UP).longValueExact()
    }
}
fun sha256(value: String) = MessageDigest.getInstance("SHA-256").digest(value.toByteArray(Charsets.UTF_8)).joinToString("") { "%02x".format(it) }
data class Product(val id: String, val name: String, val category: String, val price: Long, val cost: Long, val stock: Int)
data class BasketLine(val product: Product, val quantity: Int)
data class Tender(val method: String, val amount: Long, val rate: String = "26.80", val phone: String = "") {
    val base: Long get() = if (method == "ZiG cash") Money.convert(amount, rate) else amount
    val account: String get() = when (method) { "USD cash" -> "Cash USD"; "ZiG cash" -> "Cash ZiG"; "Shop credit" -> "Customer credit"; "EcoCash record" -> "EcoCash"; "Card demo" -> "Card receivable"; else -> error("Unknown payment method") }
}
data class JournalLine(val account: String, val debit: Long = 0, val credit: Long = 0)
data class SalePlan(val total: Long, val cost: Long, val change: Long, val lines: List<JournalLine>)
object Ledger {
    fun validate(lines: List<JournalLine>) {
        require(lines.all { it.debit >= 0 && it.credit >= 0 && (it.debit == 0L || it.credit == 0L) }) { "Invalid journal line" }
        require(lines.sumOf { it.debit } == lines.sumOf { it.credit }) { "Journal does not balance" }
    }
    fun sale(basket: List<BasketLine>, tenders: List<Tender>, creditChange: Boolean): SalePlan {
        require(basket.isNotEmpty()) { "Add a product first" }
        require(basket.map { it.product.id }.distinct().size == basket.size) { "Duplicate product" }
        require(basket.all { it.quantity in 1..it.product.stock }) { "Not enough stock" }
        require(tenders.isNotEmpty() && tenders.all { it.amount > 0 && it.base > 0 }) { "Enter a payment" }
        val total = basket.sumOf { Math.multiplyExact(it.product.price, it.quantity.toLong()) }
        val cost = basket.sumOf { Math.multiplyExact(it.product.cost, it.quantity.toLong()) }
        val change = tenders.sumOf { it.base } - total
        require(change >= 0) { "Payment is short by ${Money.usd(-change)}" }
        require(change <= tenders.filter { it.method == "USD cash" }.sumOf { it.amount }) { "Overpayment must come from USD cash" }
        val lines = tenders.map { JournalLine(it.account, debit = it.base) }.toMutableList()
        lines += JournalLine("Sales", credit = total)
        if (change > 0) lines += JournalLine(if (creditChange) "Customer credit" else "Cash USD", credit = change)
        lines += JournalLine("Cost of sales", debit = cost)
        lines += JournalLine("Inventory", credit = cost)
        validate(lines)
        return SalePlan(total, cost, change, lines)
    }
}
