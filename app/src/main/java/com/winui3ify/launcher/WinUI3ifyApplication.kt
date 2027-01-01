package com.winui3ify.launcher

import android.app.Application
import com.topjohnwu.superuser.Shell
import com.winui3ify.launcher.xposed.XposedBridgeState

class WinUI3ifyApplication : Application() {

    companion object {
        init {
            // Configure topjohnwu's libsu global Shell builder before any Shell instance is created.
            Shell.enableVerboseLogging = BuildConfig.DEBUG
            Shell.setDefaultBuilder(
                Shell.Builder.create()
                    .setFlags(Shell.FLAG_MOUNT_MASTER)
                    .setTimeout(10)
            )
        }
    }

    override fun onCreate() {
        super.onCreate()
        // Direct-Boot-safe: only touches Device Protected Storage and XposedServiceHelper;
        // never accesses credential-protected SharedPreferences before UserManager.isUserUnlocked().
        XposedBridgeState.initialize(this)
    }
}
