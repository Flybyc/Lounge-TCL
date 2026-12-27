class Timer {
    private val due = mutableMapOf<Runnable,Long>()
    private var now = 0L
    fun postDelayed(f:Runnable, delay:Long) {due[f]=now+delay}
    fun removeCallbacks(f:Runnable) {due.remove(f)}
    fun advance(t:Long) {now+=t;due.filterValues{it<=now}.keys.toList().forEach {due.remove(it);it.run()}}
}
class Key(val action:Int,val keyCode:Int=23,val repeatCount:Int=0){
    companion object {const val ACTION_DOWN=0; const val KEYCODE_VOLUME_UP=24;const val KEYCODE_VOLUME_DOWN=25;const val KEYCODE_VOLUME_MUTE=164;const val KEYCODE_POWER=26;fun isModifierKey(k:Int)=false}
}
open class Base {open fun dispatchKeyEvent(event:Key)=false;open fun onPause(){};open fun onUserInteraction(){}}
class State(var value:Boolean)
class Harness: Base(){
    val window=this; val attributes=this; var flags=0
    fun addFlags(value:Int){flags=value}
    fun clearFlags(value:Int){flags=0}
    fun mutableStateOf(b:Boolean)=State(b)
    lateinit var core:String
    fun hasWindowFocus()=true
    private val idleHandler = Timer()
    private val idleVisible = mutableStateOf(false)
    private var inFront = false
    private val swallowed = mutableSetOf<Int>()
    private val releaseScreen = Runnable {
        if (idleVisible.value) window.clearFlags(1)
    }
    private val startIdle = Runnable {
        if (inFront && hasWindowFocus() && ::core.isInitialized) {
            idleVisible.value = true
            idleHandler.postDelayed(releaseScreen, 28 * 60_000L)
        }
    }

    private fun resetIdle() {
        idleHandler.removeCallbacks(startIdle)
        idleHandler.removeCallbacks(releaseScreen)
        idleVisible.value = false
        if (inFront && hasWindowFocus() && ::core.isInitialized) {
            val keep = 1
            if ((window.attributes.flags and keep) == 0) window.addFlags(keep)
            idleHandler.postDelayed(startIdle, 120_000L)
        } else {
            window.clearFlags(1)
        }
    }

    override fun dispatchKeyEvent(event: Key): Boolean {
        val wake = idleVisible.value
        resetIdle()
        val key = event.keyCode
        if (event.action == Key.ACTION_DOWN && event.repeatCount == 0) swallowed.remove(key)
        if (wake && !Key.isModifierKey(key) && key !in listOf(
                Key.KEYCODE_VOLUME_UP, Key.KEYCODE_VOLUME_DOWN,
                Key.KEYCODE_VOLUME_MUTE, Key.KEYCODE_POWER,
            )) swallowed.add(key)
        if (key in swallowed) {
            if (event.action != Key.ACTION_DOWN) swallowed.remove(key)
            return true
        }
        return super.dispatchKeyEvent(event)
    }

    override fun onUserInteraction() {
        super.onUserInteraction()
        resetIdle()
    }

    override fun onPause() {
        inFront = false
        swallowed.clear()
        resetIdle()
        super.onPause()
    }

    fun run(){
        core="ok";inFront=true;resetIdle();check(flags==1)
        idleHandler.advance(119999);check(!idleVisible.value)
        check(!dispatchKeyEvent(Key(0,19)));idleHandler.advance(119999);check(!idleVisible.value)
        onUserInteraction();idleHandler.advance(119999);check(!idleVisible.value)
        idleHandler.advance(1);check(idleVisible.value && flags==1)
        check(dispatchKeyEvent(Key(0)));check(!idleVisible.value);check(dispatchKeyEvent(Key(0,23,1)));check(dispatchKeyEvent(Key(1)))
        check(!dispatchKeyEvent(Key(0)));idleHandler.advance(120000);check(idleVisible.value)
        idleHandler.advance(1679999);check(flags==1);idleHandler.advance(1);check(flags==0)
        onUserInteraction();check(flags==1 && !idleVisible.value)
        onPause();idleHandler.advance(1800000);check(flags==0 && !idleVisible.value)
        println("PASS - inactivity, remote DOWN/repeat/UP, interaction, release and pause")
    }
}
fun main(){Harness().run()}
