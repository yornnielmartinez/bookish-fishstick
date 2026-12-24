package dev.kubetv.core.engine.placeholder

import android.app.Service
import android.content.Intent
import android.os.IBinder

/**
 * Placeholder foreground service occupying the isolated `:game` process slot
 * until upstream MojoLauncher's `git.artdeell.mojo.services.GameService` is linked.
 */
class EngineKeepAliveService : Service() {
    override fun onBind(intent: Intent?): IBinder? = null
}
