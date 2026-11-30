package com.ariakas.intervalssync.network
import com.ariakas.intervalssync.model.Keys
import org.json.JSONObject
import java.net.URLEncoder
class StravaApi(private val keys:Keys){
 private fun encode(value:String)=URLEncoder.encode(value,"UTF-8")
 fun accessToken():String{
  val form="client_id=${encode(keys.clientId)}&client_secret=${encode(keys.clientSecret)}&refresh_token=${encode(keys.refreshToken)}&grant_type=refresh_token"
  val result=Http.call("Strava","https://www.strava.com/oauth/token","POST",body=form.toByteArray(Charsets.UTF_8),contentType="application/x-www-form-urlencoded")
  Http.requireSuccess("Strava","oauth/token",result,form.replace(keys.clientSecret,"***").replace(keys.refreshToken,"***"))
  return JSONObject(result.text).getString("access_token")
 }
 fun upload(accessToken:String,file:ByteArray,title:String){
  val boundary="----IntervalsSync${System.currentTimeMillis()}"; val body=Multipart.activity(boundary,file,title,true)
  val result=Http.call("Strava","https://www.strava.com/api/v3/uploads","POST",mapOf("Authorization" to "Bearer $accessToken","Accept" to "application/json"),body,"multipart/form-data; boundary=$boundary")
  Http.requireSuccess("Strava","api/v3/uploads",result,"FIT binary (${file.size} bytes)")
 }
}
