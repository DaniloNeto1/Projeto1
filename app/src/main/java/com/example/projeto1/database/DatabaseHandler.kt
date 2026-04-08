package com.example.projeto1.database

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.example.projeto1.entity.Localizacao

class DatabaseHandler(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "registro_turistico.sqlite"
        private const val DATABASE_VERSION = 1
        const val TABLE_NAME = "pontos_turisticos"
    }

    override fun onCreate(db: SQLiteDatabase?) {
        db?.execSQL(
            "CREATE TABLE IF NOT EXISTS $TABLE_NAME (" +
                    "_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "longitude DOUBLE, " +
                    "latitude DOUBLE, " +
                    "nome TEXT, " +
                    "descricao TEXT, " +
                    "dataAdd TEXT, " +
                    "imageUri TEXT)"
        )
    }

    override fun onUpgrade(db: SQLiteDatabase?, oldVersion: Int, newVersion: Int) {
        db?.execSQL("DROP TABLE IF EXISTS $TABLE_NAME")
        onCreate(db)
    }

    fun inserir(localizacao: Localizacao) {
        val db = this.writableDatabase
        val valores = ContentValues()
        valores.put("nome", localizacao.nome)
        valores.put("descricao", localizacao.descricao)
        valores.put("latitude", localizacao.latitude)
        valores.put("longitude", localizacao.longitude)
        valores.put("dataAdd", localizacao.dataAdd)
        valores.put("imageUri", localizacao.imageUri)
        db.insert(TABLE_NAME, null, valores)
        db.close()
    }

    fun atualizar(localizacao: Localizacao) {
        val db = this.writableDatabase
        val valores = ContentValues()
        valores.put("nome", localizacao.nome)
        valores.put("descricao", localizacao.descricao)
        valores.put("latitude", localizacao.latitude)
        valores.put("longitude", localizacao.longitude)
        valores.put("dataAdd", localizacao.dataAdd)
        valores.put("imageUri", localizacao.imageUri)
        db.update(TABLE_NAME, valores, "_id=${localizacao._id}", null)
        db.close()
    }

    fun deletar(id: Int) {
        val db = this.writableDatabase
        db.delete(TABLE_NAME, "_id = ?", arrayOf(id.toString()))
        db.close()
    }

    fun listar(): List<Localizacao> {
        val db = this.readableDatabase
        val cursor = db.query(TABLE_NAME, null, null, null, null, null, null)
        val lista = mutableListOf<Localizacao>()

        while (cursor.moveToNext()) {
            val id = cursor.getInt(cursor.getColumnIndexOrThrow("_id"))
            val longitude = cursor.getDouble(cursor.getColumnIndexOrThrow("longitude"))
            val latitude = cursor.getDouble(cursor.getColumnIndexOrThrow("latitude"))
            val nome = cursor.getString(cursor.getColumnIndexOrThrow("nome"))
            val descricao = cursor.getString(cursor.getColumnIndexOrThrow("descricao"))
            val dataAdd = cursor.getString(cursor.getColumnIndexOrThrow("dataAdd"))
            val imageUri = cursor.getString(cursor.getColumnIndexOrThrow("imageUri"))
            lista.add(Localizacao(id, longitude, latitude, nome, descricao, dataAdd, imageUri))
        }

        cursor.close()
        return lista
    }
}