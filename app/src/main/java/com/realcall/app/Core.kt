package com.realcall.app

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import java.net.URL

val BG = Color(0xFFFAF6EA)
val Ink = Color(0xFF1A1A1A)
val Sand = Color(0xFFD9D2AE)
val Gold = Color(0xFFE8C46A)
val Cream = Color(0xFFF1EBD6)

object Config {
    // GitHub repo raw link, example: https://raw.githubusercontent.com/USER/REPO/main/
    val BASE = ""
    val CALL_URL = "https://example.com/call"          // <- apna call link
    val PRIVACY_URL = "https://example.com/privacy"    // <- privacy policy link
    val TERMS_URL = "https://example.com/terms"        // <- terms link
    const val COST_PER_MIN = 1000
    const val MAX_CALL_MIN = 10
}

data class Profile(val name: String, val age: Int, val image: String?)
data class WebReq(val url: String, val call: Boolean = false)

object Store {
    private lateinit var p: SharedPreferences
    var userId by mutableStateOf("")
    var diamonds by mutableIntStateOf(0)
    var gold by mutableStateOf(false)
    var ageOk by mutableStateOf(false)
    val history = mutableStateListOf("Welcome to Real Call", "Trial: 2000 free diamonds added")

    fun init(c: Context) {
        p = c.getSharedPreferences("rc", 0)
        userId = p.getString("uid", "") ?: ""
        diamonds = p.getInt("d", 0)
        gold = p.getBoolean("g", false)
        ageOk = p.getBoolean("a", false)
    }
    fun save() {
        p.edit().putString("uid", userId).putInt("d", diamonds)
            .putBoolean("g", gold).putBoolean("a", ageOk).apply()
    }
    fun login() {
        userId = "User" + (10000..99999).random()
        diamonds = 2000
        save()
    }
}

object Repo {
    val samples = listOf("Rohan" to 26, "Priya" to 24, "Aman" to 27, "Simran" to 23,
        "Karan" to 25, "Neha" to 22, "Arjun" to 28, "Isha" to 24).map { Profile(it.first, it.second, null) }

    suspend fun load(): List<Profile> = withContext(Dispatchers.IO) {
        if (Config.BASE.isEmpty()) return@withContext samples
        try {
            val a = JSONArray(URL(Config.BASE + "profiles.json").readText())
            List(a.length()) {
                val o = a.getJSONObject(it)
                val im = o.optString("image", "")
                Profile(o.getString("name"), o.optInt("age", 22),
                    if (im.isEmpty()) null else Config.BASE + "images/" + im)
            }
        } catch (e: Exception) { samples }
    }
}
