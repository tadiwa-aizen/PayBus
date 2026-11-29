package zw.co.paybus

import android.content.Context
import androidx.work.*
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.TimeUnit

class SyncWorker(context: Context, params: WorkerParameters): CoroutineWorker(context,params) {
    override suspend fun doWork(): Result = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
        val prefs=applicationContext.getSharedPreferences("sync",Context.MODE_PRIVATE)
        if(prefs.getString("url","").isNullOrBlank())return@withContext Result.success()
        try { Store(applicationContext).use { SyncClient.send(it,prefs.getString("url","")!!,SecretVault.open(prefs.getString("credential","")!!)) }; Result.success() } catch(e:Exception){Result.retry()}
    }
    companion object {
        fun schedule(context: Context) {
            val work=PeriodicWorkRequestBuilder<SyncWorker>(15,TimeUnit.MINUTES).setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build()).setBackoffCriteria(BackoffPolicy.EXPONENTIAL,30,TimeUnit.SECONDS).build()
            WorkManager.getInstance(context).enqueueUniquePeriodicWork("paybus-sync",ExistingPeriodicWorkPolicy.KEEP,work)
        }
        fun enqueue(context: Context) { WorkManager.getInstance(context).enqueueUniqueWork("paybus-sync-now",ExistingWorkPolicy.KEEP,OneTimeWorkRequestBuilder<SyncWorker>().setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build()).setBackoffCriteria(BackoffPolicy.EXPONENTIAL,30,TimeUnit.SECONDS).build()) }
    }
}
object SyncClient {
    fun send(store: Store, endpoint: String, token: String): Int {
        val url=URL(endpoint.trimEnd('/')+"/v1/sync")
        require(url.protocol=="https" || (BuildConfig.DEBUG && url.protocol=="http" && url.host in listOf("10.0.2.2","127.0.0.1","localhost"))) { "Use HTTPS (debug emulator may use http://10.0.2.2:8787)" }
        require(token.isNotBlank()){ "Enter the server token" }
        var count=0
        do {
            val entries=store.pending();if(entries.length()==0)break
            val body=JSONObject().put("device",store.deviceId()).put("events",entries).toString()
            val connection=url.openConnection() as HttpURLConnection
            try {
                connection.connectTimeout=10000;connection.readTimeout=10000;connection.requestMethod="POST";connection.doOutput=true;connection.instanceFollowRedirects=false
                connection.setRequestProperty("Content-Type","application/json");connection.setRequestProperty("Authorization","Bearer $token")
                connection.outputStream.use{it.write(body.toByteArray(Charsets.UTF_8))}
                require(connection.responseCode==200){"Sync failed (${connection.responseCode}); records remain on this device"}
                val response=JSONObject(connection.inputStream.bufferedReader().use{it.readText()}).getJSONArray("accepted")
                val submitted=(0 until entries.length()).map{entries.getJSONObject(it).getString("id")}.toSet()
                val ids=(0 until response.length()).map{response.getString(it)}
                require(ids.isNotEmpty() && ids.toSet().size==ids.size && ids.all{it in submitted}){"Invalid server acknowledgement"}
                store.acknowledge(ids);count+=ids.size
            } finally {connection.disconnect()}
        } while(true)
        return count
    }
}
