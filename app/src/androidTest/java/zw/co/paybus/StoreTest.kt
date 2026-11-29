package zw.co.paybus

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.*
import org.junit.Assert.*
import org.junit.runner.RunWith
import java.util.UUID

@RunWith(AndroidJUnit4::class)
class StoreTest {
    private val context=InstrumentationRegistry.getInstrumentation().targetContext
    private lateinit var store:Store
    private lateinit var name:String
    @Before fun setup(){name="test-${UUID.randomUUID()}.db";store=Store(context,name);store.openShift("Owner")}
    @After fun teardown(){store.close();context.deleteDatabase(name)}
    private fun sale(amount:Long=500,id:String=UUID.randomUUID().toString())=store.sell("Cashier",mapOf("bread" to 1,"oil" to 1),listOf(Tender("USD cash",amount)),"0772555014",id)
    @Test fun offlineSaleSurvivesDatabaseReopen(){sale();val count=store.state().entries.size;store.close();store=Store(context,name);val s=store.state();assertEquals(count,s.entries.size);assertEquals(29,s.products.first{it.id=="bread"}.stock);assertEquals(23,s.products.first{it.id=="oil"}.stock);assertEquals(50L,s.credits["0772555014"]);assertEquals(2500L,s.balances["Cash USD"]);assertEquals(count,s.pending);assertTrue(store.verify())}
    @Test fun retryingSameSaleCannotDuplicateStockOrMoney(){val id=UUID.randomUUID().toString();sale(id=id);val before=store.state();sale(id=id);val after=store.state();assertEquals(before.products,after.products);assertEquals(before.balances,after.balances);assertEquals(before.entries.size,after.entries.size)}
    @Test fun failedSaleRollsBackAllEffects(){val before=store.state();assertThrows(IllegalArgumentException::class.java){sale(400)};val after=store.state();assertEquals(before.products,after.products);assertEquals(before.balances,after.balances);assertEquals(before.entries.size,after.entries.size)}
    @Test fun creditCannotBeSpentTwiceWithinSplitPayment(){sale();val before=store.state();assertThrows(IllegalArgumentException::class.java){store.sell("Cashier",mapOf("bread" to 1),listOf(Tender("Shop credit",50,phone="0772555014"),Tender("Shop credit",50,phone="0772555014")),null,UUID.randomUUID().toString())};assertEquals(before.credits,store.state().credits)}
    @Test fun creditRedemptionAndRefundPreserveBooks(){sale();store.sell("Cashier",mapOf("water" to 1),listOf(Tender("Shop credit",50,phone="0772555014")),null,UUID.randomUUID().toString());assertEquals(0L,store.state().credits["0772555014"]);val id=store.state().entries.first{it.type=="sale"}.id;store.refund("Owner",id);assertTrue(store.verify());assertThrows(IllegalArgumentException::class.java){store.refund("Owner",id)}}
    @Test fun blindCashupPostsVarianceAndClosesShift(){sale();store.cashUp("Cashier",2490,0,"26.80");val s=store.state();assertNull(s.shift);assertEquals(10L,s.balances["Cash variance"]);assertEquals(2490L,s.balances["Cash USD"]);assertTrue(store.verify());assertThrows(IllegalArgumentException::class.java){sale()}}
    @Test fun mixedCurrencyCashupKeepsNativeZig(){store.sell("Cashier",mapOf("oil" to 1),listOf(Tender("USD cash",100),Tender("ZiG cash",6700,"26.80")),null,UUID.randomUUID().toString());store.cashUp("Cashier",2100,6432,"26.80");val s=store.state();assertEquals(6432,s.zig);assertEquals(10L,s.balances["Cash variance"]);assertTrue(store.verify())}
    @Test fun stockReceiptRoundingAndRefundStayConsistent(){val id=sale();store.receive("Owner","oil",7,333,400);store.refund("Owner",id);val s=store.state();assertEquals(s.products.sumOf{it.cost*it.stock},s.balances["Inventory"]);assertTrue(store.verify())}
    @Test fun cashierCannotPerformOwnerMutations(){assertThrows(IllegalArgumentException::class.java){store.expense("Cashier",100,"Transport")};assertThrows(IllegalArgumentException::class.java){store.receive("Cashier","bread",1,85,100)};assertThrows(IllegalArgumentException::class.java){store.waste("Cashier","bread",1,"Stale")}}
    @Test fun wasteAndExpenseStayBalanced(){store.waste("Owner","bread",2,"Stale");store.expense("Owner",100,"Transport");assertEquals(170L,store.state().balances["Waste"]);assertTrue(store.verify())}
    @Test fun databaseRejectsEditingOrDeletingEvents(){assertThrows(android.database.sqlite.SQLiteException::class.java){store.writableDatabase.execSQL("UPDATE events SET actor='Intruder'")};assertThrows(android.database.sqlite.SQLiteException::class.java){store.writableDatabase.execSQL("DELETE FROM events")};assertTrue(store.verify())}
    @Test fun acknowledgementDoesNotMutateLedger(){sale();val before=store.state();val ids=before.entries.map{it.id};store.acknowledge(ids);store.acknowledge(ids);assertEquals(0,store.state().pending);assertEquals(before.entries.map{it.hash},store.state().entries.map{it.hash});assertTrue(store.verify())}
    @Test fun pinLockoutAndRoleSelection(){assertEquals("Owner",store.authenticate("1234"));assertEquals("Cashier",store.authenticate("1111"));repeat(5){assertNull(store.authenticate("9999"))};assertThrows(IllegalArgumentException::class.java){store.authenticate("1234")}}
    @Test fun serverRoundTripAndReplay(){val id=sale();val n=SyncClient.send(store,"http://10.0.2.2:8787","paybus-local-test");assertTrue(n>=3);assertEquals(0,store.state().pending);store.writableDatabase.execSQL("UPDATE outbox SET synced=0");val replay=SyncClient.send(store,"http://10.0.2.2:8787","paybus-local-test");assertEquals(n,replay);assertEquals(0,store.state().pending);assertEquals(1,store.state().entries.count{it.id==id})}
    @Test fun conflictingSaleRetryRejected(){val id=UUID.randomUUID().toString();sale(id=id);assertThrows(IllegalArgumentException::class.java){sale(amount=600,id=id)};assertTrue(store.verify())}
    @Test fun customerPhoneIsEncryptedAtRest(){sale();store.readableDatabase.rawQuery("SELECT id,phone FROM credits",null).use{assertTrue(it.moveToFirst());assertNotEquals("0772555014",it.getString(0));assertNotEquals("0772555014",it.getString(1));assertEquals("0772555014",SecretVault.open(it.getString(1)))};assertEquals("secret",SecretVault.open(SecretVault.seal("secret")))}
    @Test fun newProductCanBeReceivedAndSold(){store.createProduct("Owner","Test product","Other",250,100);val p=store.state().products.first{it.name=="Test product"};assertEquals(0,p.stock);store.receive("Owner",p.id,10,100,250);store.sell("Owner",mapOf(p.id to 1),listOf(Tender("USD cash",250)),null,UUID.randomUUID().toString());assertEquals(9,store.state().products.first{it.id==p.id}.stock);assertTrue(store.verify())}
}

