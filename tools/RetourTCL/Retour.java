package local.tcl.retour;

import android.accessibilityservice.AccessibilityService;
import android.content.ComponentName;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Handler;
import android.os.Looper;
import android.os.PowerManager;
import android.os.SystemClock;
import android.util.Log;
import android.view.accessibility.AccessibilityEvent;

public final class Retour extends AccessibilityService {
    private static final String AMAZON = "com.amazon.tv.launcher";
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable redirect = this::openLounge;
    private ComponentName home;
    private long nextAllowed;

    @Override protected void onServiceConnected() {
        Intent intent = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME).setPackage(AMAZON);
        home = intent.resolveActivity(getPackageManager());
        Log.i("RetourTCL", "Service actif");
    }

    @Override public void onAccessibilityEvent(AccessibilityEvent event) {
        handler.removeCallbacks(redirect);
        if (!AMAZON.contentEquals(String.valueOf(event.getPackageName()))) return;
        String screen = String.valueOf(event.getClassName());
        if ("com.amazon.tv.launcher.ui.HomeActivity".equals(screen)
                || "com.amazon.tv.launcher.ui.HomeActivity_vNext".equals(screen)
                || (home != null && home.getClassName().equals(screen))) {
            // Give Home on Fire time to handle the physical Home key first.
            handler.postDelayed(redirect, 450);
        }
    }

    private void openLounge() {
        long now = SystemClock.elapsedRealtime();
        if (now < nextAllowed || !getSystemService(PowerManager.class).isInteractive()) return;
        PackageManager packages = getPackageManager();
        for (String name : new String[]{"tv.lounge.launcher.tcl", "tv.lounge.launcher"}) {
            Intent launch = packages.getLeanbackLaunchIntentForPackage(name);
            if (launch == null) launch = packages.getLaunchIntentForPackage(name);
            if (launch == null) continue;
            nextAllowed = now + 2500;
            try {
                startActivity(launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
                Log.i("RetourTCL", "Retour vers Lounge");
            } catch (RuntimeException e) {
                Log.w("RetourTCL", "Lancement refusé", e);
            }
            return;
        }
    }

    @Override public void onInterrupt() { handler.removeCallbacks(redirect); }
    @Override public void onDestroy() {
        handler.removeCallbacks(redirect);
        super.onDestroy();
    }
}
