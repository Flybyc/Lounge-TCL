import tv.lounge.feature.home.TclPolicy

fun main() {
    with(TclPolicy) {
        check(backdrop(1920,1080))
        check(backdrop(1280,720))
        check(backdrop(1918,1080))
        check(!backdrop(1280,1920))
        check(!backdrop(1920,1440))
        check(!backdrop(2560,1080))
        check(!backdrop(960,540))
        check(!backdrop(-1,-1))
        val pkg = "com.amazon.tv.launcher"
        val home = "$pkg.ui.HomeActivity"
        check(amazonHome(pkg, home, null))
        check(amazonHome(pkg, "ActualHome", "ActualHome"))
        check(!amazonHome(pkg, "$pkg.ui.MainSettingsActivity", home))
        check(!amazonHome("com.github.damontecres.wholphin", home, home))
        check(!amazonHome(pkg, null, null))
    }
    fun run(vararg samples: Boolean?) = TclPolicy.Wake().let { gate -> samples.count { gate.sample(it,true,false) } }
    check(run(true,true,true,true,true,true) == 2)
    check(run(true,false,true,true) == 0)
    check(run(true,null,true) == 0)
    check(run(null,null,true,true) == 1)
    check(!TclPolicy.Wake().sample(true,false,false))
    val done = TclPolicy.Wake()
    check(!done.sample(true,true,false))
    check(!done.sample(true,true,true))
    check(!done.sample(true,true,false))
    check(!done.sample(true,true,false))
    println("TCL tests OK")
}
