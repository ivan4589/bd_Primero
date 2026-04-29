package com.example.bd_primero

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class AdminSQLiteOpenHelper(context: Context, name: String, factory: SQLiteDatabase.CursorFactory?, version: Int) : SQLiteOpenHelper(context, name, factory, version) {

    override fun onCreate(db: SQLiteDatabase) {
        // Tabla de productos
        db.execSQL("create table productos(codigo int primary key, descripcion text, precio real, unidades text, unidades_envase int, linea text, existencia real, created_at datetime default current_timestamp)")
        
        // Tabla de precios relacionada con productos
        db.execSQL("create table precios(codigo int, tipo text, fecha text, precio real, foreign key(codigo) references productos(codigo))")
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("drop table if exists precios")
        db.execSQL("drop table if exists productos")
        onCreate(db)
    }
}