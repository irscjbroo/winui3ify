package com.winui3ify.launcher.data

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.Drawable
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AppRepository(private val context: Context) {

    private val packageManager: PackageManager = context.packageManager

    suspend fun loadLaunchableApps(): List<AppInfo> = withContext(Dispatchers.IO) {
        val launcherIntent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }

        val resolveInfos = packageManager.queryIntentActivities(
            launcherIntent,
            PackageManager.ResolveInfoFlags.of(0)
        )

        val selfPackage = context.packageName
        val seenKeys = HashSet<String>(resolveInfos.size)

        resolveInfos.mapNotNull { resolveInfo ->
            val activityInfo = resolveInfo.activityInfo ?: return@mapNotNull null
            val packageName = activityInfo.packageName ?: return@mapNotNull null
            if (packageName == selfPackage) return@mapNotNull null

            val activityName = activityInfo.name ?: return@mapNotNull null
            val key = "$packageName/$activityName"
            if (!seenKeys.add(key)) return@mapNotNull null

            val label = runCatching {
                resolveInfo.loadLabel(packageManager)?.toString()?.trim()
            }.getOrNull().orEmpty().ifEmpty { packageName }

            val icon = runCatching {
                resolveInfo.loadIcon(packageManager)?.toSizedImageBitmap(ICON_SIZE_PX)
            }.getOrNull()

            AppInfo(
                label = label,
                packageName = packageName,
                activityName = activityName,
                icon = icon
            )
        }.sortedWith(compareBy(String.CASE_INSENSITIVE_ORDER) { it.label })
    }

    fun launchApp(app: AppInfo): Boolean {
        return runCatching {
            val componentIntent = Intent.makeMainActivity(
                ComponentName(app.packageName, app.activityName)
            ).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
            }
            context.startActivity(componentIntent)
            true
        }.getOrElse {
            runCatching {
                val fallbackIntent = packageManager.getLaunchIntentForPackage(app.packageName)
                    ?: return false
                fallbackIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(fallbackIntent)
                true
            }.getOrDefault(false)
        }
    }

    private fun Drawable.toSizedImageBitmap(sizePx: Int): ImageBitmap {
        val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        setBounds(0, 0, sizePx, sizePx)
        draw(canvas)
        return bitmap.asImageBitmap()
    }

    private companion object {
        const val ICON_SIZE_PX = 128
    }
}
