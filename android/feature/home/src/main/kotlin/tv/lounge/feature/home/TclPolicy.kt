package tv.lounge.feature.home

object TclPolicy {
    // Keep the original 1.0.2-tcl.2 aspect ratio tolerance.
    fun backdrop(width: Int, height: Int): Boolean =
        width >= 1280 && height >= 720 &&
            width * 9L in (height * 15L)..(height * 17L)

    fun amazonHome(pkg: String?, screen: String?, resolved: String?): Boolean =
        pkg == "com.amazon.tv.launcher" && !screen.isNullOrBlank() &&
            !screen.contains("settings", ignoreCase = true) &&
            (screen == resolved || screen == "com.amazon.tv.launcher.ui.HomeActivity")

    class Wake {
        private var matches = 0
        private var attempts = 0
        private var stopped = false

        // null means no current foreground information. Never act on stale evidence.
        fun sample(home: Boolean?, interactive: Boolean, loungeVisible: Boolean): Boolean {
            if (!interactive || loungeVisible || home == false) stopped = true
            if (stopped || attempts >= 2) return false
            if (home != true) { matches = 0; return false }
            if (++matches < 2) return false
            matches = 0
            attempts++
            return true
        }
    }
}
