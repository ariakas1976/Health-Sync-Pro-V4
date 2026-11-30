package com.ariakas.intervalssync.network
import android.util.Base64
import com.ariakas.intervalssync.model.ActivityItem
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate
class IntervalsApi(private val apiKey:String){
 private fun authorization():String{
  val raw="API_KEY:$apiKey"
  return "Basic "+Base64.encodeToString(raw.toByteArray(Charsets.UTF_8),Base64.NO_WRAP)
 }
 private fun get(path:String):HttpResult{
  val result=Http.call("Intervals","https://intervals.icu/api/v1/$path",headers=mapOf("Authorization" to authorization(),"Accept" to "application/json"))
  return Http.requireSuccess("Intervals",path,result)
 }
 fun test(){get("athlete/0")}
 fun activities(oldest:LocalDate,newest:LocalDate):List<ActivityItem>{
  val text=get("athlete/0/activities?oldest=$oldest&newest=$newest").text
  val array=if(text.trim().startsWith("["))JSONArray(text) else JSONObject(text).optJSONArray("items")?:JSONArray()
  val output=mutableListOf<ActivityItem>()
  for(index in 0 until array.length()){
   val item=array.optJSONObject(index)?:continue; val id=item.optString("id")
   if(id.isNotBlank())output.add(ActivityItem(id,item.optString("name","Actividad")))
  }
  return output
 }
 fun wellness(oldest:LocalDate,newest:LocalDate):JSONArray{
  val text=get("athlete/0/wellness?oldest=$oldest&newest=$newest").text
  return if(text.trim().startsWith("["))JSONArray(text) else JSONObject(text).optJSONArray("items")?:JSONArray()
 }
 fun activityFile(id:String):ByteArray=get("activity/$id/file").bytes
}
