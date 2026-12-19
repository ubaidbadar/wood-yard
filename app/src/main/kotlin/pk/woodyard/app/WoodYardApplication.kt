package pk.woodyard.app

import android.app.Application

class WoodYardApplication : Application() {
    /** Created on first use so process start stays fast; Firebase is only touched after the first screen draws. */
    val container: AppContainer by lazy(LazyThreadSafetyMode.SYNCHRONIZED) { AppContainer(this) }
}
