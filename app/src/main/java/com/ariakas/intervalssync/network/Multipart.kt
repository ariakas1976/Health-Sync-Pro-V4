package com.ariakas.intervalssync.network
import java.io.ByteArrayOutputStream
object Multipart{
 fun activity(boundary:String,file:ByteArray,title:String,includeDataType:Boolean):ByteArray{
  val out=ByteArrayOutputStream()
  fun write(value:String){out.write(value.toByteArray(Charsets.UTF_8))}
  if(includeDataType){write("--$boundary\r\n");write("Content-Disposition: form-data; name=\"data_type\"\r\n\r\nfit\r\n")}
  write("--$boundary\r\n");write("Content-Disposition: form-data; name=\"title\"\r\n\r\n$title\r\n")
  write("--$boundary\r\n");write("Content-Disposition: form-data; name=\"file\"; filename=\"activity.fit\"\r\n")
  write("Content-Type: application/octet-stream\r\n\r\n");out.write(file);write("\r\n--$boundary--\r\n")
  return out.toByteArray()
 }
}
