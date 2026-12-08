package com.aquosr9.homeindicator.ui

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.View
import android.view.WindowInsets
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import com.aquosr9.homeindicator.R
import com.aquosr9.homeindicator.data.IndicatorStateStore
import com.aquosr9.homeindicator.service.HomeIndicatorService
import kotlin.math.roundToInt

/**
 * 極簡原生控制介面（零第三方框架依賴）：
 * 僅提供「啟動」按鈕、「關閉」按鈕與「目前狀態：已啟動／未啟動」。
 */
class MainActivity : Activity() {

    private lateinit var tvStatus: TextView
    private lateinit var btnStart: Button
    private lateinit var btnStop: Button

    private var pendingStartAfterPermission = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        @Suppress("DEPRECATION")
        window.setDecorFitsSystemWindows(false)
        setContentView(R.layout.activity_main)

        applySystemBarInsets(findViewById(R.id.rootContainer))

        tvStatus = findViewById(R.id.tvStatus)
        btnStart = findViewById(R.id.btnStart)
        btnStop = findViewById(R.id.btnStop)

        btnStart.setOnClickListener { handleStartClick() }
        btnStop.setOnClickListener { handleStopClick() }

        refreshState()
    }

    override fun onResume() {
        super.onResume()
        val hasOverlay = Settings.canDrawOverlays(this)

        if (pendingStartAfterPermission) {
            pendingStartAfterPermission = false
            if (hasOverlay) {
                activateService()
            } else {
                Toast.makeText(this, R.string.msg_permission_needed, Toast.LENGTH_SHORT).show()
            }
        } else if (IndicatorStateStore.isEnabled(this)) {
            if (hasOverlay) {
                HomeIndicatorService.start(this)
            } else {
                IndicatorStateStore.setEnabled(this, false)
                HomeIndicatorService.stop(this)
            }
        }

        refreshState()
    }

    private fun handleStartClick() {
        if (!Settings.canDrawOverlays(this)) {
            pendingStartAfterPermission = true
            Toast.makeText(this, R.string.msg_grant_overlay_hint, Toast.LENGTH_SHORT).show()
            val intent = Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:$packageName")
            )
            startActivity(intent)
            return
        }
        activateService()
        refreshState()
    }

    private fun handleStopClick() {
        pendingStartAfterPermission = false
        IndicatorStateStore.setEnabled(this, false)
        HomeIndicatorService.stop(this)
        refreshState()
    }

    private fun activateService() {
        IndicatorStateStore.setEnabled(this, true)
        HomeIndicatorService.start(this)
        requestNotificationPermissionIfNeeded()
    }

    private fun refreshState() {
        val isActive = IndicatorStateStore.isEnabled(this) && Settings.canDrawOverlays(this)
        tvStatus.text = getString(
            if (isActive) R.string.status_started else R.string.status_stopped
        )
        btnStart.isEnabled = !isActive
        btnStop.isEnabled = isActive
    }

    private fun applySystemBarInsets(view: View) {
        val pad = (24 * resources.displayMetrics.density).roundToInt()
        view.setOnApplyWindowInsetsListener { target, insets ->
            val bars = insets.getInsets(WindowInsets.Type.systemBars())
            target.setPadding(
                bars.left + pad,
                bars.top + pad,
                bars.right + pad,
                bars.bottom + pad
            )
            insets
        }
    }

    private fun requestNotificationPermissionIfNeeded() {
        if (checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), REQ_NOTIFICATIONS)
        }
    }

    companion object {
        private const val REQ_NOTIFICATIONS = 1001
    }
}
