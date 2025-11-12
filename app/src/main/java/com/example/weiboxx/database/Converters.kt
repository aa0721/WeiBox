package com.example.weiboxx.database

import androidx.room.TypeConverter
import org.json.JSONArray

class Converters {
	@TypeConverter
	fun fromStringList(value: List<String>?): String {
		if (value == null) return "[]"
		val array = JSONArray()
		value.forEach { array.put(it) }
		return array.toString()
	}
//存到数据库时，Room 会调用 fromStringList(tags) 把 List<String> 转成 JSON 存进 TEXT 列。
	@TypeConverter
	fun toStringList(value: String?): List<String> {
		if (value.isNullOrEmpty()) return emptyList()
		return try {
			val array = JSONArray(value)
			List(array.length()) { idx -> array.optString(idx) }
		} catch (e: Exception) {
			emptyList()
		}
	}
}
//从数据库读出来时，Room 会调用 toStringList(value) 把 JSON 还原成 List<String>







