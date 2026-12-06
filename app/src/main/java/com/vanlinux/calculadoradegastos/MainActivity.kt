package com.vanlinux.calculadoradegastos

import android.app.*
import android.content.*
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.text.InputType
import android.view.*
import android.view.inputmethod.InputMethodManager
import android.widget.*
import java.time.LocalDate
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*
import java.math.BigDecimal

class MainActivity : Activity() {
    private lateinit var store: Store
    private lateinit var root: LinearLayout
    private lateinit var amountView: TextView
    private lateinit var note: EditText
    private lateinit var balanceView: TextView
    private lateinit var modeButton: Button
    private lateinit var register: Button
    private var amount = "0"
    private var income = false
    private var reveal = false
    private val prefs by lazy { getSharedPreferences("settings", MODE_PRIVATE) }
    private val themes = arrayOf("Minimal oscuro", "Minimal claro", "Gruvbox", "AMOLED")
    private val colors = arrayOf(arrayOf("#171717","#292929","#EEEEEE","#A3A3A3","#A8C0A2"),arrayOf("#F6F5F2","#E7E5E1","#222222","#646464","#456747"),arrayOf("#282828","#3C3836","#EBDBB2","#A89984","#B8BB26"),arrayOf("#000000","#1C1C1C","#FFFFFF","#AAAAAA","#A8C0A2"))
    private fun c(i: Int) = Color.parseColor(colors[prefs.getInt("theme",0).coerceIn(0,3)][i])
    private fun dp(x: Int) = (x*resources.displayMetrics.density+0.5f).toInt()
    private fun today() = LocalDate.now().toString()
    private fun active() = store.periods().firstOrNull { today() >= it.start && today() <= it.end }
    private fun money(v: Long) = NumberFormat.getCurrencyInstance(Locale("es","MX")).format(BigDecimal.valueOf(v,2))
    private fun cents(v: String): Long? = runCatching { BigDecimal(v).movePointRight(2).longValueExact() }.getOrNull()?.takeIf { it in 1..999999999999L }
    override fun onCreate(savedInstanceState: Bundle?) { super.onCreate(savedInstanceState); store=Store(this); main(); exportId=savedInstanceState?.getLong("exportId")?.takeIf { it>0 }; if(savedInstanceState!=null){amount=savedInstanceState.getString("amount","0"); income=savedInstanceState.getBoolean("income"); note.setText(savedInstanceState.getString("note","")); updateAmount(); updateMode()} }
    override fun onSaveInstanceState(outState: Bundle) { super.onSaveInstanceState(outState); outState.putLong("exportId",exportId?:0); outState.putString("amount",amount); outState.putBoolean("income",income); outState.putString("note",note.text.toString()) }
    override fun onResume() { super.onResume(); if(::balanceView.isInitialized) { reveal=prefs.getBoolean("show",false); updateBalance() } }
    override fun onDestroy() { store.close(); super.onDestroy() }
    private fun bg(color: Int) = GradientDrawable().apply { setColor(color); cornerRadius=dp(12).toFloat() }
    private fun column() = LinearLayout(this).apply { orientation=LinearLayout.VERTICAL }
    private fun row() = LinearLayout(this).apply { orientation=LinearLayout.HORIZONTAL; gravity=Gravity.CENTER_VERTICAL }
    private fun text(s: String, size: Float=16f, color: Int=c(2)) = TextView(this).apply { text=s; textSize=size; setTextColor(color); gravity=Gravity.CENTER_VERTICAL; setPadding(dp(8),dp(6),dp(8),dp(6)) }
    private fun button(s: String, action: ()->Unit) = Button(this).apply { text=s; setAllCaps(false); textSize=16f; setTextColor(c(2)); background=bg(c(1)); minHeight=0; minimumHeight=0; setPadding(dp(8),dp(4),dp(8),dp(4)); setOnClickListener { action() } }
    private fun LinearLayout.full(v: View, h: Int=48) { addView(v,LinearLayout.LayoutParams(-1,if(h<0) h else dp(h)).apply { setMargins(0,dp(3),0,dp(3)) }) }
    private fun LinearLayout.cell(v: View, h: Int=48) { addView(v,LinearLayout.LayoutParams(0,dp(h),1f).apply { setMargins(dp(3),dp(3),dp(3),dp(3)) }) }
    private fun edit(hint: String, value: String="", numeric: Boolean=false) = EditText(this).apply { this.hint=hint; setText(value); setTextColor(c(2)); setHintTextColor(c(3)); textSize=16f; setSingleLine(true); inputType=if(numeric) InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL else InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_SENTENCES; setPadding(dp(10),dp(4),dp(10),dp(4)); background=bg(c(1)) }
    private fun hideKeyboard() { currentFocus?.let { (getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager).hideSoftInputFromWindow(it.windowToken,0); it.clearFocus() }; root.requestFocus() }
    private fun main() {
        reveal=prefs.getBoolean("show",false); amount="0"; income=false
        window.statusBarColor=c(0); window.navigationBarColor=c(0)
        window.decorView.systemUiVisibility=if(prefs.getInt("theme",0)==1) View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR or View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR else 0
        root=column().apply { setPadding(dp(14),dp(8),dp(14),dp(8)); setBackgroundColor(c(0)); isFocusableInTouchMode=true }
        val scroll=ScrollView(this).apply { isFillViewport=true; setBackgroundColor(c(0)); addView(root) }; setContentView(scroll)
        val header=row(); header.cell(button("Historial") { history() }); header.cell(button("Ajustes") { settings() }); root.full(header)
        root.full(text("Calculadora de gastos",20f).apply { gravity=Gravity.CENTER },38)
        balanceView=text("",18f,c(3)).apply { gravity=Gravity.CENTER; setOnClickListener { if(active()==null) periodDialog(null) else {reveal=!reveal; updateBalance()} }; contentDescription="Consultar u ocultar saldo" }; root.full(balanceView,64)
        modeButton=button("Gasto  −") { income=!income; updateMode() }; root.full(modeButton,44)
        amountView=text("$ 0",40f).apply { gravity=Gravity.END or Gravity.CENTER_VERTICAL; typeface=Typeface.create("sans-serif-light",Typeface.NORMAL) }; root.full(amountView,72)
        note=edit("Concepto (opcional)"); note.imeOptions=android.view.inputmethod.EditorInfo.IME_ACTION_DONE; note.setOnEditorActionListener { _,action,_ -> if(action==android.view.inputmethod.EditorInfo.IME_ACTION_DONE) { hideKeyboard(); true } else false }; root.full(note,46)
        listOf(listOf("7","8","9"),listOf("4","5","6"),listOf("1","2","3"),listOf(".","0","⌫")).forEach { keys -> val r=row(); keys.forEach { k -> r.cell(button(k) { key(k) }.apply { textSize=25f; if(k=="⌫") setOnLongClickListener { amount="0"; updateAmount(); true } },48) }; root.full(r,54) }
        register=button("Registrar gasto") { record() }.apply { setTextColor(c(4)); textSize=19f }; root.full(register,56)
        root.requestFocus(); updateBalance()
    }
    private fun updateMode() { modeButton.text=if(income) "Ingreso  +" else "Gasto  −"; register.text=if(income) "Registrar ingreso" else "Registrar gasto" }
    private fun updateBalance() { val p=active(); balanceView.text=if(p==null) "Sin periodo activo · Configurar" else "${p.start} — ${p.end}\n" + if(reveal) "Saldo: ${money(store.balance(p))}  ·  Ocultar/mostrar" else "Saldo: ••••••  ·  Consultar" }
    private fun updateAmount() { amountView.text="$ $amount" }
    private fun key(k: String) { amount=when { k=="⌫" -> amount.dropLast(1).ifEmpty { "0" }; k=="." -> if(amount.contains('.')) amount else "$amount."; amount.substringAfter('.',"").length>=2 && amount.contains('.') -> amount; amount.length>=12 -> amount; amount=="0" -> k; else -> amount+k }; updateAmount() }
    private fun msg(s: String) { Toast.makeText(this,s,Toast.LENGTH_SHORT).show() }
    private fun record() {
        val n=cents(amount) ?: return msg("Introduce un importe válido")
        val p=active() ?: return periodDialog(null)
        val before=store.balance(p); store.saveMovement(p.id,if(income) n else -n,note.text.toString().trim()); val after=store.balance(p)
        val wasIncome=income; amount="0"; income=false; updateMode(); note.setText(""); hideKeyboard(); updateAmount(); updateBalance()
        if(!wasIncome && after<=0) AlertDialog.Builder(this).setTitle("Límite alcanzado").setMessage("Has consumido el presupuesto del periodo. Puedes seguir registrando gastos.").setPositiveButton("Aceptar",null).show()
        else if(!wasIncome && prefs.getBoolean("warn",false) && before>p.budget/5 && after<=p.budget/5) AlertDialog.Builder(this).setTitle("Presupuesto próximo a agotarse").setMessage("Has consumido al menos el 80 % del presupuesto.").setPositiveButton("Aceptar",null).show()
        else msg(if(wasIncome) "Ingreso registrado" else "Gasto registrado")
    }
    private fun settings() {
        hideKeyboard(); val p=active(); val options= arrayOf("Configurar periodo activo / nuevo","Crear otro periodo","Tema","Mostrar saldo siempre","Aviso al 80 %")
        AlertDialog.Builder(this).setTitle("Ajustes").setItems(options) { _,i -> when(i) { 0 -> periodDialog(p); 1 -> periodDialog(null); 2 -> AlertDialog.Builder(this).setTitle("Tema").setSingleChoiceItems(themes,prefs.getInt("theme",0)) { d,n -> prefs.edit().putInt("theme",n).apply(); d.dismiss(); main() }.setNegativeButton("Cancelar",null).show(); 3 -> { val b=!prefs.getBoolean("show",false); prefs.edit().putBoolean("show",b).apply(); reveal=b; updateBalance(); msg(if(b) "Saldo visible" else "Saldo oculto") }; 4 -> { val b=!prefs.getBoolean("warn",false); prefs.edit().putBoolean("warn",b).apply(); msg(if(b) "Aviso activado" else "Aviso desactivado") } } }.setNegativeButton("Cerrar",null).show()
    }
    private fun dateField(v: LinearLayout,label: String,initial: String): TextView { v.full(text(label,14f,c(3)),32); val t=text(initial,18f); t.background=bg(c(1)); t.setOnClickListener { val d=LocalDate.parse(t.text); DatePickerDialog(this,{_,y,m,day->t.text=LocalDate.of(y,m+1,day).toString()},d.year,d.monthValue-1,d.dayOfMonth).show() }; v.full(t); return t }
    private fun dialogColumn() = column().apply { setPadding(dp(20),dp(8),dp(20),dp(8)); isFocusableInTouchMode=true }
    private fun periodDialog(p: Period?) {
        val v=dialogColumn(); val budget=edit("Presupuesto (MXN)",p?.let { BigDecimal.valueOf(it.budget,2).toPlainString() }?:"",true); v.full(budget)
        val start=dateField(v,"Inicio (inclusive)",p?.start?:today()); val end=dateField(v,"Fin (inclusive)",p?.end?:LocalDate.now().plusDays(14).toString())
        val shortcuts=row(); shortcuts.cell(button("7 días") { end.text=LocalDate.parse(start.text).plusDays(6).toString() }); shortcuts.cell(button("15 días") { end.text=LocalDate.parse(start.text).plusDays(14).toString() }); shortcuts.cell(button("1 mes") { end.text=LocalDate.parse(start.text).plusMonths(1).minusDays(1).toString() }); v.full(shortcuts)
        val d=AlertDialog.Builder(this).setTitle(if(p==null) "Nuevo periodo" else "Editar periodo").setView(v).setPositiveButton("Guardar",null).setNegativeButton("Cancelar",null).create(); d.setOnShowListener { v.requestFocus(); d.window?.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN); d.getButton(-1).setOnClickListener { val b=cents(budget.text.toString()); val s=start.text.toString(); val e=end.text.toString(); if(b==null || s>e) { msg("Revisa presupuesto y fechas"); return@setOnClickListener }; if(store.periods().any { it.id!=p?.id && s<=it.end && e>=it.start }) { msg("Las fechas se superponen con otro periodo"); return@setOnClickListener }; if(p!=null && store.movements(p.id).any { val day=java.time.Instant.ofEpochMilli(it.date).atZone(java.time.ZoneId.systemDefault()).toLocalDate().toString(); day<s || day>e }) { msg("El periodo debe incluir sus movimientos"); return@setOnClickListener }; store.savePeriod(p?.id,s,e,b); d.dismiss(); updateBalance() } }; d.show()
    }
    private fun history() { hideKeyboard(); val ps=store.periods(); if(ps.isEmpty()) return msg("Todavía no hay periodos"); AlertDialog.Builder(this).setTitle("Historial · Periodos").setItems(ps.map { "${it.start} — ${it.end}" }.toTypedArray()) { _,i -> movements(ps[i]) }.setNegativeButton("Cerrar",null).show() }
    private fun movements(p: Period) { val ms=store.movements(p.id); val f=SimpleDateFormat("dd/MM/yyyy HH:mm",Locale("es","MX")); val labels=ms.map { "${f.format(Date(it.date))} · ${if(it.amount<0) "−" else "+"}${money(kotlin.math.abs(it.amount))}\n${it.note.ifBlank { "Sin concepto" }}" }.toTypedArray(); val d=AlertDialog.Builder(this).setTitle("Movimientos (${ms.size})").setNegativeButton("Cerrar",null).setNeutralButton("Exportar CSV") { _,_ -> export(p) }; if(ms.isEmpty()) d.setMessage("Sin movimientos") else d.setItems(labels) { _,i -> change(p,ms[i]) }; d.show() }
    private fun change(p: Period,m: Movement) { val v=dialogColumn(); val a=edit("Importe",BigDecimal.valueOf(kotlin.math.abs(m.amount),2).toPlainString(),true); val n=edit("Concepto",m.note); val check=CheckBox(this).apply { text="Ingreso"; isChecked=m.amount>0 }; v.full(a); v.full(n); v.full(check); val d=AlertDialog.Builder(this).setTitle("Editar movimiento").setView(v).setPositiveButton("Guardar",null).setNeutralButton("Eliminar") { _,_ -> AlertDialog.Builder(this).setMessage("¿Eliminar este movimiento?").setPositiveButton("Eliminar") { _,_ -> store.delete(m.id); updateBalance(); movements(p) }.setNegativeButton("Cancelar",null).show() }.setNegativeButton("Cancelar",null).create(); d.setOnShowListener { v.requestFocus(); d.window?.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN); d.getButton(-1).setOnClickListener { val b=cents(a.text.toString()) ?: return@setOnClickListener msg("Importe inválido"); store.saveMovement(p.id,if(check.isChecked) b else -b,n.text.toString().trim(),m.id); d.dismiss(); updateBalance(); movements(p) } }; d.show() }
    private var exportId: Long?=null
    private fun export(p: Period) { exportId=p.id; startActivityForResult(Intent(Intent.ACTION_CREATE_DOCUMENT).apply { addCategory(Intent.CATEGORY_OPENABLE); type="text/csv"; putExtra(Intent.EXTRA_TITLE,"gastos-${p.start}.csv") },42) }
    override fun onActivityResult(requestCode: Int,resultCode: Int,data: Intent?) { super.onActivityResult(requestCode,resultCode,data); if(requestCode!=42 || resultCode!=RESULT_OK) return; val id=exportId?:return; val uri=data?.data?:return; val f=SimpleDateFormat("yyyy-MM-dd HH:mm:ss",Locale.ROOT); try { val stream=contentResolver.openOutputStream(uri) ?: throw java.io.IOException("Sin archivo"); stream.bufferedWriter(Charsets.UTF_8).use { w -> w.write("fecha,tipo,importe_MXN,concepto\n"); store.movements(id).forEach { m -> val clean=m.note.replace("\"","\"\""); val safe=if(clean.firstOrNull() in listOf('=','+','-','@','\t','\r','\n')) "'$clean" else clean; w.write("${f.format(Date(m.date))},${if(m.amount<0) "gasto" else "ingreso"},${BigDecimal.valueOf(m.amount,2).toPlainString()},\"$safe\"\n") } }; msg("CSV exportado") } catch(e: Exception) { msg("No se pudo exportar") } }
}
