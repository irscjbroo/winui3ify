package com.winui3ify.launcher.data

import android.content.Context
import android.content.res.Configuration
import android.provider.Settings
import com.topjohnwu.superuser.Shell
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt

enum class RootStatus {
    CHECKING,
    GRANTED,
    DENIED
}

data class QuickSettingsState(
    val rootStatus: RootStatus = RootStatus.CHECKING,
    val rootDetail: String = "Checking root shell…",
    val wifiEnabled: Boolean? = null,
    val bluetoothEnabled: Boolean? = null,
    val darkModeEnabled: Boolean? = null,
    val brightnessFraction: Float = 0.65f,
    val busyToggle: String? = null,
    val lastError: String? = null
)

class RootShellManager(private val context: Context) {

    suspend fun ensureRootShell(forceRetry: Boolean = false): Pair<RootStatus, String> =
        withContext(Dispatchers.IO) {
            runCatching {
                if (forceRetry) {
                    val cached = Shell.getCachedShell()
                    if (cached != null && !cached.isRoot) {
                        runCatching { cached.close() }
                    }
                }

                val shell = Shell.getShell()
                if (shell.isRoot) {
                    val uidResult = Shell.cmd("id -u").exec()
                    val uid = uidResult.out.firstOrNull()?.trim().orEmpty()
                    if (uid == "0" || uidResult.isSuccess) {
                        RootStatus.GRANTED to "Root shell active (uid=0)"
                    } else {
                        RootStatus.GRANTED to "Root shell active"
                    }
                } else {
                    RootStatus.DENIED to "Root not granted — grant superuser access to enable root toggles"
                }
            }.getOrElse { error ->
                RootStatus.DENIED to (error.message ?: "Unable to initialize root shell")
            }
        }

    suspend fun readToggleStates(isRootGranted: Boolean): Triple<Boolean?, Boolean?, Boolean?> =
        withContext(Dispatchers.IO) {
            val wifi = readWifiState(isRootGranted)
            val bluetooth = readBluetoothState(isRootGranted)
            val darkMode = readDarkModeState(isRootGranted)
            Triple(wifi, bluetooth, darkMode)
        }

    suspend fun readBrightnessFraction(isRootGranted: Boolean): Float = withContext(Dispatchers.IO) {
        val rawSystem = runCatching {
            Settings.System.getInt(context.contentResolver, Settings.System.SCREEN_BRIGHTNESS)
        }.getOrNull()

        val value = rawSystem ?: if (isRootGranted) {
            runCatching {
                Shell.cmd("settings get system screen_brightness")
                    .exec()
                    .out
                    .firstOrNull()
                    ?.trim()
                    ?.toIntOrNull()
            }.getOrNull()
        } else {
            null
        }

        if (value != null && value >= 0) {
            (value.toFloat() / 255f).coerceIn(0.05f, 1f)
        } else {
            0.65f
        }
    }

    suspend fun setSystemBrightness(fraction: Float, isRootGranted: Boolean) =
        withContext(Dispatchers.IO) {
            val level = (fraction.coerceIn(0.02f, 1f) * 255f).roundToInt().coerceIn(5, 255)
            if (isRootGranted) {
                runCatching {
                    Shell.cmd(
                        "settings put system screen_brightness_mode 0",
                        "settings put system screen_brightness $level"
                    ).exec()
                }
            } else if (Settings.System.canWrite(context)) {
                runCatching {
                    Settings.System.putInt(
                        context.contentResolver,
                        Settings.System.SCREEN_BRIGHTNESS_MODE,
                        Settings.System.SCREEN_BRIGHTNESS_MODE_MANUAL
                    )
                    Settings.System.putInt(
                        context.contentResolver,
                        Settings.System.SCREEN_BRIGHTNESS,
                        level
                    )
                }
            }
        }

    suspend fun setWifiEnabled(enabled: Boolean): Result<Unit> =
        executeRootToggle(if (enabled) "svc wifi enable" else "svc wifi disable")

    suspend fun setBluetoothEnabled(enabled: Boolean): Result<Unit> =
        executeRootToggle(if (enabled) "svc bluetooth enable" else "svc bluetooth disable")

    suspend fun setDarkModeEnabled(enabled: Boolean): Result<Unit> =
        executeRootToggle(if (enabled) "cmd uimode night yes" else "cmd uimode night no")

    suspend fun grantOverlayPermission(): Result<Unit> =
        executeRootToggle("appops set ${context.packageName} SYSTEM_ALERT_WINDOW allow")

    suspend fun softRestartSystemUi(): Result<Unit> =
        executeRootToggle("pkill -f com.android.systemui")

    suspend fun readXposedDiagnosticsLogcat(): List<String> = withContext(Dispatchers.IO) {
        readShellLines("logcat -d -s WinUI3ifyXposed:I -t 40")
            .orEmpty()
            .filter { it.isNotBlank() && !it.startsWith("---------") }
    }

    suspend fun readShellLines(command: String): List<String>? = withContext(Dispatchers.IO) {
        val shell = Shell.getCachedShell()
        if (shell == null || !shell.isRoot) return@withContext null
        runCatching {
            val result = Shell.cmd(command).exec()
            if (result.isSuccess) result.out else null
        }.getOrNull()
    }

    private suspend fun executeRootToggle(command: String): Result<Unit> =
        withContext(Dispatchers.IO) {
            val shell = runCatching { Shell.getShell() }.getOrNull()
            if (shell == null || !shell.isRoot) {
                return@withContext Result.failure(
                    IllegalStateException("Root shell is not granted")
                )
            }

            runCatching {
                val result = Shell.cmd(command).exec()
                if (result.isSuccess) {
                    Result.success(Unit)
                } else {
                    val detail = (result.err + result.out)
                        .joinToString(" ")
                        .trim()
                        .ifEmpty { "Exit code ${result.code}" }
                    Result.failure(IllegalStateException("Command failed: $detail"))
                }
            }.getOrElse { Result.failure(it) }
        }

    private fun readWifiState(isRootGranted: Boolean): Boolean? {
        if (isRootGranted) {
            val output = runCatching {
                Shell.cmd("settings get global wifi_on").exec().out.firstOrNull()?.trim()
            }.getOrNull()
            when (output) {
                "1", "2" -> return true
                "0" -> return false
            }
        }
        return runCatching {
            val value = Settings.Global.getInt(context.contentResolver, Settings.Global.WIFI_ON)
            value != 0
        }.getOrNull()
    }

    private fun readBluetoothState(isRootGranted: Boolean): Boolean? {
        if (isRootGranted) {
            val output = runCatching {
                Shell.cmd("settings get global bluetooth_on").exec().out.firstOrNull()?.trim()
            }.getOrNull()
            when (output) {
                "1" -> return true
                "0" -> return false
            }
        }
        return runCatching {
            val value = Settings.Global.getInt(
                context.contentResolver,
                Settings.Global.BLUETOOTH_ON
            )
            value != 0
        }.getOrNull()
    }

    private fun readDarkModeState(isRootGranted: Boolean): Boolean {
        if (isRootGranted) {
            val output = runCatching {
                Shell.cmd("cmd uimode night").exec().out.joinToString(" ").lowercase()
            }.getOrNull().orEmpty()
            if (output.contains("yes")) return true
            if (output.contains("no")) return false
        }
        val uiMode = context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK
        return uiMode == Configuration.UI_MODE_NIGHT_YES
    }
}
