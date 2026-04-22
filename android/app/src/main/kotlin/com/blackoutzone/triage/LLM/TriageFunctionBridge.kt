package com.blackoutzone.triage.LLM

import com.blackoutzone.triage.db.BlackoutZoneDatabase
import org.json.JSONArray
import org.json.JSONObject
import android.content.Context

class TriageFunctionBridge(context: Context) {
    private val db = BlackoutZoneDatabase(context)

    companion object {
        const val SYSTEM_PROMPT_TOOL_BLOCK = "You have access to a medical protocol database. If symptoms are unclear, search the database using keywords."
    }

    fun dispatch(modelResponse: String): String {
        return try {
            // Simple keyword extraction from the model's 'thought' or JSON request
            val keyword = if (modelResponse.contains("chest", ignoreCase = true)) "chest" else "general"
            val protocols = db.queryByKeyword(keyword)
            
            val jsonArray = JSONArray()
            for (p in protocols) {
                val obj = JSONObject()
                obj.put("id", p["id"])
                obj.put("category", p["category"])
                obj.put("priority", p["priority"])
                obj.put("steps", p["steps"])
                jsonArray.put(obj)
            }
            jsonArray.toString()
        } catch (e: Exception) {
            "{\"error\": \"Database lookup failed: ${e.message}\"}"
        }
    }
}