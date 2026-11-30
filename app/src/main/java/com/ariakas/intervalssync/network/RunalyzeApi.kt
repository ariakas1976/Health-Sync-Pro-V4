package com.ariakas.intervalssync.network
import com.ariakas.intervalssync.model.HttpFailure
class RunalyzeApi(private val token:String){
 private fun headers():Map<String,String> = mapOf("token" to token,"Accept" to "application/json")
 fun test(){
  val result=Http.call("Runalyze","https://runalyze.com/api/v1/activities/uploads/1",headers=headers())
  if(result.code==401||result.code==403)throw HttpFailure("Runalyze","activities/uploads/1",result.code,result.text)
 }
 fun uploadActivity(file:ByteArray,title:String){
  val boundary="----IntervalsSync${System.currentTimeMillis()}"
  val body=Multipart.activity(boundary,file,title,false)
  val result=Http.call("Runalyze","https://runalyze.com/api/v1/activities/uploads","POST",headers(),body,"multipart/form-data; boundary=$boundary")
  Http.requireSuccess("Runalyze","activities/uploads",result,"FIT binary (${file.size} bytes)")
 }
 fun postHealth(endpoint:String,payload:String):Boolean{
  val result=Http.call("Runalyze","https://runalyze.com/api/v1/$endpoint","POST",headers(),payload.toByteArray(Charsets.UTF_8),"application/json")
  if(result.code in 200..299)return false
  if(result.code==422&&result.text.contains("duplicate",ignoreCase=true))return true
  throw HttpFailure("Runalyze",endpoint,result.code,result.text,payload)
 }
}
