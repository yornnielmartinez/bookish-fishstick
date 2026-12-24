package dev.kubetv.launcher

import android.app.Application
import dev.kubetv.core.engine.DefaultMojoEngineBridge
import dev.kubetv.core.engine.MojoEngineBridge

class KubeTvApplication : Application() {
    lateinit var engineBridge: MojoEngineBridge
        private set

    override fun onCreate() {
        super.onCreate()
        engineBridge = DefaultMojoEngineBridge(applicationContext)
    }
}
