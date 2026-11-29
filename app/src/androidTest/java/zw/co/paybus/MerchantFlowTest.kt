package zw.co.paybus

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.*
import org.junit.runner.RunWith
import org.junit.Assert.*
import android.view.inputmethod.InputMethodManager
import android.graphics.Bitmap
import java.io.File

@RunWith(AndroidJUnit4::class)
class MerchantFlowTest {
    @get:Rule val ui=createEmptyComposeRule()
    private lateinit var scenario:ActivityScenario<MainActivity>
    @Before fun setup(){val c=InstrumentationRegistry.getInstrumentation().targetContext;c.deleteDatabase("paybus.db");c.getSharedPreferences("sync",0).edit().clear().commit();scenario=ActivityScenario.launch(MainActivity::class.java)}
    @After fun teardown(){screenshot("last-screen");ui.onAllNodes(isRoot()).printToLog("PAYBUS_TEST");scenario.close()}
    private fun waitText(text:String){ui.waitUntil(10000){ui.onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty()}}
    private fun closeSoftKeyboard(){scenario.onActivity{(it.getSystemService(android.content.Context.INPUT_METHOD_SERVICE) as InputMethodManager).hideSoftInputFromWindow(it.window.decorView.windowToken,0)};ui.waitForIdle()}
    private fun screenshot(name:String){ui.waitForIdle();val c=InstrumentationRegistry.getInstrumentation().targetContext;val dir=File(c.getExternalFilesDir(null),"screenshots").apply{mkdirs()};InstrumentationRegistry.getInstrumentation().uiAutomation.takeScreenshot()?.let{bitmap->File(dir,"$name.png").outputStream().use{bitmap.compress(Bitmap.CompressFormat.PNG,100,it)};bitmap.recycle()}}
    private fun login(pin:String){waitText("Staff PIN");ui.onNodeWithText("Staff PIN").performTextInput(pin);ui.onNodeWithText("Unlock",useUnmergedTree=true).performClick();waitText("Open shift")}
    @Test fun saleReceiptRestartAndCashup(){
        login("1234");ui.onNodeWithText("Open shift").performClick();ui.waitUntil(10000){ui.onAllNodesWithText("Open shift").fetchSemanticsNodes().isEmpty()}
        ui.onNodeWithText("Find a product").performTextInput("Cooking")
        ui.onNodeWithContentDescription("Add Cooking oil 2L").assertIsEnabled().performScrollTo().performClick()
        waitText("1 items in basket")
        ui.onNodeWithText("Cooking").performTextReplacement("Proton")
        ui.onNodeWithContentDescription("Add Proton white loaf").assertIsEnabled().performScrollTo().performClick()
        waitText("2 items in basket")
        closeSoftKeyboard();screenshot("sell");ui.onNodeWithText("Take payment").performClick();waitText("Amount · USD");screenshot("payment");ui.onNodeWithText("Amount · USD").performTextReplacement("5")
        ui.onNodeWithText("Add payment").performScrollTo().performClick();ui.onNodeWithText("Save change as shop credit").performScrollTo()
        ui.onNode(isToggleable()).performClick();ui.onNodeWithText("Customer phone").performScrollTo().performTextInput("0772555014")
        closeSoftKeyboard();ui.onNodeWithText("Complete sale").performClick();waitText("Sale recorded");ui.onNodeWithText("Change saved as credit").assertExists();screenshot("receipt");ui.onNodeWithText("Done").performClick()
        ui.onNodeWithText("Today").performClick();waitText("How’s the shop?");screenshot("today");ui.onNodeWithText("Books").performClick();waitText("Your books, together.");screenshot("books");ui.onNodeWithText("Stock").performClick();screenshot("stock")
        scenario.close();scenario=ActivityScenario.launch(MainActivity::class.java);waitText("Staff PIN");ui.onNodeWithText("Staff PIN").performTextInput("1234");ui.onNodeWithText("Unlock").performClick();waitText("Let’s make a sale.")
        ui.onNodeWithText("More").performClick();ui.onNodeWithText("Close shift & count cash").performClick();ui.onNodeWithText("USD counted").performTextInput("25");ui.onNodeWithText("ZiG counted").performTextInput("0");ui.onNodeWithText("Submit count").performClick();waitText("Shift closed")
        val c=InstrumentationRegistry.getInstrumentation().targetContext;Store(c).use{val s=it.state();assertEquals(1,s.entries.count{it.type=="sale"});assertNull(s.shift);assertEquals(50L,s.credits["0772555014"]);assertTrue(it.verify())}
    }
    @Test fun cashierCannotSeeOwnerBooks(){login("1111");ui.onNodeWithText("Books").performClick();ui.onNodeWithText("Financial reports and settings are available to the owner.").assertExists();ui.onAllNodesWithText("Export ledger CSV").assertCountEquals(0)}
}
