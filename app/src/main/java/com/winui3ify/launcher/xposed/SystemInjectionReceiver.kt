package com.winui3ify.launcher.xposed

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.util.Log
import com.winui3ify.launcher.overlay.WinUiOverlayService

/**
 * Direct-Boot-aware receiver handling explicit triggers and hook diagnostic reports
 * sent from WinUI3ify's Modern Xposed API 102 hooks running inside `com.android.systemui`.
 */
class SystemInjectionReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {
        val action = intent?.action ?: return
        when (action) {
            XposedConfig.ACTION_SHOW_GLOBAL_QS -> {
                WinUiOverlayService.showQuickSettings(context)
            }

            XposedConfig.ACTION_SHOW_GLOBAL_VOLUME -> {
                val stream = intent.getIntExtra(
                    XposedConfig.EXTRA_VOLUME_STREAM,
                    AudioManager.STREAM_MUSIC
                )
                WinUiOverlayService.showVolumeFlyout(context, stream)
            }

            XposedConfig.ACTION_HOOK_DIAGNOSTICS -> {
                val lines = intent.getStringArrayListExtra(XposedConfig.EXTRA_DIAGNOSTICS_LINES)
                    ?: return
                Log.i(XposedConfig.TAG, "Received ${lines.size} SystemUI hook diagnostic lines")
                XposedBridgeState.updateDiagnostics(context, lines)
            }
        }
    }
}
