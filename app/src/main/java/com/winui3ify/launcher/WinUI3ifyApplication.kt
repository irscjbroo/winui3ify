package com.winui3ify.launcher

import android.app.Application
import com.topjohnwu.superuser.Shell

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
}
