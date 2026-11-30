package com.ariakas.intervalssync.network
import com.ariakas.intervalssync.model.HttpFailure
import java.net.HttpURLConnection
import java.net.URL

data class HttpResult(val code:Int,val bytes:ByteArray,val message:String){val text:String get()=String(bytes,Charsets.UTF_8)}
object Http{
 fun call(service:String,url:String,method:String="GET",headers:Map<String,String> = emptyMap(),body:ByteArray?=null,contentType:String?=null):HttpResult{
  val connection=URL(url).openConnection() as HttpURLConnection
  try{
   connection.requestMethod=method; connection.connectTimeout=20000; connection.readTimeout=60000
   headers.forEach{entry->connection.setRequestProperty(entry.key,entry.value)}
   if(contentType!=null)connection.setRequestProperty("Content-Type",contentType)
   if(body!=null){connection.doOutput=true;connection.outputStream.use{stream->stream.write(body)}}
   val code=connection.responseCode
   val stream=if(code in 200..299)connection.inputStream else connection.errorStream
   val bytes=stream?.use{it.readBytes()}?:ByteArray(0)
   return HttpResult(code,bytes,connection.responseMessage.orEmpty())
  }finally{connection.disconnect()}
 }
 fun requireSuccess(service:String,endpoint:String,result:HttpResult,payload:String?=null):HttpResult{
  if(result.code !in 200..299)throw HttpFailure(service,endpoint,result.code,result.text.take(1200),payload)
  return result
 }
}
