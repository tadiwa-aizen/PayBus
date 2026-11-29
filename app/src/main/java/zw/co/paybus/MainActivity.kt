package zw.co.paybus

import android.app.Application
import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.ui.text.input.ImeAction
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

private val Pine=Color(0xFF225B46)
private val Paper=Color(0xFFF7F5EE)
private val Ink=Color(0xFF202D28)
private val Muted=Color(0xFF68756D)
private val Gold=Color(0xFFE9BD68)

class MerchantModel(app: Application): AndroidViewModel(app) {
    val store=Store(app)
    var state by mutableStateOf<ShopState?>(null); private set
    var actor by mutableStateOf<String?>(null); private set
    var busy by mutableStateOf(false); private set
    var message by mutableStateOf<String?>(null)
    var cart by mutableStateOf<Map<String,Int>>(emptyMap()); private set
    var receipt by mutableStateOf<Entry?>(null)
    var tab by mutableStateOf("Sell")
    private var requestId=UUID.randomUUID().toString()
    init { refresh();SyncWorker.schedule(app) }
    fun refresh() { viewModelScope.launch { state=withContext(Dispatchers.IO){store.state()} } }
    fun act(success: String?=null, block: ()->Unit) {
        if(busy)return
        busy=true
        viewModelScope.launch { try {withContext(Dispatchers.IO){block()};state=withContext(Dispatchers.IO){store.state()};if(success!=null)message=success;SyncWorker.enqueue(getApplication())}catch(e:Exception){message=e.message?:"Something went wrong"}finally{busy=false} }
    }
    fun login(pin: String) {
        if(busy)return
        busy=true;viewModelScope.launch {try {val role=withContext(Dispatchers.IO){store.authenticate(pin)};if(role==null)message="Incorrect PIN" else actor=role}catch(e:Exception){message=e.message}finally{busy=false}}
    }
    fun lock(){actor=null;cart=emptyMap();receipt=null;tab="Sell"}
    fun add(p:Product,delta:Int) {val n=(cart[p.id]?:0)+delta;if(n>p.stock){message="Only ${p.stock} available";return};cart=cart.toMutableMap().apply{if(n<=0)remove(p.id)else put(p.id,n)};requestId=UUID.randomUUID().toString()}
    fun clear(){cart=emptyMap();requestId=UUID.randomUUID().toString()}
    fun checkout(tenders:List<Tender>,phone:String?,done:()->Unit) {
        if(busy)return
        busy=true;val basket=cart.toMap();val id=requestId;val who=actor?:return
        viewModelScope.launch {try {val saleId=withContext(Dispatchers.IO){store.sell(who,basket,tenders,phone,id)};state=withContext(Dispatchers.IO){store.state()};receipt=state!!.entries.first{it.id==saleId};clear();done();SyncWorker.enqueue(getApplication())}catch(e:Exception){message=e.message}finally{busy=false}}
    }
    fun sync(url:String,token:String) {
        if(busy)return
        busy=true
        viewModelScope.launch {try {val n=withContext(Dispatchers.IO){SyncClient.send(store,url,token)};state=withContext(Dispatchers.IO){store.state()};message="$n records acknowledged by server"}catch(e:Exception){message=e.message?:"Server unavailable; records are safe on this device"}finally{busy=false}}
    }
    override fun onCleared(){store.close()}
}

class MainActivity: ComponentActivity() {
    override fun onCreate(savedInstanceState:Bundle?) {super.onCreate(savedInstanceState);setContent {
        MaterialTheme(colorScheme=lightColorScheme(primary=Pine,onPrimary=Color.White,secondary=Pine,secondaryContainer=Color(0xFFDDE9DF),onSecondaryContainer=Pine,tertiary=Gold,background=Paper,surface=Paper,onSurface=Ink,surfaceVariant=Color(0xFFECEEE5),outline=Color(0xFFC6CDC4))) {
            PaybusApp()
        }
    }}
}

@OptIn(ExperimentalLayoutApi::class)
@Composable fun PaybusApp(vm:MerchantModel=viewModel()) {
    val state=vm.state
    val snack=remember{SnackbarHostState()}
    LaunchedEffect(vm.message){vm.message?.let{snack.showSnackbar(it);vm.message=null}}
    if(state==null){Box(Modifier.fillMaxSize().background(Paper),contentAlignment=Alignment.Center){CircularProgressIndicator()};return}
    val imeVisible=WindowInsets.isImeVisible
    Scaffold(modifier=Modifier.imePadding(),snackbarHost={SnackbarHost(snack)},topBar={Column(Modifier.statusBarsPadding().padding(horizontal=20.dp,vertical=12.dp)){
        Row(verticalAlignment=Alignment.CenterVertically){Text("paybus",fontSize=30.sp,fontWeight=FontWeight.ExtraBold,letterSpacing=(-1).sp,color=Pine);Spacer(Modifier.weight(1f));Surface(color=Color(0xFFF0E2C2),shape=RoundedCornerShape(50)){Text("DEMO SHOP",Modifier.padding(horizontal=10.dp,vertical=5.dp),fontSize=10.sp,fontWeight=FontWeight.Bold,letterSpacing=1.sp)}}
        if(vm.actor!=null)Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween){Text("Mai Rudo’s tuckshop",fontSize=12.sp,color=Muted);Text("${state.pending} waiting to sync",fontSize=12.sp,color=Muted)}
    }},bottomBar={if(vm.actor!=null)NavigationBar(containerColor=Paper){
        val nav=listOf("Sell" to Icons.Outlined.ShoppingBag,"Stock" to Icons.Outlined.Inventory2,"Today" to Icons.Outlined.Insights,"Books" to Icons.Outlined.MenuBook,"More" to Icons.Outlined.MoreHoriz)
        nav.forEach{(name,icon)->NavigationBarItem(selected=vm.tab==name,onClick={vm.tab=name;vm.refresh()},icon={Icon(icon,name)},label={Text(name)},colors=NavigationBarItemDefaults.colors(indicatorColor=Color(0xFFDDE9DF)))}
    }}) { padding->
        Column(Modifier.padding(padding).fillMaxSize()) {
            if(vm.busy)LinearProgressIndicator(Modifier.fillMaxWidth())
            if(vm.actor==null)Login(vm) else when(vm.tab){"Sell"->Sell(vm,state);"Stock"->Stock(vm,state);"Today"->Today(vm,state);"Books"->Books(vm,state);else->More(vm,state)}
        }
    }
    vm.receipt?.let{Receipt(it){vm.receipt=null}}
}

@Composable private fun Heading(eyebrow:String,title:String,detail:String?=null){Column(Modifier.padding(bottom=16.dp)){
    Text(eyebrow.uppercase(),fontSize=10.sp,letterSpacing=2.sp,fontWeight=FontWeight.Bold,color=Pine)
    Text(title,fontSize=30.sp,fontFamily=FontFamily.Serif,lineHeight=36.sp,color=Ink)
    if(detail!=null)Text(detail,fontSize=13.sp,color=Muted,modifier=Modifier.padding(top=5.dp))
}}
@Composable private fun Panel(content:@Composable ColumnScope.()->Unit){Surface(color=Color.White,shape=RoundedCornerShape(18.dp),tonalElevation=0.dp,modifier=Modifier.fillMaxWidth()){Column(Modifier.padding(18.dp),verticalArrangement=Arrangement.spacedBy(10.dp),content=content)}}
@Composable private fun LabelValue(label:String,value:String,strong:Boolean=false){Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=Alignment.CenterVertically){Text(label,Modifier.weight(1f),fontSize=14.sp,color=Muted);Text(value,fontWeight=if(strong)FontWeight.Bold else FontWeight.Medium,fontSize=if(strong)20.sp else 14.sp)}}
@Composable private fun AmountField(value:String,onChange:(String)->Unit,label:String){OutlinedTextField(value,onChange,label={Text(label)},singleLine=true,keyboardOptions=KeyboardOptions(keyboardType=KeyboardType.Decimal),modifier=Modifier.fillMaxWidth(),shape=RoundedCornerShape(12.dp))}
@Composable private fun Login(vm:MerchantModel){var pin by rememberSaveable{mutableStateOf("")};Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),verticalArrangement=Arrangement.spacedBy(20.dp)){
    Spacer(Modifier.height(25.dp));Heading("Your shop, in your hands","A good day starts\nwith a clear record.","Sell, keep stock and close your till—even without internet.")
    Panel{Text("Unlock your shop",fontSize=20.sp,fontWeight=FontWeight.SemiBold);OutlinedTextField(pin,{if(it.length<=4)pin=it.filter(Char::isDigit)},label={Text("Staff PIN")},visualTransformation=PasswordVisualTransformation(),keyboardOptions=KeyboardOptions(keyboardType=KeyboardType.NumberPassword),singleLine=true,modifier=Modifier.fillMaxWidth());Button(onClick={vm.login(pin)},enabled=pin.length==4&&!vm.busy,modifier=Modifier.fillMaxWidth()){Text("Unlock")}}
    Text("Prototype access\nOwner: 1234 · Cashier: 1111",fontSize=13.sp,color=Muted)
    Text("This shop contains sample stock and balances. Card payments are simulated; EcoCash is a manual record. No money is moved.",fontSize=12.sp,color=Muted)
}}

@OptIn(ExperimentalLayoutApi::class)
@Composable private fun Sell(vm:MerchantModel,s:ShopState){var search by rememberSaveable{mutableStateOf("")};var cat by rememberSaveable{mutableStateOf("All")};var pay by remember{mutableStateOf(false)}
    var searchFocused by remember{mutableStateOf(false)}
    val imeVisible=WindowInsets.isImeVisible&&searchFocused;val keyboard=LocalSoftwareKeyboardController.current;val focus=LocalFocusManager.current
    val total=vm.cart.entries.sumOf{(id,q)->s.products.first{it.id==id}.price*q}
    Column(Modifier.fillMaxSize()){
        Column(Modifier.padding(horizontal=20.dp)){if(!imeVisible)Heading("The till","Let’s make a sale.")
            if(s.shift==null){Panel{Text("Your till is closed");Button(onClick={vm.act(){vm.store.openShift(vm.actor!!)}},enabled=!vm.busy){Text("Open shift")}}}
            OutlinedTextField(search,{search=it},placeholder={Text("Find a product")},leadingIcon={Icon(Icons.Outlined.Search,null)},singleLine=true,keyboardOptions=KeyboardOptions(imeAction=ImeAction.Done),keyboardActions=KeyboardActions(onDone={searchFocused=false;focus.clearFocus();keyboard?.hide()}),modifier=Modifier.fillMaxWidth().padding(top=8.dp).onFocusChanged{searchFocused=it.isFocused},shape=RoundedCornerShape(14.dp))
            if(!imeVisible)FlowRow(horizontalArrangement=Arrangement.spacedBy(6.dp)){listOf("All","Groceries","Drinks","Dairy").forEach{FilterChip(selected=cat==it,onClick={cat=it},label={Text(it,fontSize=12.sp)})}}
        }
        val products=s.products.filter{(cat=="All"||it.category==cat)&&it.name.contains(search,true)}
        LazyColumn(Modifier.weight(1f),contentPadding=PaddingValues(horizontal=20.dp,vertical=4.dp),verticalArrangement=Arrangement.spacedBy(8.dp)){
            if(products.isEmpty())item{Text("No products match your search.",color=Muted)}
            items(products,key={it.id}){p->Surface(color=Color.White,shape=RoundedCornerShape(14.dp),modifier=Modifier.fillMaxWidth()){
                Row(Modifier.padding(start=14.dp,end=8.dp,top=10.dp,bottom=10.dp),verticalAlignment=Alignment.CenterVertically){
                    Column(Modifier.weight(1f)){Text(p.name,fontWeight=FontWeight.SemiBold,fontSize=14.sp);Text("${p.stock} in stock · ${p.category}",fontSize=11.sp,color=if(p.stock<=5)Color(0xFFAA5E21)else Muted);Text(Money.usd(p.price),fontWeight=FontWeight.Bold,color=Pine,modifier=Modifier.padding(top=3.dp))}
                    val q=vm.cart[p.id]?:0
                    if(q>0){IconButton(onClick={vm.add(p,-1)}){Icon(Icons.Outlined.Remove,"Remove ${p.name}")};Text(q.toString(),fontWeight=FontWeight.Bold)}
                    FilledTonalIconButton(onClick={vm.add(p,1);searchFocused=false;focus.clearFocus();keyboard?.hide()},enabled=p.stock>q&&s.shift!=null&&!vm.busy){Icon(Icons.Outlined.Add,"Add ${p.name}")}
                }
            }}
        }
        if(!imeVisible)Surface(color=Ink,shape=RoundedCornerShape(topStart=22.dp,topEnd=22.dp)){Column(Modifier.padding(20.dp),verticalArrangement=Arrangement.spacedBy(8.dp)){
            Row(verticalAlignment=Alignment.CenterVertically){Column(Modifier.weight(1f)){Text("${vm.cart.values.sum()} items in basket",color=Color(0xFFBFCBC3),fontSize=12.sp);Text(Money.usd(total),fontSize=30.sp,fontWeight=FontWeight.Bold,color=Color.White)};if(vm.cart.isNotEmpty())TextButton(onClick={vm.clear()}){Text("Clear",color=Color.White)}}
            Button(onClick={pay=true},enabled=vm.cart.isNotEmpty()&&s.shift!=null&&!vm.busy,modifier=Modifier.fillMaxWidth(),colors=ButtonDefaults.buttonColors(containerColor=Gold,contentColor=Ink)){Text("Take payment",fontWeight=FontWeight.Bold)}
        }}
    }
    if(pay)Payment(vm,s,total){pay=false}
}

@OptIn(ExperimentalLayoutApi::class)
@Composable private fun Payment(vm:MerchantModel,s:ShopState,total:Long,onDismiss:()->Unit){
    var method by rememberSaveable{mutableStateOf("USD cash")};var amount by rememberSaveable{mutableStateOf(Money.decimal(total))};var rate by rememberSaveable{mutableStateOf("26.80")};var phone by rememberSaveable{mutableStateOf("")};var keep by rememberSaveable{mutableStateOf(false)};var tenders by remember{mutableStateOf<List<Tender>>(emptyList())};var error by remember{mutableStateOf<String?>(null)}
    val paid=tenders.sumOf{it.base};val change=(paid-total).coerceAtLeast(0)
    AlertDialog(onDismissRequest={if(!vm.busy)onDismiss()},title={Text("Take payment",fontFamily=FontFamily.Serif)},text={Column(Modifier.verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(10.dp)){
        LabelValue("Basket total",Money.usd(total),true)
        vm.cart.forEach{(id,q)->val p=s.products.first{it.id==id};LabelValue("$q × ${p.name}",Money.usd(p.price*q))}
        HorizontalDivider()
        FlowRow(horizontalArrangement=Arrangement.spacedBy(6.dp)){listOf("USD cash","ZiG cash","EcoCash record","Card demo","Shop credit").forEach{m->FilterChip(selected=method==m,onClick={method=m;amount=""},label={Text(m,fontSize=11.sp)})}}
        if(method=="Card demo")Text("Simulated approval only. No card is charged.",fontSize=12.sp,color=Muted)
        if(method=="EcoCash record")Text("Record a payment you have independently confirmed. This app does not verify or move EcoCash funds.",fontSize=12.sp,color=Muted)
        AmountField(amount,{amount=it},if(method=="ZiG cash")"Amount · ZiG" else "Amount · USD")
        if(method=="ZiG cash")AmountField(rate,{rate=it},"ZiG per USD · recorded with payment")
        if(method=="Shop credit")OutlinedTextField(phone,{phone=it},label={Text("Customer phone")},singleLine=true,keyboardOptions=KeyboardOptions(keyboardType=KeyboardType.Phone),modifier=Modifier.fillMaxWidth())
        OutlinedButton(onClick={try{val t=Tender(method,Money.parse(amount),rate,phone);require(t.amount>0&&t.base>0){"Enter a positive amount"};tenders=tenders+t;amount=Money.decimal((total-tenders.sumOf{it.base}).coerceAtLeast(0));error=null}catch(e:Exception){error=e.message}},enabled=!vm.busy,modifier=Modifier.fillMaxWidth()){Text("Add payment")}
        tenders.forEachIndexed{i,t->Row(verticalAlignment=Alignment.CenterVertically){Text("${t.method}: ${Money.usd(t.base)}",Modifier.weight(1f),fontSize=13.sp);IconButton(onClick={tenders=tenders.filterIndexed{j,_->j!=i}},modifier=Modifier.size(32.dp)){Icon(Icons.Outlined.Close,"Remove payment ${i+1}")}}}
        LabelValue(if(paid<total)"Still to pay"else"Change",Money.usd(if(paid<total)total-paid else change),true)
        if(change>0){Row(verticalAlignment=Alignment.CenterVertically){Checkbox(keep,{keep=it});Text("Save change as shop credit",fontSize=12.sp)};if(keep)OutlinedTextField(phone,{phone=it},label={Text("Customer phone")},singleLine=true,keyboardOptions=KeyboardOptions(keyboardType=KeyboardType.Phone),modifier=Modifier.fillMaxWidth())}
        if(error!=null)Text(error!!,color=MaterialTheme.colorScheme.error)
        if(vm.message!=null)Text(vm.message!!,color=MaterialTheme.colorScheme.error,fontSize=12.sp)
    }},confirmButton={Button(onClick={vm.checkout(tenders,if(keep&&change>0)phone else null,onDismiss)},enabled=paid>=total&&tenders.isNotEmpty()&&!vm.busy){Text("Complete sale")}},dismissButton={TextButton(onClick=onDismiss,enabled=!vm.busy){Text("Back")}})
}

@Composable private fun Receipt(e:Entry,onDismiss:()->Unit){AlertDialog(onDismissRequest=onDismiss,title={Text(if(e.type=="cash_up")"Shift closed" else "Sale recorded",fontFamily=FontFamily.Serif)},text={Column(Modifier.verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(12.dp)){
    Text("MAI RUDO’S TUCKSHOP",fontWeight=FontWeight.Bold,letterSpacing=1.sp);Text("Record #${e.seq} · ${date(e.time)}",fontSize=12.sp,color=Muted)
    if(e.type=="sale"){val items=e.payload.getJSONArray("items");for(i in 0 until items.length()){val p=items.getJSONObject(i);LabelValue("${p.getInt("qty")} × ${p.getString("name")}",Money.usd(p.getInt("qty")*p.getLong("price")))};HorizontalDivider();LabelValue("Total",Money.usd(e.payload.getLong("total")),true);LabelValue(if(e.payload.getBoolean("creditChange"))"Change saved as credit"else"Cash change",Money.usd(e.payload.getLong("change")))}
    else {LabelValue("USD counted",Money.usd(e.payload.getLong("countedUsd")));LabelValue("USD expected",Money.usd(e.payload.getLong("expectedUsd")));LabelValue("ZiG counted",Money.decimal(e.payload.getLong("countedZig")));LabelValue("ZiG expected",Money.decimal(e.payload.getLong("expectedZig")));LabelValue("Variance · USD equivalent",Money.usd(e.payload.getLong("variance")),true)}
    Text("Saved on this device. Synchronization is tracked separately.",fontSize=12.sp,color=Pine)
    Text("Non-fiscal receipt · demonstration\n${e.hash.take(16)}",fontSize=10.sp,color=Muted,fontFamily=FontFamily.Monospace)
}},confirmButton={Button(onClick=onDismiss){Text("Done")}})}

@Composable private fun Stock(vm:MerchantModel,s:ShopState){var selected by remember{mutableStateOf<Product?>(null)};var search by rememberSaveable{mutableStateOf("")};var add by remember{mutableStateOf(false)}
    LazyColumn(Modifier.fillMaxSize(),contentPadding=PaddingValues(20.dp),verticalArrangement=Arrangement.spacedBy(10.dp)){
        item{Heading("On your shelves","Stock that adds up.","${s.products.sumOf{it.stock}} units · ${Money.usd(s.products.sumOf{it.stock*it.cost})} at cost")}
        item{OutlinedTextField(search,{search=it},label={Text("Search stock")},singleLine=true,modifier=Modifier.fillMaxWidth())}
        if(vm.actor=="Owner")item{OutlinedButton(onClick={add=true},modifier=Modifier.fillMaxWidth()){Icon(Icons.Outlined.Add,null);Text("Add product")}}
        items(s.products.filter{it.name.contains(search,true)},key={it.id}){p->Surface(color=Color.White,shape=RoundedCornerShape(14.dp),modifier=Modifier.fillMaxWidth().clickable(enabled=vm.actor=="Owner"){selected=p}){Row(Modifier.padding(16.dp),verticalAlignment=Alignment.CenterVertically){Column(Modifier.weight(1f)){Text(p.name,fontWeight=FontWeight.SemiBold);Text("Cost ${Money.usd(p.cost)} · Sell ${Money.usd(p.price)}",fontSize=12.sp,color=Muted);if(p.stock<=5)Text("Running low · reorder soon",fontSize=11.sp,color=Color(0xFFAA5E21))};Column(horizontalAlignment=Alignment.End){Text(p.stock.toString(),fontSize=26.sp,fontFamily=FontFamily.Serif);Text("on hand",fontSize=10.sp,color=Muted)}}}}
        item{Text(if(vm.actor=="Owner")"Tap a product to receive a delivery or record waste. Deliveries create a supplier payable."else"Ask the owner to receive stock or record waste.",fontSize=12.sp,color=Muted)}
    }
    if(add){var name by rememberSaveable{mutableStateOf("")};var price by rememberSaveable{mutableStateOf("")};var cost by rememberSaveable{mutableStateOf("")};var category by rememberSaveable{mutableStateOf("Other")}
        AlertDialog(onDismissRequest={add=false},title={Text("Add a product")},text={Column(Modifier.verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(10.dp)){OutlinedTextField(name,{name=it},label={Text("Product name")});OutlinedTextField(category,{category=it},label={Text("Category")});AmountField(price,{price=it},"Shelf price · USD");AmountField(cost,{cost=it},"Unit cost · USD");Text("Starts with zero stock. Receive a delivery to add units.",fontSize=12.sp,color=Muted)}},confirmButton={Button(onClick={vm.act("Product added"){vm.store.createProduct(vm.actor!!,name,category,Money.parse(price),Money.parse(cost))};add=false}){Text("Save product")}},dismissButton={TextButton(onClick={add=false}){Text("Cancel")}})
    }
    selected?.let{p->var qty by rememberSaveable(p.id){mutableStateOf("")};var cost by rememberSaveable(p.id){mutableStateOf(Money.decimal(p.cost))};var price by rememberSaveable(p.id){mutableStateOf(Money.decimal(p.price))};var waste by remember{mutableStateOf(false)};var reason by remember{mutableStateOf("")}
        AlertDialog(onDismissRequest={selected=null},title={Text(p.name)},text={Column(Modifier.verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(10.dp)){Row(verticalAlignment=Alignment.CenterVertically){Switch(waste,{waste=it});Text("Record waste",Modifier.padding(start=8.dp))};AmountField(qty,{qty=it},"Quantity · whole units");if(!waste){AmountField(cost,{cost=it},"Unit cost · USD");AmountField(price,{price=it},"Shelf price · USD");Text("Received on supplier credit",fontSize=12.sp,color=Muted)}else OutlinedTextField(reason,{reason=it},label={Text("Reason")})}},confirmButton={Button(onClick={vm.act("Stock updated"){val q=qty.toIntOrNull()?:error("Enter a whole quantity");if(waste)vm.store.waste(vm.actor!!,p.id,q,reason)else vm.store.receive(vm.actor!!,p.id,q,Money.parse(cost),Money.parse(price))};selected=null},enabled=!vm.busy){Text(if(waste)"Record waste"else"Receive stock")}},dismissButton={TextButton(onClick={selected=null}){Text("Cancel")}})
    }
}

private fun date(time:Long)=SimpleDateFormat("dd MMM · HH:mm",Locale.UK).format(Date(time))
@Composable private fun OwnerOnly(vm:MerchantModel,content: @Composable () -> Unit){if(vm.actor=="Owner")content()else Column(Modifier.padding(24.dp)){Heading("Owner access","Your till is ready.","Financial reports and settings are available to the owner.");OutlinedButton(onClick={vm.lock()}){Text("Switch staff")}}}

@Composable private fun Today(vm:MerchantModel,s:ShopState){OwnerOnly(vm){
    var refund by remember{mutableStateOf<Entry?>(null)}
    val day=java.time.LocalDate.now();val zone=java.time.ZoneId.systemDefault();val todays=s.entries.filter{java.time.Instant.ofEpochMilli(it.time).atZone(zone).toLocalDate()==day}
    val sales=todays.filter{it.type=="sale"}.sumOf{it.payload.getLong("total")}-todays.filter{it.type=="refund"}.sumOf{it.payload.getLong("total")}
    val low=s.products.filter{it.stock<=5}
    LazyColumn(contentPadding=PaddingValues(20.dp),verticalArrangement=Arrangement.spacedBy(12.dp)){
        item{Heading("The owner’s view","How’s the shop?",SimpleDateFormat("EEEE, d MMMM",Locale.UK).format(Date()))}
        item{Surface(color=Pine,shape=RoundedCornerShape(20.dp)){Column(Modifier.fillMaxWidth().padding(22.dp)){Text("TODAY’S NET SALES",color=Color(0xFFCCDCCD),fontSize=10.sp,letterSpacing=2.sp);Text(Money.usd(sales),color=Color.White,fontSize=42.sp,fontFamily=FontFamily.Serif);Text("${todays.count{it.type=="sale"}} sales · ${s.shift?.let{"shift open"}?:"till closed"}",color=Color(0xFFCCDCCD),fontSize=13.sp)}}}
        item{Panel{Text("Your shop briefing",fontWeight=FontWeight.SemiBold);Text(if(low.isEmpty())"Your shelves are stocked. No products are below the five-unit alert level."else"${low.joinToString{it.name}} need restocking.",fontSize=14.sp);Text("${s.pending} records are waiting for server acknowledgement.",fontSize=13.sp,color=Muted);val close=s.entries.firstOrNull{it.type=="cash_up"};if(close!=null)Text("Last cash-up variance: ${Money.usd(close.payload.getLong("variance"))}.",fontSize=13.sp)}}
        item{Text("Recent activity",fontSize=21.sp,fontFamily=FontFamily.Serif)}
        if(s.entries.isEmpty())item{Text("Your first sale will appear here.")}
        items(s.entries.take(40),key={it.id}){e->Panel{Row{Column(Modifier.weight(1f)){Text(e.payload.optString("memo",e.type),fontSize=14.sp,fontWeight=FontWeight.SemiBold);Text("#${e.seq} · ${date(e.time)} · ${e.actor}",fontSize=11.sp,color=Muted)};Text(if(e.synced)"Synced"else"Local",fontSize=10.sp,color=Pine)};if(e.type=="sale"){LabelValue("Sale total",Money.usd(e.payload.getLong("total")));Row{TextButton(onClick={vm.receipt=e}){Text("Receipt")};if(s.entries.none{it.type=="refund"&&it.payload.optString("saleId")==e.id})TextButton(onClick={refund=e}){Text("Refund") }else Text("Refunded",fontSize=12.sp,color=Muted)}}}}
    }
    refund?.let{e->AlertDialog(onDismissRequest={refund=null},title={Text("Refund sale #${e.seq}?")},text={Text("Return all items to stock and pay ${Money.usd(e.payload.getLong("total"))} from the USD drawer. This creates a reversing entry. It does not reverse a card or EcoCash payment with a provider.")},confirmButton={Button(onClick={vm.act("Refund recorded"){vm.store.refund(vm.actor!!,e.id)};refund=null}){Text("Confirm refund")}},dismissButton={TextButton(onClick={refund=null}){Text("Cancel")}})}
}}

@Composable private fun Books(vm:MerchantModel,s:ShopState){OwnerOnly(vm){
    val b=s.balances;val revenue=-(b["Sales"]?:0);val cogs=b["Cost of sales"]?:0;val costs=listOf("Expenses","Waste","Cash variance","Stock rounding").sumOf{b[it]?:0};val profit=revenue-cogs-costs
    val assets=listOf("Cash USD","Cash ZiG","EcoCash","Card receivable","Inventory").sumOf{b[it]?:0}
    val liabilities=-(b["Customer credit"]?:0)-(b["Supplier payable"]?:0);val equity=-(b["Capital"]?:0)+profit
    val context=androidx.compose.ui.platform.LocalContext.current
    val export=rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/csv")){uri->if(uri!=null)vm.act("Ledger exported"){context.contentResolver.openOutputStream(uri)!!.bufferedWriter().use{it.write(vm.store.csv())}}}
    LazyColumn(contentPadding=PaddingValues(20.dp),verticalArrangement=Arrangement.spacedBy(14.dp)){
        item{Heading("Every entry accounted for","Your books, together.","All recorded trading · reporting currency USD")}
        item{Panel{Text("Income statement",fontSize=20.sp,fontFamily=FontFamily.Serif);LabelValue("Net sales",Money.usd(revenue));LabelValue("Cost of sales",Money.usd(cogs));LabelValue("Gross profit",Money.usd(revenue-cogs),true);LabelValue("Expenses, waste & variances",Money.usd(costs));HorizontalDivider();LabelValue("Net profit",Money.usd(profit),true)}}
        item{Panel{Text("Financial position",fontSize=20.sp,fontFamily=FontFamily.Serif);LabelValue("Assets",Money.usd(assets));LabelValue("Liabilities",Money.usd(liabilities));LabelValue("Equity including profit",Money.usd(equity));Text(if(assets==liabilities+equity)"Position balances"else"Review required",color=Pine,fontSize=12.sp)}}
        item{Panel{Text("Drawer & payment balances",fontSize=20.sp,fontFamily=FontFamily.Serif);LabelValue("USD cash",Money.usd(b["Cash USD"]?:0));LabelValue("ZiG cash · native currency",Money.decimal(s.zig)+" ZiG");LabelValue("EcoCash · manually recorded",Money.usd(b["EcoCash"]?:0));LabelValue("Card receivable · simulated",Money.usd(b["Card receivable"]?:0));LabelValue("Customer credit owed",Money.usd(-(b["Customer credit"]?:0)));LabelValue("Supplier payable",Money.usd(-(b["Supplier payable"]?:0)))}}
        item{Panel{Text("Trial balance",fontSize=20.sp,fontFamily=FontFamily.Serif);b.filter{it.value!=0L}.toSortedMap().forEach{(a,v)->LabelValue(a,Money.usd(kotlin.math.abs(v))+if(v>=0)" Dr"else" Cr")};HorizontalDivider();val debit=b.values.filter{it>0}.sum();val credit=-b.values.filter{it<0}.sum();LabelValue("Debits",Money.usd(debit));LabelValue("Credits",Money.usd(credit));Text(if(debit==credit)"Balanced to the cent"else"Review required",color=Pine,fontSize=12.sp)}}
        item{Button(onClick={export.launch("paybus-ledger-${java.time.LocalDate.now()}.csv")},modifier=Modifier.fillMaxWidth()){Icon(Icons.Outlined.Download,null);Spacer(Modifier.width(8.dp));Text("Export ledger CSV")};Text("Management records only. Not a fiscal invoice or certified tax return.",fontSize=11.sp,color=Muted,modifier=Modifier.padding(top=8.dp))}
    }
}}

@Composable private fun More(vm:MerchantModel,s:ShopState){
    var cashup by remember{mutableStateOf(false)};var expense by remember{mutableStateOf(false)};var sync by remember{mutableStateOf(false)}
    LazyColumn(contentPadding=PaddingValues(20.dp),verticalArrangement=Arrangement.spacedBy(14.dp)){
        item{Heading("Keep things in order","The working day.","Signed in as ${vm.actor}")}
        item{Panel{Text("Shift controls",fontSize=20.sp,fontFamily=FontFamily.Serif);Text(s.shift?.let{"Open · started by $it"}?:"Till closed",color=Muted);Button(onClick={if(s.shift==null)vm.act(){vm.store.openShift(vm.actor!!)}else cashup=true},enabled=!vm.busy,modifier=Modifier.fillMaxWidth()){Text(if(s.shift==null)"Open shift"else"Close shift & count cash")};if(vm.actor=="Owner")OutlinedButton(onClick={expense=true},modifier=Modifier.fillMaxWidth()){Text("Record an expense")}}}
        if(vm.actor=="Owner"){
            item{Panel{Text("Customer change credit",fontSize=20.sp,fontFamily=FontFamily.Serif);if(s.credits.isEmpty())Text("No customer credit yet.",fontSize=13.sp,color=Muted);s.credits.filter{it.value>0}.forEach{(p,v)->LabelValue("•••• ${p.takeLast(4)}",Money.usd(v))}}}
            item{Panel{Text("Record & synchronization",fontSize=20.sp,fontFamily=FontFamily.Serif);Text("${s.entries.size} permanent entries · ${s.pending} waiting",fontSize=13.sp,color=Muted);OutlinedButton(onClick={sync=true},modifier=Modifier.fillMaxWidth()){Text("Sync settings")};OutlinedButton(onClick={vm.act(){require(vm.store.verify()){"Ledger verification failed"};vm.message="Fingerprints and trial balance verified"}},modifier=Modifier.fillMaxWidth()){Text("Verify ledger integrity")};Text("Sales are stored locally first. Closing the app does not erase them.",fontSize=12.sp,color=Muted)}}
        }
        item{OutlinedButton(onClick={vm.lock()},modifier=Modifier.fillMaxWidth()){Icon(Icons.Outlined.Lock,null);Spacer(Modifier.width(8.dp));Text("Lock / switch staff")}}
        item{Text("PAYBUS 0.1 · MERCHANT PROTOTYPE",fontSize=10.sp,letterSpacing=1.sp,color=Muted);Text("Sample business, demo PINs, simulated cards. No real payment processing, lending or fiscalisation is enabled.",fontSize=12.sp,color=Muted,modifier=Modifier.padding(top=6.dp))}
    }
    if(cashup){var usd by rememberSaveable{mutableStateOf("")};var zig by rememberSaveable{mutableStateOf("")};var rate by rememberSaveable{mutableStateOf("26.80")}
        AlertDialog(onDismissRequest={cashup=false},title={Text("Count before you compare")},text={Column(Modifier.verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(12.dp)){Text("Count the physical cash. Expected totals appear after you submit.",fontSize=13.sp,color=Muted);AmountField(usd,{usd=it},"USD counted");AmountField(zig,{zig=it},"ZiG counted");AmountField(rate,{rate=it},"ZiG per USD")}},confirmButton={Button(onClick={vm.act(){val id=vm.store.cashUp(vm.actor!!,Money.parse(usd),Money.parse(zig),rate);vm.receipt=vm.store.state().entries.first{it.id==id}};cashup=false},enabled=!vm.busy){Text("Submit count")}},dismissButton={TextButton(onClick={cashup=false}){Text("Cancel")}})
    }
    if(expense){var amount by rememberSaveable{mutableStateOf("")};var memo by rememberSaveable{mutableStateOf("")};AlertDialog(onDismissRequest={expense=false},title={Text("Record an expense")},text={Column(verticalArrangement=Arrangement.spacedBy(12.dp)){AmountField(amount,{amount=it},"Amount · USD cash");OutlinedTextField(memo,{memo=it},label={Text("Description")});Text("Paid from the USD drawer.",fontSize=12.sp,color=Muted)}},confirmButton={Button(onClick={vm.act("Expense recorded"){vm.store.expense(vm.actor!!,Money.parse(amount),memo)};expense=false}){Text("Save expense")}},dismissButton={TextButton(onClick={expense=false}){Text("Cancel")}})}
    if(sync)SyncSettings(vm){sync=false}
}

@Composable private fun SyncSettings(vm:MerchantModel,onDismiss:()->Unit){val context=androidx.compose.ui.platform.LocalContext.current;val prefs=remember{context.getSharedPreferences("sync",Context.MODE_PRIVATE)};var url by rememberSaveable{mutableStateOf(prefs.getString("url","")!!)};var token by rememberSaveable{mutableStateOf(runCatching { SecretVault.open(prefs.getString("credential","")!!) }.getOrDefault(""))}
    AlertDialog(onDismissRequest=onDismiss,title={Text("Sync your records")},text={Column(Modifier.verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(12.dp)){Text("Connect to your development event receiver. Until configured, all records remain on this device.",fontSize=13.sp,color=Muted);OutlinedTextField(url,{url=it},label={Text("Server URL")},placeholder={Text("http://10.0.2.2:8787")},singleLine=true);OutlinedTextField(token,{token=it},label={Text("Server token")},visualTransformation=PasswordVisualTransformation(),singleLine=true);Text("Automatic retry runs when a network is available. A server acknowledgement marks each record as synced.",fontSize=12.sp,color=Muted);if(vm.message!=null)Text(vm.message!!,fontSize=12.sp,color=Pine)}},confirmButton={Button(onClick={prefs.edit().putString("url",url.trim()).putString("credential",SecretVault.seal(token)).remove("token").apply();vm.sync(url.trim(),token)},enabled=url.isNotBlank()&&token.isNotBlank()&&!vm.busy){Text("Save & sync")}},dismissButton={TextButton(onClick=onDismiss){Text("Done")}})
}



