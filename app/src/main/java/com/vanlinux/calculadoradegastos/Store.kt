package com.vanlinux.calculadoradegastos

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

data class Period(val id: Long, val start: String, val end: String, val budget: Long)
data class Movement(val id: Long, val date: Long, val amount: Long, val note: String)
class Store(context: Context): SQLiteOpenHelper(context, "expenses.db", null, 1) {
    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("CREATE TABLE periods(id INTEGER PRIMARY KEY, start TEXT NOT NULL, end TEXT NOT NULL, budget INTEGER NOT NULL)")
        db.execSQL("CREATE TABLE movements(id INTEGER PRIMARY KEY, period INTEGER NOT NULL REFERENCES periods(id), date INTEGER NOT NULL, amount INTEGER NOT NULL, note TEXT NOT NULL)")
    }
    override fun onConfigure(db: SQLiteDatabase) { db.setForeignKeyConstraintsEnabled(true) }
    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit
    fun periods(): List<Period> = readableDatabase.rawQuery("SELECT id,start,end,budget FROM periods ORDER BY start DESC,id DESC", null).use { c -> buildList { while(c.moveToNext()) add(Period(c.getLong(0),c.getString(1),c.getString(2),c.getLong(3))) } }
    fun savePeriod(id: Long?, start: String, end: String, budget: Long) {
        val values = ContentValues().apply { put("start",start); put("end",end); put("budget",budget) }
        if(id==null) writableDatabase.insertOrThrow("periods",null,values) else writableDatabase.update("periods",values,"id=?",arrayOf(id.toString()))
    }
    fun movements(id: Long): List<Movement> = readableDatabase.rawQuery("SELECT id,date,amount,note FROM movements WHERE period=? ORDER BY date DESC,id DESC",arrayOf(id.toString())).use { c -> buildList { while(c.moveToNext()) add(Movement(c.getLong(0),c.getLong(1),c.getLong(2),c.getString(3))) } }
    fun balance(p: Period): Long = p.budget + movements(p.id).sumOf { it.amount }
    fun saveMovement(period: Long, amount: Long, note: String, id: Long? = null) {
        val v = ContentValues().apply { put("amount",amount); put("note",note); if(id==null) { put("period",period); put("date",System.currentTimeMillis()) } }
        if(id==null) writableDatabase.insertOrThrow("movements",null,v) else writableDatabase.update("movements",v,"id=? AND period=?",arrayOf(id.toString(),period.toString()))
    }
    fun delete(id: Long) { writableDatabase.delete("movements","id=?",arrayOf(id.toString())) }
}
