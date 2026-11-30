package com.ariakas.intervalssync.sync
import com.ariakas.intervalssync.model.*
import com.ariakas.intervalssync.network.*
import com.ariakas.intervalssync.storage.SyncStore
import java.time.LocalDate
class SyncManager(private val keys:Keys,private val store:SyncStore,private val log:(String)->Unit){
 fun run():Pair<Totals,Totals>{
  val end=LocalDate.now();val start=end.minusDays(keys.days.toLong()-1);val intervals=IntervalsApi(keys.intervals);val runalyze=RunalyzeApi(keys.runalyze);val strava=StravaApi(keys)
  val activityTotals=Totals();val activities=intervals.activities(start,end);val accessToken=strava.accessToken()
  activities.forEachIndexed{index,activity->
   log("Actividad ${index+1}/${activities.size}...")
   val file=try{intervals.activityFile(activity.id)}catch(e:Exception){activityTotals.errors++;log(diagnostic(activity.id,"Intervals",e,null));return@forEachIndexed}
   for(destination in listOf("strava","runalyze")){
    val key="activity|$destination|${activity.id}";if(store.isDone(key)){activityTotals.skipped++;continue}
    try{if(destination=="strava")strava.upload(accessToken,file,activity.name)else runalyze.uploadActivity(file,activity.name);store.markDone(key);activityTotals.sent++}
    catch(e:Exception){activityTotals.errors++;log(diagnostic(activity.id,destination,e,"FIT binary (${file.size} bytes)"))}
   }
  }
  val jobs=mutableListOf<HealthJob>();val wellness=intervals.wellness(start,end);for(i in 0 until wellness.length()){val item=wellness.optJSONObject(i)?:continue;jobs.addAll(WellnessMapper.map(item))}
  val healthTotals=Totals();jobs.forEachIndexed{index,job->
   log("Salud ${index+1}/${jobs.size}...");val key="health|${job.date}|${job.endpoint}";if(store.isDone(key)){healthTotals.skipped++;return@forEachIndexed}
   try{val duplicate=runalyze.postHealth(job.endpoint,job.payload);store.markDone(key);if(duplicate)healthTotals.skipped++ else healthTotals.sent++}
   catch(e:Exception){healthTotals.errors++;log(diagnostic(job.date,job.endpoint,e,job.payload))}
  }
  return Pair(activityTotals,healthTotals)
 }
 private fun diagnostic(date:String,endpoint:String,error:Exception,payload:String?):String{
  return if(error is HttpFailure)"❌ $date | $endpoint | HTTP ${error.code} | ${error.response.take(500)} | Payload: ${payload?:error.sentPayload.orEmpty()}" else "❌ $date | $endpoint | ${error.javaClass.simpleName}: ${error.message} | Payload: ${payload.orEmpty()}"
 }
}
