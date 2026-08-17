package com.example.data

import androidx.room.TypeConverter
import org.json.JSONArray
import org.json.JSONObject

class Converters {
    @TypeConverter
    fun fromString(value: String?): List<InvoiceItem> {
        if (value.isNullOrEmpty()) return emptyList()
        val list = mutableListOf<InvoiceItem>()
        try {
            val jsonArray = JSONArray(value)
            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                list.add(
                    InvoiceItem(
                        id = obj.optString("id", ""),
                        name = obj.optString("name", ""),
                        quantity = obj.optString("quantity", "0"),
                        unitPrice = obj.optDouble("unitPrice", 0.0),
                        unit = obj.optString("unit", "عدد")
                    )
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return list
    }

    @TypeConverter
    fun fromList(list: List<InvoiceItem>?): String {
        if (list == null) return "[]"
        val jsonArray = JSONArray()
        try {
            for (item in list) {
                val obj = JSONObject()
                obj.put("id", item.id)
                obj.put("name", item.name)
                obj.put("quantity", item.quantity)
                obj.put("unitPrice", item.unitPrice)
                obj.put("unit", item.unit)
                jsonArray.put(obj)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return jsonArray.toString()
    }
}
