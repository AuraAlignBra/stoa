package com.boeblackforge.app
import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteOpenHelper
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.UUID
import org.json.JSONArray
import org.json.JSONObject
private val bg=Color(0xFF090B0E);private val panel=Color(0xFF171B21);private val orange=Color(0xFFFF7A1A);private val muted=Color(0xFF9BA3AE)
data class Entry(val id:String,val title:String,val note:String,val stage:String,val amount:Double)
class ForgeDB(c:Context):SQLiteOpenHelper(c,"blackforge.db",null,1){
 override fun onCreate(d:android.database.sqlite.SQLiteDatabase){d.execSQL("CREATE TABLE entries(id TEXT PRIMARY KEY,kind TEXT,title TEXT,note TEXT,stage TEXT,amount REAL,created INTEGER)")}
 override fun onUpgrade(d:android.database.sqlite.SQLiteDatabase,o:Int,n:Int){}
 fun list(k:String):List<Entry>{val a=mutableListOf<Entry>();readableDatabase.rawQuery("SELECT id,title,note,stage,amount FROM entries WHERE kind=? ORDER BY created DESC",arrayOf(k)).use{c->while(c.moveToNext())a+=Entry(c.getString(0),c.getString(1),c.getString(2),c.getString(3),c.getDouble(4))};return a}
 fun add(k:String,t:String,n:String,a:Double){val v=ContentValues().apply{put("id",UUID.randomUUID().toString());put("kind",k);put("title",t);put("note",n);put("stage","New");put("amount",a);put("created",System.currentTimeMillis())};writableDatabase.insertOrThrow("entries",null,v)}
 fun advance(k:String,e:Entry){val s=when(k){"Opportunity"->listOf("New","Researching","Validated","Building","Rejected");"Customer"->listOf("New","Contacted","Replied","Qualified","Proposal","Won","Lost");"Experiment"->listOf("New","Running","Passed","Failed");"Product"->listOf("Idea","Scoping","MVP","Live");else->listOf("Draft","Active","For sale","Retired")};writableDatabase.update("entries",ContentValues().apply{put("stage",s[(s.indexOf(e.stage).coerceAtLeast(0)+1)%s.size])},"id=?",arrayOf(e.id))}
 fun delete(id:String){writableDatabase.delete("entries","id=?",arrayOf(id))}
 fun exportJson():String {
  val all=listOf("Opportunity","Customer","Experiment","Product","Asset").flatMap{k->list(k).map{e->k to e}}
  val records=JSONArray()
  all.forEach{(kind,e)->records.put(JSONObject().put("kind",kind).put("id",e.id).put("title",e.title).put("note",e.note).put("stage",e.stage).put("amount",e.amount))}
  return JSONObject().put("format","blackforge-export-v1").put("records",records).toString(2)
 }
 fun restoreJson(raw:String):Int {
  val root=JSONObject(raw)
  require(root.optString("format")=="blackforge-export-v1") { "Not a Black Forge backup" }
  val records=root.optJSONArray("records") ?: throw IllegalArgumentException("Backup has no records")
  require(records.length()<=10000) { "Backup exceeds 10,000 records" }
  val allowed=setOf("Opportunity","Customer","Experiment","Product","Asset")
  val db=writableDatabase
  db.beginTransaction()
  try {
   db.delete("entries",null,null)
   var count=0
   for(i in 0 until records.length()) {
    val item=records.getJSONObject(i)
    val kind=item.optString("kind")
    val title=item.optString("title").trim()
    require(kind in allowed && title.length in 2..160) { "Invalid record at row ${i+1}" }
    val amount=item.optDouble("amount",0.0)
    require(amount.isFinite()) { "Invalid amount at row ${i+1}" }
    val values=ContentValues().apply {
     put("id",item.optString("id").takeIf{it.isNotBlank()} ?: UUID.randomUUID().toString())
     put("kind",kind);put("title",title);put("note",item.optString("note"))
     put("stage",item.optString("stage").ifBlank{"New"});put("amount",amount)
     put("created",System.currentTimeMillis())
    }
    db.insertOrThrow("entries",null,values);count++
   }
   db.setTransactionSuccessful()
   return count
  } finally { db.endTransaction() }
 }
}
class MainActivity:ComponentActivity(){override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState);val db=ForgeDB(this);setContent{MaterialTheme(colorScheme=darkColorScheme(primary=orange,background=bg,surface=panel)){Forge(db)}}}}
@Composable fun Forge(db:ForgeDB){
 val tabs=listOf("Opportunity","Survival","Customer","Experiment","Product","Asset")
 var tab by remember{mutableIntStateOf(0)}
 var revision by remember{mutableIntStateOf(0)}
 var adding by remember{mutableStateOf(false)}
 val contextForExport=androidx.compose.ui.platform.LocalContext.current
 val exportLauncher=rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")){uri->
  if(uri!=null) contextForExport.contentResolver.openOutputStream(uri)?.use{it.write(db.exportJson().toByteArray(Charsets.UTF_8))}
 }
 val importLauncher=rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()){uri->
  if(uri!=null) try {
   val raw=contextForExport.contentResolver.openInputStream(uri)?.bufferedReader()?.use{it.readText()} ?: error("Could not read backup")
   val count=db.restoreJson(raw)
   android.widget.Toast.makeText(contextForExport,"Restored $count records",android.widget.Toast.LENGTH_LONG).show()
   revision++
  } catch(e:Exception) {
   android.widget.Toast.makeText(contextForExport,"Restore failed: ${e.message ?: "invalid backup"}",android.widget.Toast.LENGTH_LONG).show()
  }
 }
 val kind=if(tab==0)"Opportunity" else tabs[tab];val rows=remember(revision,kind){if(tab==1)emptyList() else db.list(kind)}
 Scaffold(containerColor=bg,topBar={Column(Modifier.fillMaxWidth().background(bg).padding(20.dp)){Row(verticalAlignment=Alignment.CenterVertically){Box(Modifier.size(9.dp).background(orange,RoundedCornerShape(50)));Spacer(Modifier.width(9.dp));Text("BOE / BLACK FORGE",color=orange,fontWeight=FontWeight.Black,fontSize=12.sp,letterSpacing=2.sp);Spacer(Modifier.weight(1f));Text("OFFLINE FIRST",color=muted,fontSize=9.sp);TextButton(onClick={importLauncher.launch(arrayOf("application/json","text/json"))}){Text("IMPORT",color=muted,fontSize=9.sp)}
 IconButton(onClick={exportLauncher.launch("blackforge-backup.json")}){Icon(Icons.Default.FileDownload,"Export backup",tint=orange)}};Text("Build what survives.",color=Color.White,fontSize=29.sp,fontWeight=FontWeight.Black,modifier=Modifier.padding(top=18.dp));Text("Evidence before expenditure. Revenue before vanity.",color=muted,fontSize=12.sp)}},bottomBar={NavigationBar(containerColor=panel){tabs.forEachIndexed{i,s->NavigationBarItem(selected=tab==i,onClick={tab=i},icon={Text(listOf("⌖","₨","◎","⚒","▣","◆")[i])},label={Text(when(s){"Opportunity"->"Radar";"Customer"->"Customers";"Asset"->"Vault";else->s},fontSize=9.sp)},colors=NavigationBarItemDefaults.colors(selectedIconColor=orange,selectedTextColor=orange,indicatorColor=orange.copy(alpha=.12f),unselectedTextColor=muted))}}},floatingActionButton={if(tab!=1)FloatingActionButton(onClick={adding=true},containerColor=orange,contentColor=Color.Black){Icon(Icons.Default.Add,"Add")}}){pad->
 Column(Modifier.padding(pad).fillMaxSize().padding(horizontal=16.dp)){when(tab){
 0->{val all=remember(revision){db.list("Opportunity")};Row(Modifier.fillMaxWidth().padding(vertical=12.dp),horizontalArrangement=Arrangement.spacedBy(8.dp)){Metric("OPPORTUNITIES",all.size.toString(),Modifier.weight(1f));Metric("VALIDATED",all.count{it.stage=="Validated"}.toString(),Modifier.weight(1f));Metric("CUSTOMERS WON",db.list("Customer").count{it.stage=="Won"}.toString(),Modifier.weight(1f))};Heading("Opportunity Hunter","Find expensive problems with reachable buyers.");Entries("Opportunity",all,db){revision++}}
 1->Survival()
 2->{Heading("Customer Hunter","Track prospects from first contact to paid work.");Entries(kind,rows,db){revision++}}
 3->{Heading("Validation Lab","Run cheap experiments and record outcomes.");Entries(kind,rows,db){revision++}}
 4->{Heading("Product Foundry","Turn validated demand into offers, MVPs and delivery assets.");Entries(kind,rows,db){revision++}}
 5->{Heading("Ownership Vault","Catalogue products, domains, source, processes and intellectual property.");Entries(kind,rows,db){revision++}}
 };if(tab==0&&rows.isEmpty())Text("Start by recording a specific problem and the buyer who experiences it.",color=muted,fontSize=12.sp,modifier=Modifier.padding(top=8.dp))}
 }
 if(adding)AddEntry(kind,db,{adding=false;revision++},{adding=false})
}
@Composable fun Heading(t:String,s:String){Text(t,color=Color.White,fontSize=20.sp,fontWeight=FontWeight.Bold,modifier=Modifier.padding(top=12.dp));Text(s,color=muted,fontSize=11.sp,modifier=Modifier.padding(top=4.dp,bottom=12.dp))}
@Composable fun Metric(l:String,v:String,m:Modifier){Column(m.background(panel,RoundedCornerShape(12.dp)).padding(11.dp)){Text(v,color=orange,fontSize=22.sp,fontWeight=FontWeight.Bold);Text(l,color=muted,fontSize=8.sp,letterSpacing=1.sp)}}
@Composable fun Entries(k:String,list:List<Entry>,db:ForgeDB,change:()->Unit){if(list.isEmpty()){Text("No records yet. Add your first one to start building evidence.",color=muted,fontSize=12.sp,modifier=Modifier.padding(vertical=24.dp));return};LazyColumn(verticalArrangement=Arrangement.spacedBy(9.dp),contentPadding=PaddingValues(bottom=20.dp)){items(list,key={it.id}){e->Card(colors=CardDefaults.cardColors(containerColor=panel)){Column(Modifier.fillMaxWidth().padding(14.dp)){Row(verticalAlignment=Alignment.CenterVertically){Text(e.title,color=Color.White,fontWeight=FontWeight.SemiBold,modifier=Modifier.weight(1f));Text(e.stage.uppercase(),color=orange,fontSize=9.sp)};if(e.note.isNotBlank())Text(e.note,color=muted,fontSize=12.sp,modifier=Modifier.padding(top=6.dp));if(e.amount>0)Text("Value / cost: R"+String.format("%.2f",e.amount),color=muted,fontSize=10.sp);Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.End){TextButton(onClick={db.advance(k,e);change()}){Text("Advance stage")};IconButton(onClick={db.delete(e.id);change()}){Icon(Icons.Default.Delete,"Delete",tint=muted)}}}}}}}
@Composable fun Survival(){var price by remember{mutableStateOf("1200")};var cost by remember{mutableStateOf("250")};var fixed by remember{mutableStateOf("5000")};val p=price.toDoubleOrNull()?:0.0;val c=cost.toDoubleOrNull()?:0.0;val f=fixed.toDoubleOrNull()?:0.0;val m=SurvivalMath.contribution(p,c);val be=SurvivalMath.breakEvenUnits(p,c,f);Heading("Survival Engine","Know the unit economics before you spend.");NumberInput("Price / revenue per sale (ZAR)",price){price=it};NumberInput("Variable cost per sale (ZAR)",cost){cost=it};NumberInput("Monthly fixed costs (ZAR)",fixed){fixed=it};Spacer(Modifier.height(12.dp));Metric("CONTRIBUTION PER SALE","R"+String.format("%.2f",m),Modifier.fillMaxWidth());Metric("CONTRIBUTION MARGIN",SurvivalMath.marginPercent(p,c)?.let{String.format("%.1f%%",it)}?:"—",Modifier.fillMaxWidth().padding(top=8.dp));Metric("BREAK-EVEN SALES / MONTH",be?.toString()?: "Not viable at these inputs",Modifier.fillMaxWidth().padding(top=8.dp));Text("Estimate only. Include owner salary, tax, finance and hidden costs in fixed costs.",color=muted,fontSize=10.sp,modifier=Modifier.padding(top=10.dp))}
@Composable fun NumberInput(label:String,value:String,onChange:(String)->Unit){OutlinedTextField(value=value,onValueChange={onChange(it.filter{c->c.isDigit()||c=='.'})},label={Text(label,fontSize=11.sp)},keyboardOptions=KeyboardOptions(keyboardType=KeyboardType.Decimal),singleLine=true,modifier=Modifier.fillMaxWidth().padding(vertical=4.dp))}
@Composable fun AddEntry(k:String,db:ForgeDB,saved:()->Unit,close:()->Unit){var title by remember{mutableStateOf("")};var note by remember{mutableStateOf("")};var amount by remember{mutableStateOf("")};AlertDialog(onDismissRequest=close,title={Text("Add to "+k.lowercase()+" ledger")},text={Column{OutlinedTextField(title,{title=it},label={Text("Name / problem / buyer")},singleLine=true);OutlinedTextField(note,{note=it},label={Text("Evidence, context or next action")});OutlinedTextField(amount,{amount=it},label={Text("Value or cost (ZAR, optional)")},keyboardOptions=KeyboardOptions(keyboardType=KeyboardType.Decimal),singleLine=true)}},confirmButton={TextButton(onClick={if(title.trim().length>=2){db.add(k,title.trim(),note,amount.toDoubleOrNull()?:0.0);saved()}}){Text("Save",color=orange)}},dismissButton={TextButton(onClick=close){Text("Cancel")}})}
