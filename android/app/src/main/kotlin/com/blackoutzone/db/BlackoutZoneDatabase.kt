package com.blackoutzone.triage.db

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class BlackoutZoneDatabase(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "blackout_triage.db"
        private const val DATABASE_VERSION = 1
        
        // Table and Column Names
        const val TABLE_PROTOCOLS = "triage_protocols"
        const val COLUMN_ID = "id"
        const val COLUMN_CATEGORY = "injury_category"
        const val COLUMN_PRIORITY = "priority"
        const val COLUMN_KEYWORDS = "keywords"
        const val COLUMN_STEPS = "treatment_steps"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createTable = ("CREATE TABLE " + TABLE_PROTOCOLS + "("
                + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COLUMN_CATEGORY + " TEXT,"
                + COLUMN_PRIORITY + " TEXT,"
                + COLUMN_KEYWORDS + " TEXT,"
                + COLUMN_STEPS + " TEXT" + ")")
        db.execSQL(createTable)
        
        // Seed the database with a test protocol
        seedInitialData(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_PROTOCOLS")
        onCreate(db)
    }

    private fun seedInitialData(db: SQLiteDatabase) {
        db.execSQL("INSERT INTO $TABLE_PROTOCOLS ($COLUMN_CATEGORY, $COLUMN_PRIORITY, $COLUMN_KEYWORDS, $COLUMN_STEPS) " +
                "VALUES ('Cardiac', 'RED', 'chest pain, heart, crushing', '1. Sit down. 2. Loosen clothing. 3. Call for medic.')")
    }

    // Helper method for the AI Bridge to search protocols
    fun queryByKeyword(keyword: String): List<Map<String, String>> {
        val results = mutableListOf<Map<String, String>>()
        val db = this.readableDatabase
        val cursor = db.rawQuery("SELECT * FROM $TABLE_PROTOCOLS WHERE $COLUMN_KEYWORDS LIKE ?", arrayOf("%$keyword%"))

        if (cursor.moveToFirst()) {
            do {
                val map = mapOf(
                    "id" to cursor.getInt(0).toString(),
                    "category" to cursor.getString(1),
                    "priority" to cursor.getString(2),
                    "steps" to cursor.getString(4)
                )
                results.add(map)
            } while (cursor.moveToNext())
        }
        cursor.close()
        return results
    }
}