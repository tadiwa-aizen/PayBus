package zw.co.paybus

import android.graphics.Bitmap
import android.view.KeyEvent
import android.view.accessibility.AccessibilityNodeInfo
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.*
import org.junit.runner.RunWith
import java.io.File

/** Opt-in walkthrough. Back up emulator app data before invoking with -e captureDocs true. */
@RunWith(AndroidJUnit4::class)
class DocumentationCaptureTest {
    @get:Rule val ui=createEmptyComposeRule()
    private lateinit var scenario:ActivityScenario<MainActivity>
    private val ins=InstrumentationRegistry.getInstrumentation()
    private val context get()=ins.targetContext
    @Before fun setup(){Assume.assumeTrue(InstrumentationRegistry.getArguments().getString("captureDocs")=="true");context.deleteDatabase("paybus.db");context.getSharedPreferences("sync",0).edit().clear().commit();scenario=ActivityScenario.launch(MainActivity::class.java)}
    @After fun finish(){if(::scenario.isInitialized){shot("99-final");scenario.close()}}
    private fun waitText(t:String){ui.waitUntil(15000){ui.onAllNodesWithText(t).fetchSemanticsNodes().isNotEmpty()}}
    private fun tap(t:String){ui.onNodeWithText(t).performClick()}
    private fun field(t:String,v:String){runCatching{ui.onNodeWithText(t).performScrollTo()};ui.onNodeWithText(t).performTextReplacement(v)}
    private fun scroll(t:String){ui.onNode(hasScrollToNodeAction()).performScrollToNode(hasText(t))}
    private fun hideKeyboard(){scenario.onActivity{(it.getSystemService(android.content.Context.INPUT_METHOD_SERVICE) as android.view.inputmethod.InputMethodManager).hideSoftInputFromWindow(it.window.decorView.windowToken,0)};Thread.sleep(400);ui.waitForIdle()}
    private fun shot(name:String){
        ui.waitForIdle();Thread.sleep(450)
        val dir=File(context.getExternalFilesDir(null),"guide").apply{mkdirs()}
        ins.uiAutomation.takeScreenshot()?.let{b->
            File(dir,"$name.png").outputStream().use{b.compress(Bitmap.CompressFormat.PNG,100,it)}
            val resolver=context.contentResolver
            val relative="${android.os.Environment.DIRECTORY_PICTURES}/PaybusWalkthrough/"
            val selection="${android.provider.MediaStore.MediaColumns.RELATIVE_PATH}=? AND ${android.provider.MediaStore.MediaColumns.DISPLAY_NAME}=?"
            resolver.query(android.provider.MediaStore.Images.Media.EXTERNAL_CONTENT_URI,arrayOf(android.provider.MediaStore.Images.Media._ID),selection,arrayOf(relative,"$name.png"),null)?.use{cursor->
                if(cursor.moveToFirst())resolver.delete(android.content.ContentUris.withAppendedId(android.provider.MediaStore.Images.Media.EXTERNAL_CONTENT_URI,cursor.getLong(0)),null,null)
            }
            val values=android.content.ContentValues().apply{
                put(android.provider.MediaStore.MediaColumns.DISPLAY_NAME,"$name.png")
                put(android.provider.MediaStore.MediaColumns.MIME_TYPE,"image/png")
                put(android.provider.MediaStore.MediaColumns.RELATIVE_PATH,relative)
            }
            val uri=resolver.insert(android.provider.MediaStore.Images.Media.EXTERNAL_CONTENT_URI,values) ?: error("Could not save walkthrough screenshot $name")
            resolver.openOutputStream(uri,"w")!!.use{check(b.compress(Bitmap.CompressFormat.PNG,100,it))}
            b.recycle()
        }
    }
    private fun clearNotice(t:String){ui.waitUntil(10000){ui.onAllNodesWithText(t).fetchSemanticsNodes().isEmpty()}}
    private fun product(search:String,name:String){ui.onNode(hasSetTextAction()).performTextReplacement(search);ui.onNodeWithContentDescription("Add $name").performScrollTo().performClick();hideKeyboard()}
    private fun doneSale(){tap("Complete sale");waitText("Sale recorded");tap("Done")}
    private fun chooseProduct(search:String,name:String){tap("Sell");product(search,name);tap("Take payment");waitText("Amount · USD")}
    @Test fun captureAllFeatures(){
        waitText("Open shift");shot("00-owner-start");shot("01-closed-till");tap("Open shift");ui.waitUntil(10000){ui.onAllNodesWithText("Open shift").fetchSemanticsNodes().isEmpty()};shot("02-open-till")
        tap("More");shot("03-demo-role");scroll("Sync settings");shot("35-local-save")
        tap("Stock");shot("04-stock");tap("Add product");field("Product name","Training biscuits");field("Category","Snacks");field("Shelf price · USD","1.50");field("Unit cost · USD","1.10");hideKeyboard();shot("05-add-product");tap("Save product");waitText("Product added");clearNotice("Product added")
        field("Search stock","Training");hideKeyboard();tap("Training biscuits");field("Quantity · whole units","10");hideKeyboard();shot("06-receive-stock");tap("Receive stock");waitText("Stock updated");clearNotice("Stock updated")
        tap("Training biscuits");ui.onNode(isToggleable()).performClick();field("Quantity · whole units","6");field("Reason","Broken packs during training");hideKeyboard();shot("07-waste");ui.onAllNodesWithText("Record waste").filter(hasClickAction()).onLast().performClick();waitText("Stock updated");clearNotice("Stock updated");shot("08-low-stock")
        tap("Sell");product("Training","Training biscuits");repeat(3){ui.onNodeWithContentDescription("Add Training biscuits").performScrollTo().performClick()};hideKeyboard();shot("36-stock-limit");tap("Clear")
        tap("Sell");product("Cooking","Cooking oil 2L");ui.onNodeWithText("Cooking").performTextReplacement("Proton");ui.onNodeWithContentDescription("Add Proton white loaf").performScrollTo().performClick();hideKeyboard();shot("09-basket");tap("Take payment");waitText("Amount · USD");field("Amount · USD","5");hideKeyboard();shot("10-cash-payment");ui.onNodeWithText("Add payment").performScrollTo().performClick();ui.onNodeWithText("Save change as shop credit").performScrollTo();ui.onNode(isToggleable()).performClick();field("Customer phone","0772555014");hideKeyboard();shot("11-save-change");tap("Complete sale");waitText("Sale recorded");shot("12-receipt");tap("Done")
        tap("More");scroll("Customer change credit");shot("13-credit-balance")
        chooseProduct("Still","Still water 500ml");tap("Shop credit");field("Amount · USD","0.50");field("Customer phone","0772555014");hideKeyboard();shot("14-redeem-credit");ui.onNodeWithText("Add payment").performScrollTo().performClick();doneSale()
        chooseProduct("Cooking","Cooking oil 2L");field("Amount · USD","1");ui.onNodeWithText("Add payment").performScrollTo().performClick();tap("ZiG cash");field("Amount · ZiG","67");field("ZiG per USD · recorded with payment","26.80");hideKeyboard();shot("15-zig-rate");ui.onNodeWithText("Add payment").performScrollTo().performClick();ui.onNodeWithText("Change").performScrollTo();hideKeyboard();shot("16-split-tenders");doneSale()
        chooseProduct("Coca","Coca-Cola 500ml");tap("Card demo");field("Amount · USD","1");hideKeyboard();shot("17-card-demo");ui.onNodeWithText("Add payment").performScrollTo().performClick();doneSale()
        tap("Today");scroll("Refund");shot("18-sale-history");ui.onAllNodesWithText("Refund").onFirst().performClick();shot("19-refund-confirmation");tap("Confirm refund");waitText("Refund recorded");clearNotice("Refund recorded")
        chooseProduct("Fresh","Fresh milk 500ml");tap("EcoCash record");field("Amount · USD","0.90");hideKeyboard();shot("20-ecocash-record");ui.onNodeWithText("Add payment").performScrollTo().performClick();doneSale()
        tap("More");tap("Record an expense");field("Amount · USD cash","1");field("Description","Training transport expense");hideKeyboard();shot("21-expense");tap("Save expense");waitText("Expense recorded");clearNotice("Expense recorded")
        tap("Close shift & count cash");field("USD counted","23.90");field("ZiG counted","67");field("ZiG per USD","26.80");hideKeyboard();shot("22-blind-count");tap("Submit count");waitText("Shift closed");shot("23-cashup-result");tap("Done")
        tap("Today");shot("24-owner-today");tap("Books");shot("25-income-position");scroll("Drawer & payment balances");shot("26-drawer-balances");scroll("Export ledger CSV");shot("27-trial-export");tap("Export ledger CSV");Thread.sleep(1200);shot("28-save-csv")
        val save=ins.uiAutomation.rootInActiveWindow?.findAccessibilityNodeInfosByText("SAVE")?.firstOrNull{it.isClickable}
            ?:ins.uiAutomation.rootInActiveWindow?.findAccessibilityNodeInfosByText("Save")?.firstOrNull{it.isClickable}
        if(save!=null){save.performAction(AccessibilityNodeInfo.ACTION_CLICK);Thread.sleep(1000)}else{ins.uiAutomation.injectInputEvent(KeyEvent(KeyEvent.ACTION_DOWN,KeyEvent.KEYCODE_BACK),true);ins.uiAutomation.injectInputEvent(KeyEvent(KeyEvent.ACTION_UP,KeyEvent.KEYCODE_BACK),true)}
        waitText("Books");tap("More");scroll("Sync settings");tap("Sync settings");field("Server URL","http://10.0.2.2:8787");field("Server token","incorrect-demo-token");hideKeyboard();shot("29-sync-settings");tap("Save & sync");waitText("Sync failed (401); records remain on this device");shot("34-sync-failure");field("Server token","paybus-local-test");hideKeyboard();tap("Save & sync");ui.waitUntil(15000){ui.onAllNodesWithText("records acknowledged by server",substring=true).fetchSemanticsNodes().isNotEmpty()};shot("30-sync-acknowledged");tap("Done");scroll("Verify ledger integrity");tap("Verify ledger integrity");waitText("Fingerprints and trial balance verified");shot("31-verified");clearNotice("Fingerprints and trial balance verified")
        scroll("Demo role");tap("Cashier");tap("Books");shot("32-cashier-restricted");tap("More");shot("33-cashier-shift")
    }
}

