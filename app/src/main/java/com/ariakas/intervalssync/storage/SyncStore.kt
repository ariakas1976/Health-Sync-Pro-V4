package com.ariakas.intervalssync.storage
import android.content.Context
class SyncStore(context:Context){
 private val prefs=context.getSharedPreferences("sync_state",Context.MODE_PRIVATE)
 fun isDone(key:String):Boolean=prefs.getBoolean(key,false)
 fun markDone(key:String){prefs.edit().putBoolean(key,true).apply()}
}
