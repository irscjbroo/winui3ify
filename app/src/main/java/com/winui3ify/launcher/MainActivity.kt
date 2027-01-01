package com.winui3ify.launcher

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Color
import android.os.Bundle
import android.view.MotionEvent
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.winui3ify.launcher.ui.LauncherScreen
import com.winui3ify.launcher.ui.components.LocalStylusHoverSnapshot
import com.winui3ify.launcher.ui.components.StylusHoverSnapshot
import com.winui3ify.launcher.ui.theme.WinUI3ifyTheme
import com.winui3ify.launcher.viewmodel.LauncherViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: LauncherViewModel by viewModels()

    private var stylusHoverSnapshot by mutableStateOf(StylusHoverSnapshot())
    private var homeReturnNonce by mutableIntStateOf(0)

    private val packageChangeReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            viewModel.refreshInstalledApps()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT)
        )
        super.onCreate(savedInstanceState)

        registerPackageChangeReceiver()

        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            WinUI3ifyTheme(fluentSettings = uiState.fluentSettings) {
                CompositionLocalProvider(
                    LocalStylusHoverSnapshot provides stylusHoverSnapshot
                ) {
                    LauncherScreen(
                        viewModel = viewModel,
                        homeReturnNonce = homeReturnNonce
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        viewModel.closeAllOverlays()
        homeReturnNonce++
    }

    override fun dispatchGenericMotionEvent(ev: MotionEvent): Boolean {
        val action = ev.actionMasked
        if (action == MotionEvent.ACTION_HOVER_ENTER ||
            action == MotionEvent.ACTION_HOVER_MOVE ||
            action == MotionEvent.ACTION_HOVER_EXIT
        ) {
            val toolType = if (ev.pointerCount > 0) {
                ev.getToolType(0)
            } else {
                MotionEvent.TOOL_TYPE_UNKNOWN
            }
            val isStylus = toolType == MotionEvent.TOOL_TYPE_STYLUS ||
                toolType == MotionEvent.TOOL_TYPE_ERASER
            val isHoverPointer = isStylus || toolType == MotionEvent.TOOL_TYPE_MOUSE

            if (isHoverPointer) {
                stylusHoverSnapshot = if (action == MotionEvent.ACTION_HOVER_EXIT) {
                    StylusHoverSnapshot(
                        isHovering = false,
                        isStylus = isStylus,
                        rootX = ev.x,
                        rootY = ev.y,
                        action = action
                    )
                } else {
                    StylusHoverSnapshot(
                        isHovering = true,
                        isStylus = isStylus,
                        rootX = ev.x,
                        rootY = ev.y,
                        action = action
                    )
                }
            }
        }
        return super.dispatchGenericMotionEvent(ev)
    }

    override fun onDestroy() {
        runCatching { unregisterReceiver(packageChangeReceiver) }
        super.onDestroy()
    }

    private fun registerPackageChangeReceiver() {
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_PACKAGE_ADDED)
            addAction(Intent.ACTION_PACKAGE_REMOVED)
            addAction(Intent.ACTION_PACKAGE_CHANGED)
            addAction(Intent.ACTION_PACKAGE_REPLACED)
            addDataScheme("package")
        }
        registerReceiver(packageChangeReceiver, filter, Context.RECEIVER_NOT_EXPORTED)
    }
}
