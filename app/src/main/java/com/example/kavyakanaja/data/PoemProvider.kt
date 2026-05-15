package com.example.kavyakanaja.data

import android.content.Context
import com.example.kavyakanaja.model.Poem
import org.json.JSONArray
import java.io.InputStream

object PoemProvider {
    fun loadPoems(context: Context): List<Poem> {
        val poems = mutableListOf<Poem>()
        try {
            val inputStream: InputStream = context.assets.open("poems.json")
            val size: Int = inputStream.available()
            val buffer = ByteArray(size)
            inputStream.read(buffer)
            inputStream.close()
            val jsonString = String(buffer, Charsets.UTF_8)
            val jsonArray = JSONArray(jsonString)

            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                val meaningsMap = mutableMapOf<String, String>()
                val meaningsJson = obj.optJSONObject("meanings")
                meaningsJson?.keys()?.forEach { key ->
                    meaningsMap[key] = meaningsJson.getString(key)
                }

                poems.add(
                    Poem(
                        id = obj.getInt("id"),
                        title = obj.getString("title"),
                        poet = obj.getString("poet"),
                        poetBio = obj.optString("poetBio", "Information not available"),
                        content = obj.getString("content"),
                        bhavartha = obj.getString("bhavartha"),
                        meanings = meaningsMap,
                        audioFileName = obj.optString("audioFileName", ""),
                    )
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return poems
    }
}
