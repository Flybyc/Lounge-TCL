package tv.lounge.launcher

import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.PowerManager
import android.provider.Settings
import android.util.Log
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.first
import tv.lounge.feature.home.TclPolicy

// The native Lounge service handles cold starts when it controls Home.
// Home on Fire is a separate application, so it needs its own boot fallback.
class TclBoot : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return
        val app = context.applicationContext as LoungeApplication
        val pending = goAsync()
        app.tclWake.start(boot = true).invokeOnCompletion { pending.finish() }
    }
}

internal class TclWake(private val app: LoungeApplication, private val scope: CoroutineScope) {
    private var check: Job? = null
    fun stop() { check?.cancel() }

    fun start(boot: Boolean = false): Job {
        stop()
        val since = System.currentTimeMillis() - if (boot) 12_000L else 800L
        return scope.launch(Dispatchers.IO) {
            withTimeoutOrNull(8_000L) {
                if (android.os.Build.MODEL != "AFTDEC012E" || app.packageName != "tv.lounge.launcher.tcl") return@withTimeoutOrNull
                val services = Settings.Secure.getString(app.contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES).orEmpty().split(':')
                val external = services.any { it.startsWith("io.github.toolicious.homeonfire/") }
                val native = services.any { it.startsWith(app.packageName + "/") } && app.prefs.homeButton.first() && app.prefs.homeButtonSeen.first()
                if ((!external && !native) || (native && boot)) return@withTimeoutOrNull
                val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME).setPackage("com.amazon.tv.launcher")
                val resolved = app.packageManager.resolveActivity(intent, PackageManager.MATCH_DEFAULT_ONLY)?.activityInfo?.name
                val power = app.getSystemService(PowerManager::class.java) ?: return@withTimeoutOrNull
                val gate = TclPolicy.Wake()
                for (wait in longArrayOf(650, 500, 1100, 700, 1100, 700)) {
                    delay(wait)
                    val home = foreground(since, resolved)
                    withContext(Dispatchers.Main.immediate) {
                        if (gate.sample(home, power.isInteractive, MainActivity.homeInFront) &&
                            app.working.value && app.coreOrNull != null) {
                            val launch = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
                                .setClass(app, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            runCatching { app.startActivity(launch) }.onFailure { Log.w("Lounge", "Fire TV wake refused", it) }
                        }
                    }
                }
            }
        }.also { check = it }
    }

    // Only consider fresh activity transitions since wake. Do not persist usage data.
    private fun foreground(since: Long, resolved: String?): Boolean? = runCatching {
        val usage = app.getSystemService(UsageStatsManager::class.java) ?: return null
        val events = usage.queryEvents(since, System.currentTimeMillis()) ?: return null
        val e = UsageEvents.Event()
        var home: Boolean? = null
        while (events.hasNextEvent()) {
            events.getNextEvent(e)
            when (e.eventType) {
                UsageEvents.Event.ACTIVITY_RESUMED -> home = TclPolicy.amazonHome(e.packageName, e.className, resolved)
                UsageEvents.Event.ACTIVITY_PAUSED -> if (home == true && TclPolicy.amazonHome(e.packageName, e.className, resolved)) home = null
                UsageEvents.Event.SCREEN_NON_INTERACTIVE -> home = null
            }
        }
        home
    }.getOrNull()
}
