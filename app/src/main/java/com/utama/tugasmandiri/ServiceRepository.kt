package com.utama.tugasmandiri

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import com.utama.tugasmandiri.ServiceDatabaseHelper as DBH

class ServiceRepository(context: Context) {

    private val db = DBH(context)

    // CREATE — tambah servis baru
    fun tambahService(service: Service): Long {
        val cv = ContentValues().apply {
            put(DBH.COL_TYPE,        service.type)
            put(DBH.COL_DESCRIPTION, service.description)
            put(DBH.COL_TECHNICIAN,  service.technician)
            put(DBH.COL_PRICE,       service.estimatedPrice)
            put(DBH.COL_STATUS,      0) // default: Menunggu
        }
        return db.writableDatabase.insert(DBH.TABLE_SERVICES, null, cv)
    }

    // READ — ambil semua data service
    fun semuaService(): List<Service> {
        val list = mutableListOf<Service>()
        val cursor: Cursor = db.readableDatabase.query(
            DBH.TABLE_SERVICES, null, null, null, null, null,
            "${DBH.COL_ID} ASC"
        )
        cursor.use {
            while (it.moveToNext()) {
                list.add(
                    Service(
                        id            = it.getInt(it.getColumnIndexOrThrow(DBH.COL_ID)),
                        type          = it.getString(it.getColumnIndexOrThrow(DBH.COL_TYPE)),
                        description   = it.getString(it.getColumnIndexOrThrow(DBH.COL_DESCRIPTION)),
                        technician    = it.getString(it.getColumnIndexOrThrow(DBH.COL_TECHNICIAN)),
                        estimatedPrice = it.getInt(it.getColumnIndexOrThrow(DBH.COL_PRICE))
                    )
                )
            }
        }
        return list
    }

    // READ — ambil satu service berdasarkan ID
    fun getServiceById(id: Int): Service? {
        val cursor = db.readableDatabase.query(
            DBH.TABLE_SERVICES, null,
            "${DBH.COL_ID} = ?", arrayOf(id.toString()),
            null, null, null
        )
        return cursor.use {
            if (it.moveToFirst()) Service(
                id             = it.getInt(it.getColumnIndexOrThrow(DBH.COL_ID)),
                type           = it.getString(it.getColumnIndexOrThrow(DBH.COL_TYPE)),
                description    = it.getString(it.getColumnIndexOrThrow(DBH.COL_DESCRIPTION)),
                technician     = it.getString(it.getColumnIndexOrThrow(DBH.COL_TECHNICIAN)),
                estimatedPrice = it.getInt(it.getColumnIndexOrThrow(DBH.COL_PRICE))
            ) else null
        }
    }

    // UPDATE — perbarui data service
    fun updateService(service: Service): Int {
        val cv = ContentValues().apply {
            put(DBH.COL_TYPE,        service.type)
            put(DBH.COL_DESCRIPTION, service.description)
            put(DBH.COL_TECHNICIAN,  service.technician)
            put(DBH.COL_PRICE,       service.estimatedPrice)
        }
        return db.writableDatabase.update(
            DBH.TABLE_SERVICES, cv,
            "${DBH.COL_ID} = ?", arrayOf(service.id.toString())
        )
    }

    // UPDATE — ubah status service (0=Menunggu, 1=Diproses, 2=Selesai)
    fun updateStatus(id: Int, status: Int): Int {
        val cv = ContentValues().apply { put(DBH.COL_STATUS, status) }
        return db.writableDatabase.update(
            DBH.TABLE_SERVICES, cv,
            "${DBH.COL_ID} = ?", arrayOf(id.toString())
        )
    }

    // DELETE — hapus service berdasarkan ID
    fun hapusService(id: Int): Int {
        return db.writableDatabase.delete(
            DBH.TABLE_SERVICES,
            "${DBH.COL_ID} = ?",
            arrayOf(id.toString())
        )
    }

    // Hitung total service yang sudah selesai
    fun jumlahSelesai(): Int {
        val cursor = db.readableDatabase.rawQuery(
            "SELECT COUNT(*) FROM ${DBH.TABLE_SERVICES} WHERE ${DBH.COL_STATUS} = 2",
            null
        )
        return cursor.use { if (it.moveToFirst()) it.getInt(0) else 0 }
    }

    // Hitung total service yang sedang diproses
    fun jumlahDiproses(): Int {
        val cursor = db.readableDatabase.rawQuery(
            "SELECT COUNT(*) FROM ${DBH.TABLE_SERVICES} WHERE ${DBH.COL_STATUS} = 1",
            null
        )
        return cursor.use { if (it.moveToFirst()) it.getInt(0) else 0 }
    }
}

