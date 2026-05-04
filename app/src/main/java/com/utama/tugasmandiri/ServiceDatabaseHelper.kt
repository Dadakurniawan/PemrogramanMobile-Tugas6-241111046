package com.utama.tugasmandiri

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class ServiceDatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, DB_NAME, null, DB_VERSION) {

    companion object {
        private const val DB_NAME    = "service_elektronik.db"
        private const val DB_VERSION = 1

        const val TABLE_SERVICES  = "services"
        const val COL_ID          = "id"
        const val COL_TYPE        = "type"
        const val COL_DESCRIPTION = "description"
        const val COL_TECHNICIAN  = "technician"
        const val COL_PRICE       = "estimated_price"
        const val COL_STATUS      = "status"  // 0=Menunggu, 1=Diproses, 2=Selesai
    }

    // Dipanggil pertama kali saat database belum ada
    override fun onCreate(db: SQLiteDatabase) {
        val createTable = """
            CREATE TABLE $TABLE_SERVICES (
                $COL_ID          INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_TYPE        TEXT NOT NULL,
                $COL_DESCRIPTION TEXT NOT NULL,
                $COL_TECHNICIAN  TEXT NOT NULL,
                $COL_PRICE       INTEGER NOT NULL DEFAULT 0,
                $COL_STATUS      INTEGER NOT NULL DEFAULT 0
            )
        """.trimIndent()
        db.execSQL(createTable)
        // Isi data awal supaya tidak kosong
        insertDataAwal(db)
    }

    // Dipanggil saat versi DB berubah
    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_SERVICES")
        onCreate(db)
    }

    // Data sample 5 layanan service elektronik
    private fun insertDataAwal(db: SQLiteDatabase) {
        val dataAwal = listOf(
            arrayOf("Service Laptop",    "Perbaikan hardware, software & ganti keyboard", "Teknisi Charli", "150000", "1"),
            arrayOf("Service Handphone", "Ganti layar, baterai & konektor charger",       "Teknisi Budi",   "100000", "0"),
            arrayOf("Service LED/LCD TV","Perbaikan layar bergaris & mati total",          "Teknisi Agung",  "350000", "2"),
            arrayOf("Service AC",        "Cuci AC, isi freon & ganti kompresor",           "Teknisi Endo",   "250000", "0"),
            arrayOf("Service Printer",   "Perbaikan ink, laser & dotmatrix",               "Teknisi Dini",   "120000", "1")
        )
        dataAwal.forEach { d ->
            val cv = ContentValues().apply {
                put(COL_TYPE,        d[0])
                put(COL_DESCRIPTION, d[1])
                put(COL_TECHNICIAN,  d[2])
                put(COL_PRICE,       d[3].toInt())
                put(COL_STATUS,      d[4].toInt())
            }
            db.insert(TABLE_SERVICES, null, cv)
        }
    }
}

