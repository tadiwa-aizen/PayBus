package zw.co.paybus

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

data class Entry(val id: String, val seq: Long, val type: String, val time: Long, val actor: String, val payload: JSONObject, val hash: String, val synced: Boolean)
data class ShopState(val products: List<Product>, val balances: Map<String, Long>, val credits: Map<String, Long>, val entries: List<Entry>, val shift: String?, val zig: Long, val pending: Int)

class Store(context: Context, name: String = "paybus.db") : SQLiteOpenHelper(context, name, null, 1) {
    init { setWriteAheadLoggingEnabled(true) }
    override fun onConfigure(db: SQLiteDatabase) { db.setForeignKeyConstraintsEnabled(true) }
    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("CREATE TABLE products(id TEXT PRIMARY KEY,name TEXT NOT NULL,category TEXT NOT NULL,price INTEGER NOT NULL CHECK(price>0),cost INTEGER NOT NULL CHECK(cost>=0),stock INTEGER NOT NULL CHECK(stock>=0))")
        db.execSQL("CREATE TABLE balances(account TEXT PRIMARY KEY,amount INTEGER NOT NULL)")
        db.execSQL("CREATE TABLE credits(id TEXT PRIMARY KEY,amount INTEGER NOT NULL CHECK(amount>=0),phone TEXT NOT NULL)")
        db.execSQL("CREATE TABLE meta(key TEXT PRIMARY KEY,value TEXT NOT NULL)")
        db.execSQL("CREATE TABLE events(seq INTEGER PRIMARY KEY AUTOINCREMENT,id TEXT NOT NULL UNIQUE,type TEXT NOT NULL,time INTEGER NOT NULL,actor TEXT NOT NULL,payload TEXT NOT NULL,previous TEXT NOT NULL,hash TEXT NOT NULL)")
        db.execSQL("CREATE TABLE outbox(id TEXT PRIMARY KEY REFERENCES events(id),synced INTEGER NOT NULL DEFAULT 0)")
        db.execSQL("CREATE TRIGGER immutable_event_update BEFORE UPDATE ON events BEGIN SELECT RAISE(ABORT,'Events are immutable'); END")
        db.execSQL("CREATE TRIGGER immutable_event_delete BEFORE DELETE ON events BEGIN SELECT RAISE(ABORT,'Events are immutable'); END")
        db.execSQL("INSERT INTO meta VALUES('device',?)", arrayOf(UUID.randomUUID().toString()))
        val products = listOf(
            Product("bread", "Proton white loaf", "Bakery", 100, 85, 30),
            Product("oil", "Cooking oil 2L", "Groceries", 350, 310, 24),
            Product("meal", "Roller meal 10kg", "Groceries", 650, 560, 20),
            Product("sugar", "Brown sugar 2kg", "Groceries", 280, 230, 25),
            Product("milk", "Fresh milk 500ml", "Dairy", 90, 72, 20),
            Product("eggs", "Eggs · each", "Dairy", 20, 15, 60),
            Product("coke", "Coca-Cola 500ml", "Drinks", 100, 78, 36),
            Product("water", "Still water 500ml", "Drinks", 50, 30, 30),
            Product("rice", "Rice 2kg", "Groceries", 320, 265, 20),
            Product("soap", "Sunlight soap", "Household", 130, 102, 15),
            Product("maheu", "Pfuko maheu", "Drinks", 60, 45, 24),
            Product("maputi", "Maputi", "Snacks", 25, 15, 40))
        products.forEach { db.execSQL("INSERT INTO products VALUES(?,?,?,?,?,?)", arrayOf(it.id,it.name,it.category,it.price,it.cost,it.stock)) }
        val stock = products.sumOf { it.cost * it.stock }
        append(db, "opening", "Owner", JSONObject().put("memo", "Demo opening balances"), listOf(JournalLine("Inventory",stock),JournalLine("Cash USD",2000),JournalLine("Capital",credit=stock+2000)))
        setMeta(db,"zig","0")
    }
    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) { error("Migration required; never discard merchant records") }
    private fun meta(db: SQLiteDatabase, key: String): String? = db.rawQuery("SELECT value FROM meta WHERE key=?", arrayOf(key)).use { if(it.moveToFirst()) it.getString(0) else null }
    private fun setMeta(db: SQLiteDatabase, key: String, value: String) { db.execSQL("INSERT OR REPLACE INTO meta VALUES(?,?)", arrayOf(key,value)) }
    fun deviceId() = meta(readableDatabase,"device")!!
    private fun balance(db: SQLiteDatabase, account: String) = db.rawQuery("SELECT amount FROM balances WHERE account=?", arrayOf(account)).use { if(it.moveToFirst()) it.getLong(0) else 0L }
    private fun credit(db: SQLiteDatabase, phone: String) = db.rawQuery("SELECT amount FROM credits WHERE id=?", arrayOf(SecretVault.lookup(phone))).use { if(it.moveToFirst()) it.getLong(0) else 0L }
    private fun adjustCredit(db: SQLiteDatabase, phone: String, delta: Long) { db.execSQL("INSERT OR REPLACE INTO credits VALUES(?,?,?)", arrayOf(SecretVault.lookup(phone),credit(db,phone)+delta,SecretVault.seal(phone))) }
    private fun phone(value: String): String { val p=value.filter { it.isDigit() }; require(p.length in 9..15) { "Enter a valid customer phone number" }; return p }
    private fun <T> transaction(block: (SQLiteDatabase)->T): T { val db=writableDatabase; db.beginTransaction(); try { val result=block(db); db.setTransactionSuccessful(); return result } finally { db.endTransaction() } }
    private fun append(db: SQLiteDatabase, type: String, actor: String, payload: JSONObject, lines: List<JournalLine>, id: String = UUID.randomUUID().toString()): String {
        Ledger.validate(lines)
        val json = JSONArray(); lines.forEach { json.put(JSONObject().put("account",it.account).put("debit",it.debit).put("credit",it.credit)); db.execSQL("INSERT OR REPLACE INTO balances VALUES(?,?)", arrayOf(it.account,balance(db,it.account)+it.debit-it.credit)) }
        payload.put("journal",json)
        val previous=db.rawQuery("SELECT hash FROM events ORDER BY seq DESC LIMIT 1",null).use { if(it.moveToFirst()) it.getString(0) else "GENESIS" }
        val time=System.currentTimeMillis(); val raw=payload.toString(); val hash=sha256("$previous|$id|$type|$time|$actor|$raw")
        db.execSQL("INSERT INTO events(id,type,time,actor,payload,previous,hash) VALUES(?,?,?,?,?,?,?)",arrayOf(id,type,time,actor,raw,previous,hash))
        db.execSQL("INSERT INTO outbox(id) VALUES(?)",arrayOf(id)); return id
    }
    fun authenticate(pin: String): String? {
        val db=writableDatabase
        val until=meta(db,"lockedUntil")?.toLongOrNull() ?: 0
        require(System.currentTimeMillis()>=until) { "Too many attempts. Try again in one minute." }
        val role=when { sha256(pin)==sha256("1234")->"Owner"; sha256(pin)==sha256("1111")->"Cashier"; else->null }
        if(role==null) { val n=(meta(db,"attempts")?.toIntOrNull()?:0)+1; setMeta(db,"attempts",n.toString()); if(n>=5) {setMeta(db,"lockedUntil",(System.currentTimeMillis()+60000).toString());setMeta(db,"attempts","0")} } else setMeta(db,"attempts","0")
        return role
    }
    fun state(): ShopState {
        val db=readableDatabase
        val products=mutableListOf<Product>(); db.rawQuery("SELECT * FROM products ORDER BY name",null).use { while(it.moveToNext()) products+=Product(it.getString(0),it.getString(1),it.getString(2),it.getLong(3),it.getLong(4),it.getInt(5)) }
        fun map(table: String): Map<String,Long> { val m=mutableMapOf<String,Long>();db.rawQuery("SELECT * FROM $table",null).use {while(it.moveToNext()) m[if(table=="credits")SecretVault.open(it.getString(2))else it.getString(0)]=it.getLong(1)};return m }
        val entries=mutableListOf<Entry>();db.rawQuery("SELECT e.id,e.seq,e.type,e.time,e.actor,e.payload,e.hash,o.synced FROM events e JOIN outbox o ON e.id=o.id ORDER BY e.seq DESC",null).use {while(it.moveToNext()) entries+=Entry(it.getString(0),it.getLong(1),it.getString(2),it.getLong(3),it.getString(4),JSONObject(it.getString(5)),it.getString(6),it.getInt(7)==1)}
        return ShopState(products,map("balances"),map("credits"),entries,meta(db,"shift"),meta(db,"zig")?.toLong()?:0,entries.count{!it.synced})
    }
    fun openShift(actor: String) = transaction { db -> require(meta(db,"shift")==null) { "A shift is already open" };setMeta(db,"shift",actor);append(db,"shift_open",actor,JSONObject().put("memo","Shift opened"),emptyList()) }
    fun sell(actor: String, quantities: Map<String,Int>, tenders: List<Tender>, changePhone: String?, requestId: String): String = transaction { db ->
        val requestDigest=sha256(quantities.toSortedMap().toString()+"|"+tenders.toString()+"|"+changePhone)
        db.rawQuery("SELECT id,payload FROM events WHERE id=?",arrayOf(requestId)).use { if(it.moveToFirst()) {require(JSONObject(it.getString(1)).optString("requestDigest")==requestDigest){"This sale ID already belongs to a different request"};return@transaction it.getString(0)} }
        require(meta(db,"shift")!=null) { "Open a shift before selling" }
        val products=state().products.associateBy {it.id}; val basket=quantities.map { BasketLine(requireNotNull(products[it.key]),it.value) }
        val plan=Ledger.sale(basket,tenders,changePhone!=null)
        val used=mutableMapOf<String,Long>()
        tenders.filter {it.method=="Shop credit"}.forEach { val p=phone(it.phone);used[p]=(used[p]?:0)+it.amount }
        used.forEach { (p,amt)->require(credit(db,p)>=amt){"Not enough shop credit"};adjustCredit(db,p,-amt) }
        if(plan.change>0 && changePhone!=null) adjustCredit(db,phone(changePhone),plan.change)
        val items=JSONArray();basket.forEach { db.execSQL("UPDATE products SET stock=stock-? WHERE id=?",arrayOf(it.quantity,it.product.id));items.put(JSONObject().put("id",it.product.id).put("name",it.product.name).put("qty",it.quantity).put("price",it.product.price).put("cost",it.product.cost)) }
        val payments=JSONArray(); tenders.forEach { payments.put(JSONObject().put("method",it.method).put("amount",it.amount).put("base",it.base).put("rate",it.rate)); if(it.method=="ZiG cash")setMeta(db,"zig",((meta(db,"zig")?.toLong()?:0)+it.amount).toString()) }
        append(db,"sale",actor,JSONObject().put("requestDigest",requestDigest).put("total",plan.total).put("cost",plan.cost).put("change",plan.change).put("creditChange",changePhone!=null).put("items",items).put("tenders",payments).put("memo","Sale · ${basket.sumOf{it.quantity}} items"),plan.lines,requestId)
    }
    fun receive(actor: String, productId: String, qty: Int, cost: Long, price: Long) = transaction { db ->
        require(actor=="Owner"){"Owner access required"};require(qty in 1..10000 && cost>=0 && price>0){"Check quantity, cost and price"}
        val p=state().products.first{it.id==productId};val value=Math.multiplyExact(qty.toLong(),cost)
        // Keep inventory valuation exact: allocate any weighted-average rounding to a named adjustment account.
        val oldValue=p.cost*p.stock; val avg=(oldValue+value+(p.stock+qty)/2)/(p.stock+qty);val rounded=avg*(p.stock+qty);val adjustment=rounded-oldValue-value
        db.execSQL("UPDATE products SET stock=stock+?,cost=?,price=? WHERE id=?",arrayOf(qty,avg,price,productId))
        val lines=mutableListOf(JournalLine("Inventory",value),JournalLine("Supplier payable",credit=value))
        if(adjustment>0){lines+=JournalLine("Inventory",adjustment);lines+=JournalLine("Stock rounding",credit=adjustment)}
        if(adjustment<0){lines+=JournalLine("Stock rounding",-adjustment);lines+=JournalLine("Inventory",credit=-adjustment)}
        append(db,"receive",actor,JSONObject().put("memo","Received $qty × ${p.name} on supplier credit").put("total",value),lines)
    }
    fun createProduct(actor:String,name:String,category:String,price:Long,cost:Long) = transaction { db ->
        require(actor=="Owner"){"Owner access required"};require(name.trim().length in 2..80 && price>0 && cost>=0){"Enter a product name and valid price"}
        val id=UUID.randomUUID().toString();db.execSQL("INSERT INTO products VALUES(?,?,?,?,?,0)",arrayOf(id,name.trim(),category.ifBlank{"Other"},price,cost))
        append(db,"product_created",actor,JSONObject().put("memo","Added product: ${name.trim()}").put("productId",id),emptyList())
    }
    fun waste(actor: String, productId: String, qty: Int, reason: String) = transaction { db ->
        require(actor=="Owner"){"Owner access required"};val p=state().products.first{it.id==productId};require(qty in 1..p.stock && reason.isNotBlank()){ "Check quantity and give a reason" }
        db.execSQL("UPDATE products SET stock=stock-? WHERE id=?",arrayOf(qty,productId));append(db,"waste",actor,JSONObject().put("memo","$qty × ${p.name}: $reason"),listOf(JournalLine("Waste",p.cost*qty),JournalLine("Inventory",credit=p.cost*qty)))
    }
    fun expense(actor: String, amount: Long, memo: String) = transaction { db ->
        require(actor=="Owner"){"Owner access required"};require(amount>0 && amount<=balance(db,"Cash USD") && memo.isNotBlank()){ "Enter a description and an amount within available USD cash" }
        append(db,"expense",actor,JSONObject().put("memo",memo).put("total",amount),listOf(JournalLine("Expenses",amount),JournalLine("Cash USD",credit=amount)))
    }
    fun refund(actor: String, saleId: String) = transaction { db ->
        require(actor=="Owner"){"Owner access required"};require(meta(db,"shift")!=null){"Open a shift before refunding"}
        val s=state(); require(s.entries.none {it.type=="refund" && it.payload.optString("saleId")==saleId}){"Sale already refunded"}
        val e=s.entries.first{it.id==saleId && it.type=="sale"};val total=e.payload.getLong("total");val cost=e.payload.getLong("cost")
        require(balance(db,"Cash USD")>=total){"Not enough USD cash to refund"}
        val items=e.payload.getJSONArray("items");var inventoryIncrease=0L
        for(i in 0 until items.length()){val item=items.getJSONObject(i);val p=s.products.first{it.id==item.getString("id")};val qty=item.getInt("qty");inventoryIncrease+=p.cost*qty;db.execSQL("UPDATE products SET stock=stock+? WHERE id=?",arrayOf(qty,p.id))}
        val lines=mutableListOf(JournalLine("Sales",total),JournalLine("Cash USD",credit=total),JournalLine("Inventory",inventoryIncrease),JournalLine("Cost of sales",credit=cost))
        val d=inventoryIncrease-cost;if(d>0)lines+=JournalLine("Stock rounding",credit=d);if(d<0)lines+=JournalLine("Stock rounding",-d)
        append(db,"refund",actor,JSONObject().put("saleId",saleId).put("total",total).put("memo","Full refund in USD cash · sale #${e.seq}"),lines)
    }
    fun cashUp(actor: String, usd: Long, zig: Long, rate: String): String = transaction { db ->
        require(meta(db,"shift")!=null){"No open shift"};require(usd>=0 && zig>=0)
        val expectedU=balance(db,"Cash USD");val expectedZ=meta(db,"zig")?.toLong()?:0
        val deltaU=usd-expectedU; val deltaZ=Money.convert(zig-expectedZ,rate)
        val lines=mutableListOf<JournalLine>()
        for((account,delta) in listOf("Cash USD" to deltaU,"Cash ZiG" to deltaZ)) { if(delta>0){lines+=JournalLine(account,delta);lines+=JournalLine("Cash variance",credit=delta)};if(delta<0){lines+=JournalLine("Cash variance",-delta);lines+=JournalLine(account,credit=-delta)} }
        setMeta(db,"zig",zig.toString());db.execSQL("DELETE FROM meta WHERE key='shift'")
        append(db,"cash_up",actor,JSONObject().put("memo","Blind cash-up").put("countedUsd",usd).put("expectedUsd",expectedU).put("countedZig",zig).put("expectedZig",expectedZ).put("rate",rate).put("variance",deltaU+deltaZ),lines)
    }
    fun verify(): Boolean {
        var previous="GENESIS";var ok=true
        readableDatabase.rawQuery("SELECT id,type,time,actor,payload,previous,hash FROM events ORDER BY seq",null).use { while(it.moveToNext()){ val expected=sha256("$previous|${it.getString(0)}|${it.getString(1)}|${it.getLong(2)}|${it.getString(3)}|${it.getString(4)}");if(it.getString(5)!=previous || it.getString(6)!=expected)ok=false;previous=it.getString(6) } }
        return ok && state().balances.values.sum()==0L
    }
    fun pending(): JSONArray {
        val out=JSONArray();readableDatabase.rawQuery("SELECT e.id,e.type,e.time,e.actor,e.payload,e.previous,e.hash,e.seq FROM events e JOIN outbox o ON e.id=o.id WHERE o.synced=0 ORDER BY e.seq LIMIT 100",null).use { while(it.moveToNext())out.put(JSONObject().put("id",it.getString(0)).put("type",it.getString(1)).put("time",it.getLong(2)).put("actor",it.getString(3)).put("payload",it.getString(4)).put("previous",it.getString(5)).put("hash",it.getString(6)).put("seq",it.getLong(7))) };return out
    }
    fun acknowledge(ids: List<String>) = transaction { db -> ids.forEach {db.execSQL("UPDATE outbox SET synced=1 WHERE id=?",arrayOf(it))} }
    fun csv(): String {
        fun q(s:String)="\""+s.replace("\"","\"\"")+"\""
        val rows=mutableListOf("Entry,Date,Type,Account,Debit USD,Credit USD,Description,Hash")
        state().entries.reversed().forEach { e ->val lines=e.payload.getJSONArray("journal");for(i in 0 until lines.length()){val l=lines.getJSONObject(i);rows+=listOf(e.seq.toString(),java.time.Instant.ofEpochMilli(e.time).toString(),e.type,l.getString("account"),Money.decimal(l.getLong("debit")),Money.decimal(l.getLong("credit")),e.payload.optString("memo"),e.hash).joinToString(","){q(if(it.startsWith("=")||it.startsWith("+")||it.startsWith("@")) "'$it" else it)}} };return rows.joinToString("\r\n")
    }
}
