package com.winui3ify.launcher.data

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.math.roundToInt

data class SystemMetrics(
    val batteryPercent: Int = 0,
    val isCharging: Boolean = false,
    val batteryTempC: Float? = null,
    val cpuUsagePercent: Int? = null,
    val cpuFreqMhz: Int? = null,
    val cpuCores: Int = Runtime.getRuntime().availableProcessors(),
    val ramUsedMb: Int = 0,
    val ramTotalMb: Int = 0
) {
    val ramUsedPercent: Int
        get() = if (ramTotalMb > 0) {
            ((ramUsedMb.toFloat() / ramTotalMb.toFloat()) * 100f).roundToInt().coerceIn(0, 100)
        } else {
            0
        }
}

class SystemMetricsProvider(
    private val context: Context,
    private val rootShellManager: RootShellManager
) {
    private var previousTotalTicks: Long? = null
    private var previousIdleTicks: Long? = null

    suspend fun sample(isRootGranted: Boolean): SystemMetrics = withContext(Dispatchers.IO) {
        val batteryIntent = context.registerReceiver(
            null,
            IntentFilter(Intent.ACTION_BATTERY_CHANGED)
        )

        val level = batteryIntent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = batteryIntent?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
        val batteryPercent = if (level >= 0 && scale > 0) {
            ((level.toFloat() / scale.toFloat()) * 100f).roundToInt().coerceIn(0, 100)
        } else {
            0
        }

        val status = batteryIntent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
            status == BatteryManager.BATTERY_STATUS_FULL

        val tempTenths = batteryIntent?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, Int.MIN_VALUE)
            ?: Int.MIN_VALUE
        val batteryTempC = if (tempTenths != Int.MIN_VALUE && tempTenths > 0) {
            tempTenths / 10f
        } else {
            null
        }

        val cpuUsagePercent = readCpuUsagePercent(isRootGranted)
        val cpuFreqMhz = readCpuFreqMhz(isRootGranted)
        val cores = Runtime.getRuntime().availableProcessors().coerceAtLeast(1)
        val (ramUsedMb, ramTotalMb) = readRamUsageMb()

        SystemMetrics(
            batteryPercent = batteryPercent,
            isCharging = isCharging,
            batteryTempC = batteryTempC,
            cpuUsagePercent = cpuUsagePercent,
            cpuFreqMhz = cpuFreqMhz,
            cpuCores = cores,
            ramUsedMb = ramUsedMb,
            ramTotalMb = ramTotalMb
        )
    }

    private fun readRamUsageMb(): Pair<Int, Int> {
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
            ?: return 0 to 0
        val memInfo = ActivityManager.MemoryInfo()
        am.getMemoryInfo(memInfo)
        val totalMb = (memInfo.totalMem / (1024L * 1024L)).toInt().coerceAtLeast(0)
        val availMb = (memInfo.availMem / (1024L * 1024L)).toInt().coerceAtLeast(0)
        val usedMb = (totalMb - availMb).coerceAtLeast(0)
        return usedMb to totalMb
    }

    private suspend fun readCpuUsagePercent(isRootGranted: Boolean): Int? {
        val line = if (isRootGranted) {
            rootShellManager.readShellLines("head -n 1 /proc/stat")?.firstOrNull()
        } else {
            runCatching { File("/proc/stat").useLines { it.firstOrNull() } }.getOrNull()
        } ?: return null

        val parts = line.trim().split(Regex("\\s+"))
        if (parts.size < 5 || parts[0] != "cpu") return null

        val values = parts.drop(1).mapNotNull { it.toLongOrNull() }
        if (values.size < 4) return null

        val idle = values[3] + (values.getOrNull(4) ?: 0L)
        val total = values.sum()

        val prevTotal = previousTotalTicks
        val prevIdle = previousIdleTicks
        previousTotalTicks = total
        previousIdleTicks = idle

        if (prevTotal == null || prevIdle == null) return null

        val deltaTotal = total - prevTotal
        val deltaIdle = idle - prevIdle
        if (deltaTotal <= 0L) return null

        val usage = ((deltaTotal - deltaIdle).toDouble() / deltaTotal.toDouble()) * 100.0
        return usage.roundToInt().coerceIn(0, 100)
    }

    private suspend fun readCpuFreqMhz(isRootGranted: Boolean): Int? {
        val freqPath = "/sys/devices/system/cpu/cpu0/cpufreq/scaling_cur_freq"
        val raw = runCatching { File(freqPath).readText().trim() }.getOrNull()
            ?: if (isRootGranted) {
                rootShellManager.readShellLines("cat $freqPath")?.firstOrNull()?.trim()
            } else {
                null
            }
        val khz = raw?.toLongOrNull() ?: return null
        return (khz / 1000L).toInt().takeIf { it > 0 }
    }
}
