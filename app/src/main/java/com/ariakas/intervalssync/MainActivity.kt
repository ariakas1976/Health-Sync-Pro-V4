package com.ariakas.intervalssync
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.ariakas.intervalssync.databinding.ActivityMainBinding
import com.ariakas.intervalssync.model.Keys
import com.ariakas.intervalssync.network.IntervalsApi
import com.ariakas.intervalssync.network.RunalyzeApi
import com.ariakas.intervalssync.network.StravaApi
import com.ariakas.intervalssync.storage.Prefs
import com.ariakas.intervalssync.storage.SyncStore
import com.ariakas.intervalssync.sync.SyncManager
import kotlin.concurrent.thread
class MainActivity:AppCompatActivity(){
 private lateinit var binding:ActivityMainBinding;private lateinit var prefs:Prefs
 override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState);binding=ActivityMainBinding.inflate(layoutInflater);setContentView(binding.root);prefs=Prefs(this);fill(prefs.load())
  binding.save.setOnClickListener{prefs.save(read());show("✅ Claves guardadas")}
  binding.test.setOnClickListener{background{testConnections(read())}}
  binding.sync.setOnClickListener{background{val keys=read();prefs.save(keys);val result=SyncManager(keys,SyncStore(this)){show(it,true)}.run();val a=result.first;val h=result.second;show("Actividades: enviadas ${a.sent}, omitidas ${a.skipped}, errores ${a.errors}\nSalud: enviadas ${h.sent}, omitidas ${h.skipped}, errores ${h.errors}",true)}}
 }
 private fun read()=Keys(binding.intervals.text.toString().trim(),binding.runalyze.text.toString().trim(),binding.clientId.text.toString().trim(),binding.clientSecret.text.toString().trim(),binding.refreshToken.text.toString().trim(),(binding.days.text.toString().toIntOrNull()?:14).coerceIn(1,90))
 private fun fill(k:Keys){binding.intervals.setText(k.intervals);binding.runalyze.setText(k.runalyze);binding.clientId.setText(k.clientId);binding.clientSecret.setText(k.clientSecret);binding.refreshToken.setText(k.refreshToken);binding.days.setText(k.days.toString())}
 private fun testConnections(k:Keys){try{IntervalsApi(k.intervals).test();show("✅ Intervals conectado",true)}catch(e:Exception){show("❌ Intervals falla: ${e.message}",true)};try{StravaApi(k).accessToken();show("✅ Strava conectado",true)}catch(e:Exception){show("❌ Strava falla: ${e.message}",true)};try{RunalyzeApi(k.runalyze).test();show("✅ Runalyze conectado",true)}catch(e:Exception){show("❌ Runalyze falla: ${e.message}",true)}}
 private fun background(action:()->Unit){binding.test.isEnabled=false;binding.sync.isEnabled=false;show("Trabajando…");thread{try{action()}catch(e:Exception){show("❌ ${e.javaClass.simpleName}: ${e.message}",true)}finally{runOnUiThread{binding.test.isEnabled=true;binding.sync.isEnabled=true}}}}
 private fun show(text:String,append:Boolean=false)=runOnUiThread{if(append)binding.status.append("$text\n")else binding.status.text=text}
}
