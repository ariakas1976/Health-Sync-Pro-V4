package com.ariakas.intervalssync.storage
import android.content.Context
import com.ariakas.intervalssync.model.Keys
class Prefs(context:Context){
 private val prefs=context.getSharedPreferences("keys",Context.MODE_PRIVATE)
 fun save(k:Keys){prefs.edit().putString("intervals",k.intervals).putString("runalyze",k.runalyze).putString("clientId",k.clientId).putString("clientSecret",k.clientSecret).putString("refreshToken",k.refreshToken).putInt("days",k.days).apply()}
 fun load()=Keys(prefs.getString("intervals","").orEmpty(),prefs.getString("runalyze","").orEmpty(),prefs.getString("clientId","").orEmpty(),prefs.getString("clientSecret","").orEmpty(),prefs.getString("refreshToken","").orEmpty(),prefs.getInt("days",14))
}
