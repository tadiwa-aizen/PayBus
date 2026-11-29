"""Editable source for the Paybus 0.1 user manual. Screenshots are real emulator captures."""

def P(text): return ("p", text)
def H(text): return ("h", text)
def S(*items): return ("steps", list(items))
def B(*items): return ("bullets", list(items))
def T(headers, rows): return ("table", [headers, rows])
def C(text): return ("code", text)

PAGES = [
dict(title="Before you start", image=None, blocks=[
P("Paybus records shop activity on an Android device: sales, stock movements, customer change credit, expenses, refunds and cash counts. This guide explains the features delivered in version 0.1.0, including what each action changes and how to check the result."),
H("What you need"),
B("An Android phone or tablet running Android 8.0 or later, or the development emulator.", "The supplied paybus-0.1.0-demo.apk. Open the file on the device and follow Android's installation prompts. If Android requests installation permission for the app opening the APK, grant it only for this supplied development package.", "Synthetic training transactions. This version opens Mai Rudo's sample tuckshop with sample products and a USD 20 opening cash balance. It is not an empty live merchant account."),
H("What this version means by payment"),
P("USD cash and ZiG cash are records of money handed over outside the app. EcoCash record is a manually confirmed external payment. Card demo simulates a card payment without charging a card. Shop credit spends change that this shop previously saved for a customer. None of these buttons instructs a bank or wallet to move money."),
H("How to read the guide"),
P("Follow the numbered instructions beside each screenshot. Names in bold match controls in the app. Scroll a screen or dialog when a control is below the visible area. Screenshots were captured from the installed Android app, using training transactions; your record numbers, balances, dates and pending counts will differ."),
P("The example rate of 26.80 ZiG per USD is an illustration entered into the app, not a current exchange-rate quotation. The sample phone number 0772555014 is used consistently in the walkthrough."),
H("A first successful practice session"),
S("Unlock as Owner with 1234 and open a shift.","Sell one cooking oil and one loaf for USD 4.50. Add a USD 5 cash payment and save USD 0.50 as customer credit.","Read the receipt, inspect Stock and Books, then close the shift in More.","For this isolated practice sale, count USD 25 and ZiG 0. The USD 20 opening balance is still in the drawer. Other transactions change those expected amounts.")]),

dict(title="Roles and navigation", image=None, blocks=[
P("The bottom navigation has five areas. The current area is highlighted. Changing tabs does not close an open shift. A basket is held in memory while the app stays alive; a completed sale is committed to the local database."),
T(["Area","What you use it for"],[["Sell","Search products, adjust quantities and complete checkout."],["Stock","Inspect stock, cost and shelf price. Owners can add products, receive deliveries and record waste."],["Today","Owner overview, briefing and the latest 40 activity records. Reopen recent sale receipts or refund a sale."],["Books","Owner income statement, financial position, payment balances, trial balance and CSV export."],["More","Open or close a shift, lock the app, and access owner expense, credit, sync and integrity controls."]]),
H("Who can do what"),
T(["Feature","Owner 1234","Cashier 1111"],[["Sell and use all five tender choices","Yes","Yes"],["Open a shift and submit cash-up","Yes","Yes"],["View Stock including displayed cost","Yes","Yes"],["Add products, receive stock or record waste","Yes","No"],["Today, receipt history and refunds","Yes","No"],["Books and CSV export","Yes","No"],["Record expenses, inspect credit balances, configure sync or verify ledger","Yes","No"],["Lock and switch staff","Yes","Yes"]]),
P("These are shared demonstration roles, not individual staff accounts. The history records Owner or Cashier. There is no user-management screen, PIN-change flow or configurable permission editor in this version. The shop name is also fixed in the prototype."),
P("The pending number below the Paybus logo counts records waiting for server acknowledgement. It is not a count of failed payments, unpaid customer bills or card settlements.")]),

dict(title="Unlock and switch staff", image="01-login.png", blocks=[
P("Start on the **Unlock your shop** screen. The same screen is used after you choose to lock the app."),
S("Tap **Staff PIN** and enter four digits: 1234 for Owner or 1111 for Cashier.","Tap **Unlock**. The button is enabled when four digits have been entered.","If the PIN is wrong, read the **Incorrect PIN** message and try again. After five wrong attempts, wait one minute before trying again.","Before handing the device to another person, open **More**, scroll down and tap **Lock / switch staff**. The next person enters the appropriate PIN."),
H("What locking changes"),
P("Locking ends the current UI session and clears an unfinished basket. It does not erase completed sales, remove stock records or close the shop's shift. The next user can continue the same open shift."),
H("Do not rely on the background button"),
P("Use the explicit lock control when you want to sign out. The app does not provide a configurable inactivity timeout. A fresh process starts at the PIN screen, but a device rotation or simply returning from another app can retain the session."),
P("**Screenshot:** the real sign-in screen and the public prototype credentials. There is no merchant registration or password-reset flow here.")]),

dict(title="Open a shift", image="02-closed-till.png", blocks=[
P("A shift must be open before you complete a sale or issue a refund. Only one shift is open on this device at a time."),
S("Unlock the app and open **Sell**.","When the till is closed, tap **Open shift** in the card below the page title. You can also use **More > Open shift**.","Wait for the closed-till card to disappear. Product add buttons become available.","If you want to confirm the shift status, open **More**. It shows whether the shift is open and which role started it."),
H("Opening cash"),
P("The demonstration starts with USD 20 in the drawer. Opening a shift does not ask you for a new float and does not reset the recorded drawer balance. After a previous cash-up, the counted cash carries into the next shift."),
H("Changing staff during a shift"),
P("Use **Lock / switch staff** to change roles. This does not create a separate till or automatically close the shift. Each subsequent entry records the role that performs it."),
H("If the controls are unavailable"),
P("A product cannot be added beyond its available quantity. A sale cannot be completed with an empty basket. Wait for any operation in progress to finish before retrying."),
P("**Screenshot:** a closed till. The pending opening-balance record is expected in a fresh sample shop.")]),

dict(title="Build and change a basket", image="09-basket.png", blocks=[
P("Use **Sell** to choose the goods the customer is buying. Shelf prices are in USD; checkout can record another supported tender."),
S("Tap **Find a product** and type part of its name. Search is not case-sensitive.","Use **All**, **Groceries**, **Drinks** or **Dairy** to narrow the list. Products in other categories remain available through All and name search.","Tap the product's **+** button once per unit. The selected quantity appears beside the product.","Tap **−** to reduce a selected quantity. Reducing it to zero removes that product from the basket.","Check the total and item count in the dark panel. **Clear** removes the entire unfinished basket.","Tap **Take payment**. The payment dialog lists the selected lines and their prices for a final check."),
H("Keep the stock limit in mind"),
P("The add control stops when the selected quantity reaches the quantity on hand. Stock falls only after a successful completed sale. If a shelf count is wrong, ask the owner to investigate it rather than substituting another product."),
H("Keyboard and draft behaviour"),
P("The layout becomes compact while searching. Selecting a product or using the keyboard's Done action returns to the basket controls. Draft baskets and payment rows are not durable orders; finish the sale before locking, force-stopping or closing the process."),
P("**Screenshot:** one oil and one loaf, totaling USD 4.50. The product search is still filtered to the loaf; the oil remains in the basket.")]),

dict(title="Record a USD cash payment", image="10-cash-payment.png", blocks=[
P("Entering an amount is only preparation. **Add payment** puts it into the payment list; **Complete sale** commits the sale."),
S("In **Take payment**, leave **USD cash** selected.","Enter the amount handed to you in **Amount · USD**. For a USD 4.50 sale paid with a USD 5 note, enter 5 or 5.00.","Tap **Add payment**. Review the added row and the remaining amount or change.","For physical change, leave **Save change as shop credit** unchecked. Hand the displayed USD change back to the customer.","Tap **Complete sale** once and wait for **Sale recorded**.","Read the receipt and tap **Done** to begin another sale."),
H("Correct a payment before saving"),
P("Use the × beside an added tender row to remove that row, then enter its replacement. **Back** closes the dialog and keeps the basket, but the payment rows in that dialog are not retained."),
H("Amounts and overpayment"),
P("Use a decimal point and at most two decimal places, without a currency symbol or thousands separators. A positive payment is required. Complete sale remains unavailable until the added payments cover the total."),
P("Change is handled in USD. Overpayment must be covered by a USD cash tender; the app rejects an excess paid only through ZiG, EcoCash, card demo or shop credit. It does not calculate or dispense ZiG change."),
P("**Screenshot:** USD 5 has been typed but has not yet been added. The remaining amount still reflects that distinction.")]),

dict(title="Save change as customer credit", image="11-save-change.png", blocks=[
P("When you cannot return USD coins, the app can record the change as credit owed by this shop to the customer. This is not a loan to the customer or a mobile-money transfer."),
S("Build the basket and add the customer's USD cash payment.","When **Change** is positive, check **Save change as shop credit**.","Enter the customer's phone number in **Customer phone**. Confirm the digits with the customer before saving.","Tap **Complete sale** and wait for the receipt.","Check **Change saved as credit** on the receipt. The amount remains a liability of the shop until it is redeemed.") ,
H("Example"),
P("Goods cost USD 4.50 and the customer hands over USD 5. The sale is USD 4.50, the cash drawer increases by USD 5, and the customer's shop credit increases by USD 0.50. The extra USD 0.50 is not sales revenue."),
H("Use one phone format"),
P("Spaces and punctuation are stripped, but local and international forms are not automatically merged. Use the same digits every time. For example, 0772555014 and an international-form number are different keys unless their digits are identical. The app requires 9 to 15 digits."),
P("There is no customer-search, phone-correction or transfer-credit screen. Check the number before saving. There is also no SMS or WhatsApp message automatically sent to the customer."),
P("**Screenshot:** the change option and customer-number entry during the actual training checkout.")]),

dict(title="Read and reopen a receipt", image="12-receipt.png", blocks=[
P("**Sale recorded** confirms that the sale has been saved on this device. It does not mean that a server has acknowledged it or a payment provider has settled funds."),
S("Read the record number, date, time, item quantities and item totals.","Check the overall total and the line for **Cash change** or **Change saved as credit**.","Tap **Done** to close the receipt. The saved record remains even when the dialog is closed.","To reopen a recent sale as Owner, open **Today**, scroll to **Recent activity**, find the sale and tap **Receipt**."),
H("What the fingerprint means"),
P("The short code at the bottom is part of the entry's fingerprint. The app chains records together so it can check whether recorded entries have changed. A fingerprint is not a bank authorisation number, tax identifier or proof of settlement."),
H("Receipt limits"),
P("Receipts are marked **Non-fiscal receipt · demonstration**. This build has no receipt-printing, receipt-download or share-to-WhatsApp button. If you need the accounting lines, the owner can export the ledger CSV from Books."),
P("Today displays the latest 40 activity records, including non-sale activity. There is no older-receipt search screen. A cashier can read the immediate receipt after checkout, but cannot open the owner-only history screen."),
P("**Screenshot:** a completed sale with USD 0.50 saved as credit. The receipt is a stored result, not an editable order.")]),

dict(title="Inspect and spend shop credit", image="14-redeem-credit.png", blocks=[
P("Saved change can pay for a later purchase at this same shop. The customer does not receive a separate wallet account."),
S("To inspect positive balances as Owner, open **More** and find **Customer change credit**. The list shows only the final four phone digits and the balance.","Build the new basket in Sell and tap **Take payment**.","Choose **Shop credit**. Enter the amount in USD and the same customer-phone digits used when the credit was created.","Tap **Add payment**. If credit covers only part of the sale, add another supported tender for the remainder.","Tap **Complete sale**. The app checks the available credit and deducts the amount atomically with the sale."),
H("Example"),
P("A customer has USD 0.50 saved from the previous sale. One Still water costs USD 0.50. Add a USD 0.50 Shop credit payment using the same phone number. The sale uses no new cash, and the credit balance becomes zero."),
H("When it does not work"),
P("**Not enough shop credit** means the entered number does not have enough available credit. Check the number format and ask the owner to inspect the balance. Adding a tender row alone does not prove that credit is available; the final check happens when the sale is committed."),
P("A zero balance is not listed among positive customer balances. The list cannot disambiguate different numbers with the same last four digits, and there is no automated customer-identity verification."),
P("**Screenshot:** selecting Shop credit for the water purchase.")]),

dict(title="Combine USD and ZiG payments", image="15-zig-rate.png", blocks=[
P("Each payment row retains its method and amount. ZiG cash also retains the rate you enter. The basket and the remaining total are displayed in USD equivalents."),
S("For a USD 3.50 oil sale, add **USD cash** of 1.00 first.","Choose **ZiG cash**. Enter 67.00 in **Amount · ZiG**.","Enter 26.80 in **ZiG per USD · recorded with payment** for this example.","Tap **Add payment**. ZiG 67 at 26.80 per USD represents USD 2.50.","Review both tender rows. Together, USD 1 plus the USD 2.50 equivalent covers the USD 3.50 total.","Tap **Complete sale**. The USD drawer rises by 1.00 and the ZiG drawer rises by 67.00."),
H("How the conversion works"),
P("USD equivalent = ZiG amount ÷ ZiG per USD. Conversion rounds to the nearest USD cent using half-up rounding. Always inspect the remaining amount after adding the row; currency rounding can leave a small remainder."),
H("Rate responsibility"),
P("The rate is entered manually and defaults to 26.80 in this prototype. There is no live-rate feed. Confirm the rate appropriate to your training scenario before completing the payment. A later rate does not rewrite an earlier sale."),
P("You can mix other supported tenders in the same way. If you remove a row, check the remaining total and re-enter the correct amount. Only USD cash can cover overpayment that becomes cash change or saved change."),
P("**Screenshot:** entering the ZiG portion after the USD cash portion has been added.")]),

dict(title="Record an externally confirmed EcoCash payment", image="20-ecocash-record.png", blocks=[
P("**EcoCash record** is a manual bookkeeping option. The app does not contact EcoCash, verify an incoming payment or transfer funds."),
S("Independently confirm the payment outside Paybus. A customer's statement alone is not an in-app confirmation.","Build the basket and tap **Take payment**.","Choose **EcoCash record** and enter the confirmed amount in **Amount · USD**.","Tap **Add payment**. Add another tender if the recorded amount pays only part of the basket.","Review the total, then tap **Complete sale**.","As Owner, inspect **Books > Drawer & payment balances > EcoCash · manually recorded** when reconciling your records."),
H("What changes"),
P("The recorded EcoCash balance increases; the physical USD and ZiG drawer counts do not increase from this tender. The sale still reduces stock and posts revenue and cost of sales."),
H("Important boundaries"),
P("This screen takes a USD amount. It does not offer a separate ZiG EcoCash wallet field. There is no transaction-reference field, provider-status lookup, automatic wallet reconciliation or live reversal."),
P("A later Paybus refund pays USD cash from the drawer. It does not send an EcoCash reversal and does not automatically reduce the manually recorded wallet balance. Keep the external payment and any external reversal reconciled separately."),
P("**Screenshot:** the app's own manual-confirmation notice. In the training walkthrough, this method records a USD 0.90 milk sale.")]),

dict(title="Try the simulated card method", image="17-card-demo.png", blocks=[
P("**Card demo** exercises the merchant workflow without reading or charging a card. No card reader, card number, PIN or NFC tap is required."),
S("Build a basket and tap **Take payment**.","Select **Card demo**. Read the notice that approval is simulated.","Enter a USD amount and tap **Add payment**.","When the basket is covered, tap **Complete sale**.","Inspect the receipt and the **Card receivable · simulated** line in Books."),
H("What the recorded balance represents"),
P("The sale creates a simulated card receivable rather than adding physical cash to the drawer. There is no settlement process in this version that moves that receivable to a bank account."),
H("What not to do"),
P("Do not treat the receipt as evidence of a real card authorisation. Do not ask a customer to tap or enter card details into another field. No payment-provider status is being checked, and going offline does not enable offline card authorisation."),
H("Refund behaviour"),
P("If the owner refunds this sale in Paybus, all goods are returned to stock and the full sale value is paid from recorded USD cash. The simulated card receivable is not reversed with a payment provider. The confirmation dialog makes that distinction explicit."),
P("**Screenshot:** the real Card demo selection for a USD 1 Coca-Cola training sale.")]),

dict(title="Inspect stock and low stock alerts", image="08-low-stock.png", blocks=[
P("Stock shows the current quantity, cost and shelf price for each product. Both roles can read it; the owner performs stock changes."),
S("Open **Stock**. Read the total unit count and stock valuation at the top.","Type part of a product name into **Search stock** to find it.","Read the quantity **on hand**, **Cost** and **Sell** values.","Look for **Running low · reorder soon**. It appears at five units or fewer.","As Owner, tap a product to receive a delivery or record waste. As Cashier, ask the owner to perform those actions."),
H("What the figures mean"),
P("On hand is the quantity currently recorded. Stock valuation uses recorded cost, not shelf price. A completed sale reduces quantity; a delivery increases it; recorded waste reduces it; a full refund returns the sold quantities."),
H("Alerts are deliberately simple"),
P("The five-unit threshold is fixed. The app does not predict demand, calculate days of stock, automatically order from a wholesaler or let you configure individual reorder points."),
H("Counts and categories"),
P("Quantities are whole units. There is no fractional-weight sale, barcode scan or stocktake adjustment screen. Use a real product's own record; do not create a fictional sale to repair a count."),
P("**Screenshot:** Training biscuits after a delivery of 10 and waste of 6, leaving 4. This is a demonstration of the low-stock label, not a restocking recommendation.")]),

dict(title="Add a product", image="05-add-product.png", blocks=[
P("The owner can extend the sample catalogue. A new product starts at zero stock; creating its details does not record a delivery."),
S("Open **Stock** as Owner and tap **Add product**.","Enter **Product name**. Use a clear name that distinguishes size and unit. The supported name length is 2 to 80 characters.","Enter a **Category**. The starting value is Other; choose a consistent name such as Snacks.","Enter **Shelf price · USD** and **Unit cost · USD**. Price must be positive; cost may be zero or positive.","Tap **Save product** and wait for **Product added**.","Search for the new name, tap it and receive stock before trying to sell it."),
H("Training example"),
P("Name: Training biscuits. Category: Snacks. Shelf price: 1.50. Unit cost: 1.10. The product will appear with zero on hand until a delivery is entered."),
H("Naming and editing limits"),
P("The app does not reject every duplicate-looking product name. Search first so you do not unintentionally split one item across several records. There is no general rename, category-edit or product-delete screen in this build."),
P("The Sell category shortcuts show All, Groceries, Drinks and Dairy. A product in Snacks or another category can still be found through All and name search."),
P("**Screenshot:** all four fields completed before saving. If validation fails, the form closes and the message explains the problem; reopen it and enter the corrected details.")]),

dict(title="Receive a delivery and update its shelf price", image="06-receive-stock.png", blocks=[
P("Receiving stock records goods arriving on supplier credit. It does not pay the supplier or take money from the cash drawer."),
S("Open **Stock**, find the product and tap it as Owner.","Leave **Record waste** switched off.","Enter **Quantity · whole units** for the units received. The supported delivery range is 1 to 10,000 units.","Enter the delivery's **Unit cost · USD**, and check the **Shelf price · USD** to use after receipt.","Read **Received on supplier credit**, then tap **Receive stock**.","Wait for **Stock updated**. Check the new quantity and cost in Stock, and the **Supplier payable** balance in Books."),
H("Example"),
P("Receive 10 Training biscuits at USD 1.10 each, with a USD 1.50 shelf price. Stock increases by 10, inventory value increases by USD 11, and Supplier payable increases by USD 11."),
H("Cost changes"),
P("For existing stock, the app combines old and received stock using a weighted average cost rounded to cents. Any rounding difference is posted to Stock rounding so the ledger and inventory valuation remain consistent."),
H("Current limits"),
P("There is no supplier selection, purchase-order workflow or supplier-payment screen. This dialog is also the only implemented way to update an existing product's shelf price: it requires an actual positive stock receipt. Do not invent a delivery just to change a price."),
P("**Screenshot:** a real delivery-entry dialog. Check the quantity carefully before saving; posted receipts have no edit button.")]),

dict(title="Record waste or breakage", image="07-waste.png", blocks=[
P("Use waste for goods that are spoiled, broken or otherwise no longer saleable. The owner records the quantity removed and a reason."),
S("Open **Stock**, search for the product and tap it.","Turn on **Record waste**. The form changes from delivery fields to quantity and reason.","Enter the whole number of units to remove. It must be at least one and cannot exceed stock on hand.","Enter a meaningful **Reason**, such as broken packs during training or spoiled milk.","Tap the **Record waste** confirmation button.","Wait for **Stock updated** and verify the lower quantity."),
H("What changes"),
P("Quantity falls, inventory value falls at the recorded cost, and a Waste expense is posted. No sale or cash movement is created. The owner can see the descriptive record in Today's recent activity."),
H("Training example"),
P("The walkthrough receives 10 Training biscuits at USD 1.10 each, then records waste of 6. Four remain, and Waste increases by USD 6.60. This deliberately makes the financial effect of waste visible in the later reports."),
H("Avoid using waste as a generic fix"),
P("This build has no free-form stocktake correction or undo-waste screen. Use a reason that describes the event and verify the quantity before submitting. A refund is for reversing a sale and returning its items; it is not an undo operation for waste."),
P("**Screenshot:** the switched waste form with a quantity and reason entered. No delivery is received when this mode is selected.")]),

dict(title="Record an expense paid from USD cash", image="21-expense.png", blocks=[
P("The expense form records a payment from the USD drawer. It is available only to the Owner."),
S("Open **More** and tap **Record an expense** under Shift controls.","Enter **Amount · USD cash**.","Enter a clear **Description** explaining the payment.","Tap **Save expense** and wait for **Expense recorded**.","Check the recent activity in Today and the reduced USD cash balance in Books."),
H("Validation"),
P("The amount must be positive and no greater than recorded USD cash available. A description is required. Enter amounts using a decimal point and at most two decimal places. If the form closes with an error message, reopen it and correct the values."),
H("Example"),
P("The training walkthrough records USD 1 for Training transport expense. Cash USD decreases by USD 1 and Expenses increases by USD 1. Stock is unchanged."),
H("Know the source of funds"),
P("This form cannot choose ZiG cash, EcoCash, a bank account or supplier credit as the payment source. It also does not offer separate rent, wages or transport accounts; the description carries that detail within the Expenses account."),
P("There is no expense-edit, delete or reversal screen in this version. Check the amount before saving. The form is not a substitute for paying a Supplier payable, because it records an expense rather than reducing that liability."),
P("**Screenshot:** the USD cash source is stated beneath the fields.")]),

dict(title="Issue a full refund", image="19-refund-confirmation.png", blocks=[
P("Only the Owner can refund. A refund returns every item in the selected sale and records a full payout from USD cash."),
S("Open a shift if the till is closed.","Open **Today** and scroll to **Recent activity**. Find the correct sale using its record number, time and amount. Open **Receipt** first if needed.","Tap **Refund** on that sale.","Read the confirmation: it names the sale number and USD amount and says that all items will return to stock.","Tap **Confirm refund** only after checking the physical return and intended cash payout.","Wait for **Refund recorded**. The original sale is retained and is marked **Refunded** in the activity list."),
H("Checks and effects"),
P("The app requires enough recorded USD cash and prevents a second refund of the same sale. It posts a reversing entry instead of deleting the original. Sales revenue is reduced and the original cost of sales is reversed; inventory is restored with an explicit rounding adjustment if necessary."),
H("Payment and credit boundaries"),
P("There are no partial refunds or item-by-item refunds. A card-demo or EcoCash sale is still refunded in USD cash here; no provider reversal occurs. Customer change credit previously created by the sale remains owed, and credit previously spent is not automatically restored as credit. Reconcile the cash payout accordingly."),
P("Today contains only the latest 40 activity records. There is no older-sale search workflow in the UI."),
P("**Screenshot:** the actual confirmation for the training card-demo sale.")]),

dict(title="Read the daily owner overview", image="24-owner-today.png", blocks=[
P("Today helps the owner check how the recorded shop activity is progressing. It is calculated from local records, so it remains useful without a network."),
S("Open **Today** as Owner.","Read **Today's net sales**: sales dated today minus refunds dated today.","Read the sale count and whether the shift is open or the till is closed.","Review **Your shop briefing** for the fixed low-stock alert, records awaiting acknowledgement and the most recent cash-up variance.","Scroll through **Recent activity** to inspect entries. Sale cards offer Receipt and, where applicable, Refund."),
H("Time and totals"),
P("Today uses the device's local calendar date. The sale count counts sales recorded today; a refund reduces net sales but does not subtract a sale from that count. A refund of an earlier sale can therefore reduce today's net sales."),
H("Local and Synced"),
P("A Local badge means the event is stored on the device but has not been acknowledged by the configured server. Synced means the event was acknowledged. Neither badge describes bank authorisation, settlement or fiscal status."),
H("Scope of the view"),
P("The briefing is a computed summary, not an AI chat or a message sent to the owner's phone. It has no date-range picker. Recent activity contains the latest 40 events of all types; it is not a sales-only list."),
P("**Screenshot:** the training activity includes deliberate waste and a refund. Your figures should reflect the actions you actually recorded, not the numbers in this illustration.")]),

dict(title="Read profit and financial position", image="25-income-position.png", blocks=[
P("Books is owner-only and covers all recorded trading in this local database. Its reporting currency is USD; it is not restricted to today."),
H("Income statement"),
B("**Net sales:** recorded sales revenue after refunds.","**Cost of sales:** the recorded cost of products sold, after refund reversals.","**Gross profit:** net sales minus cost of sales.","**Expenses, waste & variances:** expenses, waste, cash variance and stock-rounding amounts combined.","**Net profit:** gross profit less that combined expense figure."),
H("Financial position"),
B("**Assets:** recorded cash, EcoCash, simulated card receivables and inventory.","**Liabilities:** customer change credit owed plus supplier payable.","**Equity including profit:** the sample owner's capital plus recorded profit or loss."),
P("**Position balances** means Assets equals Liabilities plus Equity in the recorded books. It does not prove that physical cash or external wallet and bank balances have been verified."),
H("Why profit can be negative"),
P("Receiving stock on supplier credit is not immediately an expense. Selling that stock creates cost of sales; writing it off creates waste. The walkthrough deliberately writes off six training packs, so a loss is a reasonable outcome even though some sales were made."),
P("**Screenshot:** the top of Books after the walkthrough. This version has no date filter, cash-flow statement, tax computation or official fiscal return.")]),

dict(title="Understand drawer and payment balances", image="26-drawer-balances.png", blocks=[
P("In **Books**, scroll to **Drawer & payment balances**. These amounts separate physical cash from recorded external or future receipts."),
B("**USD cash:** the recorded amount in the USD drawer after sales, physical change, refunds, expenses and cash-up variances.","**ZiG cash · native currency:** the actual recorded ZiG units, shown with a ZiG label. Do not read this number as dollars.","**EcoCash · manually recorded:** USD-equivalent manual records entered through EcoCash record. Paybus does not fetch the provider's balance.","**Card receivable · simulated:** simulated amounts expected from card payments; there is no settlement operation in this build.","**Customer credit owed:** unused saved change owed to customers. It is a shop liability, not available profit.","**Supplier payable:** the value owed for stock received on supplier credit. The app has no supplier-payment control."),
H("Exchange-rate interpretation"),
P("The native ZiG figure is useful for counting the physical drawer. The ledger and financial statements use the USD equivalents recorded by the relevant events. The app does not automatically revalue all earlier ZiG holdings when a new rate is entered."),
H("Use balances for reconciliation"),
P("Compare the drawer to a physical count and compare external payments to the independent provider records. A balanced journal can still contain a mistaken amount that someone entered consistently."),
P("**Screenshot:** actual balances after the sample transactions. The card receivable remains visible even though its sample sale was refunded in USD cash.")]),

dict(title="Check the trial balance and export the ledger", image="27-trial-export.png", blocks=[
P("Scroll further down Books to the **Trial balance** and **Export ledger CSV** control."),
H("Trial balance"),
P("Each non-zero account has an amount followed by Dr or Cr, indicating a debit or credit balance. These are accounting sides; they do not mean paid versus unpaid. Total Debits should equal total Credits. The app then shows **Balanced to the cent**."),
S("Review any unexpected account balances before export.","Tap **Export ledger CSV**. Android opens its file-save picker.","Choose a location and filename, then use the picker's Save control.","Wait for **Ledger exported** after returning to Paybus. Canceling the picker does not save an export."),
H("What the CSV contains"),
P("Columns are Entry, Date, Type, Account, Debit USD, Credit USD, Description and Hash. There is one row per journal line, so a sale can occupy several rows. Amounts are decimal USD, while dates use UTC timestamps in the export."),
H("What the CSV does not contain"),
P("Events with no journal lines, such as opening a shift or adding a product, do not create CSV rows. The export is not an itemised receipt file, a customer-credit directory or a restorable copy of the database. It does not contain all the native tender details shown by the internal event record."),
P("**Screenshot:** the bottom of Books. Exported management records are not fiscal invoices or certified tax returns.")]),

dict(title="Save and use the CSV file", image="28-save-csv.png", blocks=[
P("The save screen belongs to Android, so its appearance and available locations can differ by device and installed storage providers."),
S("Confirm the destination folder in the Android file picker. A local Downloads folder is a convenient place for a training export.","Keep the suggested paybus-ledger date-based filename or edit it to distinguish another export.","Tap **Save**. If Android asks about an existing filename, choose the overwrite or rename behaviour you actually intend.","Return to Paybus and check for **Ledger exported**.","Open the resulting CSV in a spreadsheet or text viewer. Keep each journal line together with its Entry number when analysing the data."),
H("Reconciling the file"),
P("For a given entry, total Debit USD should equal total Credit USD. Opening balances are included because they have journal lines. The file contains all recorded journal lines, not just the latest 40 activity cards."),
H("Common misunderstandings"),
P("A saved CSV does not synchronise the app, upload anything to ZIMRA or replace the server receiver. An export also does not change stock or the ledger. There is no CSV import or restore button in this version."),
P("If you cancel the save dialog, no export is created. If saving fails, try a writable local folder with available storage and repeat the export. Do not clear the app's storage as a remedy."),
P("**Screenshot:** the actual Android save picker launched by Paybus. Your filename and available folders may differ.")]),

dict(title="Perform a blind cash count", image="22-blind-count.png", blocks=[
P("A blind cash-up asks for the physical count before showing the expected amounts. This helps separate what was counted from what the ledger predicted."),
S("Finish the sale in progress. Open **More** and tap **Close shift & count cash**.","Count the USD cash physically present. Enter it in **USD counted**.","Count the ZiG cash physically present. Enter it in **ZiG counted**. Enter 0 if there is none; do not leave the field blank.","Check **ZiG per USD**. This rate converts a ZiG shortage or overage into its USD-equivalent variance.","Check your entries before tapping **Submit count**. Use **Cancel** if you need to recount first.","Read the resulting **Shift closed** screen."),
H("What to include"),
P("Count physical drawer cash only. Do not add the EcoCash record balance, simulated card receivable or customer credit balance to physical cash. The opening USD 20 remains part of expected cash unless subsequent recorded activity changed it."),
H("A training shortage"),
P("After the complete walkthrough, recorded USD cash before counting is USD 24. Entering USD 23.90 and ZiG 67 creates a USD 0.10 shortage. This example intentionally demonstrates the variance rather than concealing it."),
P("There is no safe-drop or new-float field. Submitting the count closes the shift and updates recorded drawer amounts; it does not move cash to another account or pay a supplier."),
P("**Screenshot:** counts entered before expected values are revealed.")]),

dict(title="Interpret and act on cash up results", image="23-cashup-result.png", blocks=[
P("The result shows each counted currency beside its expected amount. **Variance · USD equivalent** combines the differences into one reporting value."),
H("Read the sign"),
B("Zero: the entered counts match the expected drawer amounts.","A negative amount: a shortage. The physical count is below the recorded expectation.","A positive amount: an overage. The physical count is above the recorded expectation."),
H("Worked example"),
P("USD expected is 24.00 and counted is 23.90. ZiG expected and counted are both 67.00. The combined variance is −0.10 USD. If there were a ZiG difference, the app would divide it by the entered ZiG-per-USD rate and round to USD cents before combining it."),
S("Check the results and investigate any discrepancy outside the app.","Tap **Done**. The till is now closed; you cannot complete another sale until a shift is opened.","As Owner, review the latest variance in Today and its accounting effect in Books.","For the next trading session, use **Open shift**. The counted balance carries forward."),
H("Correction limits"),
P("There is no edit-cash-up or undo-count screen. Opening another shift does not erase the previous variance or recreate an opening float. If a count was entered incorrectly during training, retain the record and document the mistake rather than inventing a sale to hide it."),
P("**Screenshot:** the completed training cash-up with an intentional USD 0.10 shortage.")]),

dict(title="Work without an internet connection", image="13-credit-balance.png", blocks=[
P("Completed merchant actions are saved locally first. You can run checkout, update stock, record expenses, refund in recorded cash, inspect local reports and close a shift without connecting to the receiver."),
H("What is safe to expect"),
B("A completed sale updates stock, money, credit and its journal in one database transaction.","A successful receipt confirms local persistence. Closing and reopening the app does not intentionally remove completed entries.","Records wait for server acknowledgement separately. The pending count can rise while you keep working."),
H("What offline does not mean"),
P("Offline merchant recording is not offline card approval. Card demo remains a simulation. EcoCash record still requires independent confirmation before you record it. The app cannot verify an external payment just because it can save a local sale."),
H("Protect the original device"),
P("Do not uninstall Paybus or clear its app storage to resolve a network problem. Both actions can remove the local database. Cloud backup and device transfer are disabled in this prototype, and there is no restore-to-new-device flow."),
P("An unfinished basket or payment dialog is not a durable transaction. Finish it and wait for Sale recorded before locking the device or terminating the process."),
H("After reconnecting"),
P("The owner can use Save & sync in Sync settings, or allow background retries when a receiver has been configured. Switch tabs or run manual sync to refresh a pending number that looks stale."),
P("**Screenshot:** local customer credit exists while entries are still waiting to sync. Pending does not mean that the credit or sale failed to save.")]),

dict(title="Configure the development receiver", image="29-sync-settings.png", blocks=[
P("Synchronization requires a running development receiver and a matching token. Until the owner configures it, the app works locally and records remain pending."),
S("Ask the person running the receiver for its base URL and token. The final section of this guide explains local setup.","As Owner, open **More**, scroll to **Sync settings**, and tap it.","Enter **Server URL**. For the supplied Android emulator and a receiver on the same computer, use http://10.0.2.2:8787.","Enter **Server token**. Its displayed characters are masked.","Tap **Save & sync** and wait for a result. Do not append /v1/sync to the base URL; the app adds that path.","If the call fails, keep the app data and correct the configuration or connection before retrying."),
H("Connection rules"),
P("HTTPS is required for ordinary hosts. The debug app permits HTTP only for 10.0.2.2, 127.0.0.1 and localhost. A random local-network HTTP address will be rejected. On a USB-connected physical device, the administrator can use adb reverse and the loopback URL described later."),
H("Current scope"),
P("The receiver uploads and acknowledges events from this device. It does not download inventory, merge multiple tills or restore a replacement device. Saving a URL and token does not enable real card, wallet or banking integrations."),
P("**Screenshot:** the actual settings dialog with a local URL and a masked training token. Use the token configured for your own receiver.")]),

dict(title="Check synchronization and retry safely", image="30-sync-acknowledged.png", blocks=[
P("A successful manual sync reports how many records the receiver acknowledged. The app then marks those IDs as synced."),
S("Run **Save & sync** in Sync settings.","Read the acknowledgement message. A count of zero can be normal when nothing is waiting.","Tap **Done** and check the pending count near the Paybus logo or in **Record & synchronization**.","Open Today if you want to inspect the Local or Synced badges on recent entries.","If a request failed or its response was lost, retry after restoring the receiver connection. Identical events can be sent again without creating duplicate server records."),
H("Background timing"),
P("With a saved receiver configuration, the app queues background work when a network is available and schedules periodic work with a 15-minute interval. Android controls when background work actually runs. This is not a guarantee of immediate or exactly timed delivery."),
H("Acknowledge is not settle"),
P("A Synced badge confirms that the development receiver accepted the event. It is not proof of a bank deposit, an EcoCash verification, card settlement or fiscal acceptance."),
H("If a number looks stale"),
P("The screen does not continuously subscribe to every background update. Navigate to another tab and back, or run manual sync, to refresh the displayed state before concluding that a retry failed."),
P("Do not delete local records, change transaction IDs or recreate the same sale just to reduce the pending count."),
P("**Screenshot:** acknowledgement from the local receiver after the training events were uploaded.")]),

dict(title="Verify the local record", image="31-verified.png", blocks=[
P("The owner can ask Paybus to check the stored fingerprint chain and the aggregate trial balance."),
S("Open **More** as Owner.","Scroll to **Record & synchronization**.","Tap **Verify ledger integrity**.","Wait for **Fingerprints and trial balance verified**. No transaction is changed by this check."),
H("What the check does"),
P("It recalculates the fingerprint of each recorded event, checks its link to the prior event, and verifies that aggregate account balances sum to zero. Existing event rows cannot be edited or deleted through the app; refunds add a reversing record."),
H("What it cannot prove"),
P("A valid chain does not prove that the goods were physically counted, that a phone number was correct, or that an external payment occurred. It is a consistency check on recorded data, not independent evidence about those events."),
H("If verification fails"),
P("Preserve the device and its data. Record the message, app version and the action being attempted. Contact the developer or administrator for investigation. Do not clear storage, reinstall the app or create compensating transactions to make the warning disappear."),
H("Privacy in this build"),
P("Customer phone numbers and receiver credentials are protected with Android Keystore-backed encryption. The local database is app-private, but the whole database is not SQLCipher-encrypted. Keep the device protected and use only training data with the supplied public PINs."),
P("**Screenshot:** the successful integrity message after the training workflow.")]),

dict(title="Use the cashier role", image="32-cashier-restricted.png", blocks=[
P("The cashier role exposes the till and shift controls while restricting owner reporting and maintenance actions."),
S("From More, choose **Lock / switch staff**.","Enter 1111 and tap **Unlock**.","Use Sell for checkout and Stock to read availability, cost and price.","Use More to open a shift, submit a blind cash-up, or lock the app again.","If an owner-only action is required, switch staff and have the owner use their role. Do not treat the restriction page as an app failure."),
H("Restricted screens"),
P("Today and Books display **Owner access** for the cashier. Refunds, expense recording, product creation, stock receipt and waste, credit-balance inspection, sync settings and integrity verification are not available to that role."),
H("Shared shift behaviour"),
P("Switching roles does not close a shift. A cashier can continue a shift started by Owner and can close it. The history records the role performing each action rather than a named individual."),
H("Drafts and receipts"),
P("Switching staff clears the unfinished basket. Complete or deliberately abandon it before locking. A cashier can read the immediate receipt after a sale, but cannot browse the owner's recent-activity history to reopen earlier receipts."),
P("**Screenshot:** the actual restriction shown when a cashier opens Books. These demo PINs are public and are not a substitute for production staff provisioning.")]),

dict(title="Resolve checkout and stock problems", image=None, blocks=[
T(["What you see","What to check and do"],[
["Unlock is unavailable","Enter exactly four digits. Use the prototype role PIN. After five wrong attempts, wait one minute."],
["Cannot add a product","Open a shift. Check stock on hand and whether the selected quantity has already reached it. Wait for the current operation to finish."],
["Product not found","Clear or change the name search and select All. Custom categories are not all represented by shortcut chips."],
["Complete sale is unavailable","Tap Add payment after entering the amount. Check that the added rows cover the basket. Typing an amount alone is insufficient."],
["Enter an amount with up to two decimal places","Use a decimal point, no currency symbol or comma, and no more than two decimals. Fill zero counts with 0, not a blank."],
["Overpayment must come from USD cash","Remove or reduce excess non-USD-cash tenders. The app returns or saves change only against USD cash coverage."],
["Not enough shop credit","Check the customer's full digits and consistent phone format. Ask the owner to inspect the balance. Add another tender for any shortfall."],
["Not enough stock","Reduce the basket quantity or have the owner record an actual received delivery. Do not fabricate a receipt of stock."],
["A stock form closes without the expected result","Read the message. Check whole quantity, positive shelf price, nonnegative cost, and required reason for waste. Reopen and correct the form."],
["Cannot edit a price by itself","There is no standalone existing-product price editor. The delivery form changes price alongside a real positive stock receipt."],
["Not enough USD cash to refund","Refunds are full USD-cash payouts. Check the recorded drawer and the correct sale; do not enter a fictitious cash sale to fund the refund."],
["Sale already refunded","The original sale remains visible, but a second refund is blocked. Inspect the existing refund rather than repeating it."]]),
P("If an operation reports an error, inspect the resulting records before entering the same real-world action again. A receipt confirms a local completed sale; a network error during sync does not mean that the sale should be recreated.")]),

dict(title="Resolve sync and reporting problems", image=None, blocks=[
T(["What you see","What to check and do"],[
["Records keep waiting to sync","Confirm that a receiver URL and token were saved, that the local receiver is running, and that the device can reach it. Refresh the screen after a background run."],
["Sync failed 401","The receiver did not accept the token. Enter the token used when the receiver process was started."],
["Sync failed 409","The receiver rejected an invalid, conflicting or out-of-order batch. Preserve the records and ask the developer to inspect both sides. Do not delete entries or reset the app."],
["Use HTTPS message","Use HTTPS for ordinary hosts. Debug HTTP is restricted to the documented emulator and loopback addresses."],
["Connection refused or timeout","Check that the receiver process is running on the expected port. For an emulator use 10.0.2.2, not the phone's own localhost. Check USB reverse setup for a physical device."],
["Zero records acknowledged","This can mean the outbox is already empty. Check the pending count and recent Synced badges."],
["Cash-up variance is unexpected","Recheck the physical count, opening cash, USD cash changes, expenses and refunds. Exclude electronic balances from cash. The submitted count cannot be edited in this UI."],
["Today and Books differ","Today uses the device's current local date; Books covers all recorded trading. Refunds are recognised on their recorded dates."],
["CSV dates differ from screen times","The CSV uses UTC timestamps. Screen dates and times use the device's local setting."],
["No CSV file appeared","The picker may have been canceled or the location may not be writable. Retry with a local folder and wait for Ledger exported."],
["Ledger verification failed or Position needs review","Preserve the data and contact the developer. A reset is not a repair strategy."],
["New phone does not recover the shop","This prototype has no device restoration, CSV import or multi-device download workflow. Uploaded events are not an automatic restore service."]]),
P("When reporting an issue, include Paybus version 0.1.0, the screen and button used, the exact message, the record number where available, and whether the receiver was configured. Avoid sharing customer phone numbers or receiver tokens in screenshots.")]),

dict(title="Daily routine and feature boundaries", image=None, blocks=[
H("At the start"),
S("Unlock with the appropriate role and confirm whether a shift is already open.","Check stock availability and any fixed low-stock alerts.","Open a shift if needed. Remember that cash carries forward from prior recorded activity; there is no new-float entry here."),
H("During trading"),
S("Check basket quantities and the added tender rows before completing each sale.","Confirm external payments independently. Read the receipt before starting the next customer.","Record real deliveries, waste, expenses and refunds promptly. Keep phone-number digits consistent for change credit.","Treat Local or pending records as locally saved until acknowledged, not as failed sales."),
H("At closing"),
S("Complete or deliberately clear the unfinished basket.","Count USD and ZiG physically and submit blind cash-up.","Review the variance, daily activity and Books. Export CSV if needed.","If configured, sync and check acknowledgement. Lock the app before handover."),
H("Features that are not in version 0.1"),
P("There is no live card or NFC acceptance, direct EcoCash integration, bank settlement, fiscalisation, tax filing, KYC onboarding, lending, wholesaler ordering, barcode scan, receipt printing or sharing, multi-shop setup, multi-till merge, data restore, customer-credit transfer, individual staff management, configurable PINs, partial refund, product deletion, standalone repricing, supplier payment, cash transfer to a safe, cash-flow statement or custom report-date range."),
P("The original Paybus HTML and business proposals describe a broader direction. Use this guide as the operating reference for the Android build actually delivered; roadmap concepts are not hidden controls waiting to be switched on.")]),

dict(title="Local receiver setup for the administrator", image=None, blocks=[
P("This section is for the person running the development computer. A cashier does not need it to record offline sales. The supplied Python receiver stores events locally and listens on loopback only."),
H("Start the receiver"),
S("Install or use Python 3.10 or later. The receiver uses only the Python standard library.","Open PowerShell in the PayBus project folder.","Choose a local development token and set it in the same shell that starts the server.","Start backend/server.py and keep that process running while synchronizing."),
C("$env:PAYBUS_SYNC_TOKEN = 'choose-your-local-token'\npython backend/server.py"),
P("The default endpoint is http://127.0.0.1:8787 and server data is saved in backend/events.db. Do not expose this development server as a public production service."),
H("Connect the Android emulator"),
P("In Paybus, use More > Sync settings. Enter http://10.0.2.2:8787 as Server URL and the token chosen above. Tap Save & sync. Use a base URL without /v1/sync."),
H("Connect a physical device over USB"),
P("With the Android SDK platform tools available and the device authorised for USB debugging, forward the local port:"),
C("adb reverse tcp:8787 tcp:8787"),
P("Then use http://127.0.0.1:8787 in the debug app. If more than one device is connected, select the intended one with adb's device selector. The public test token used by automated tests is not a production credential."),
H("Support and recovery limits"),
P("The receiver validates event ordering, fingerprints and balanced journals and safely acknowledges identical retries. It does not provision merchants, authorise devices for production, restore a phone or resolve conflicts between tills. Preserve both the device and receiver databases when investigating a rejected batch; neither CSV export nor resending events is a complete recovery workflow.")]),
]
