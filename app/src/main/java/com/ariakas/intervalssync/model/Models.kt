package com.ariakas.intervalssync.model

data class Keys(val intervals:String,val runalyze:String,val clientId:String,val clientSecret:String,val refreshToken:String,val days:Int)
data class ActivityItem(val id:String,val name:String)
data class HealthJob(val date:String,val endpoint:String,val payload:String)
data class Totals(var sent:Int=0,var skipped:Int=0,var errors:Int=0)
class HttpFailure(val service:String,val endpoint:String,val code:Int,val response:String,val sentPayload:String?=null) : Exception("$service | $endpoint | HTTP $code | $response")
