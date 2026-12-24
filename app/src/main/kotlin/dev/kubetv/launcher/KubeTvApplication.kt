package dev.kubetv.launcher

import android.app.Application
import dev.kubetv.core.engine.luanti.LuantiEngineManager

class KubeTvApplication : Application() {
    lateinit var luantiManager: LuantiEngineManager
        private set

    override fun onCreate() {
        super.onCreate()
        luantiManager = LuantiEngineManager(applicationContext)
    }
}
