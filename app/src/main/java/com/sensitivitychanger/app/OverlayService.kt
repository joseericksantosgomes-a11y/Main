package com.sensitivitychanger.app

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.IBinder
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class OverlayService : Service() {
    private lateinit var windowManager: WindowManager
    private var bubble: View? = null
    private var panel: View? = null
    private var enabled = false

    override fun onCreate() {
        super.onCreate()
        enabled = getSharedPreferences(PREFERENCES, MODE_PRIVATE).getBoolean(ENABLED_KEY, false)
        createNotificationChannel()
        startForeground(NOTIFICATION_ID, buildNotification())
        windowManager = getSystemService(Context.WINDOW_SERVICE) as WindowManager
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (!Settings.canDrawOverlays(this)) {
            stopSelf()
            return START_NOT_STICKY
        }
        if (bubble == null && panel == null) showBubble()
        return START_NOT_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        removeOverlay(bubble)
        removeOverlay(panel)
        bubble = null
        panel = null
        super.onDestroy()
    }

    private fun showBubble() {
        val view = TextView(this).apply {
            text = "SC"
            textSize = 15f
            setTypeface(typeface, Typeface.BOLD)
            setTextColor(Color.rgb(19, 16, 29))
            gravity = Gravity.CENTER
            background = rounded(LAVENDER, 28)
            elevation = dp(8).toFloat()
            setOnClickListener { showPanel() }
        }
        bubble = view
        windowManager.addView(view, overlayParams(dp(54), dp(54)).apply {
            gravity = Gravity.TOP or Gravity.END
            x = dp(18)
            y = dp(140)
        })
    }

    private fun showPanel() {
        if (panel != null) return
        removeOverlay(bubble)
        bubble = null

        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(17), dp(16), dp(17), dp(16))
            background = rounded(CARD, 20)
            elevation = dp(12).toFloat()
        }
        container.addView(text("SENSITIVITY CHANGER", 12, MUTED, true), bottomMargin(9))
        container.addView(text("Painel de ajuste", 19, Color.WHITE, true), bottomMargin(5))
        val value = getSharedPreferences(PREFERENCES, MODE_PRIVATE)
            .getString(VALUE_KEY, "").orEmpty().ifBlank { "Não definido" }
        container.addView(text("Sensibilidade: $value", 14, SOFT_WHITE), bottomMargin(13))

        val status = text(
            if (enabled) "Painel ativado" else "Painel desativado",
            13,
            if (enabled) GREEN else MUTED
        )
        container.addView(status, bottomMargin(12))
        container.addView(button(if (enabled) "Desativar ajuste" else "Ativar ajuste", true) {
            enabled = !enabled
            getSharedPreferences(PREFERENCES, MODE_PRIVATE).edit().putBoolean(ENABLED_KEY, enabled).apply()
            status.text = if (enabled) "Painel ativado" else "Painel desativado"
            status.setTextColor(if (enabled) GREEN else MUTED)
            (it as Button).text = if (enabled) "Desativar ajuste" else "Ativar ajuste"
        }, bottomMargin(9))

        val controls = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        controls.addView(button("Minimizar", false) { minimizePanel() }, LinearLayout.LayoutParams(0, dp(46), 1f))
        controls.addView(View(this), LinearLayout.LayoutParams(dp(9), 1))
        controls.addView(button("Fechar painel", false) { stopSelf() }, LinearLayout.LayoutParams(0, dp(46), 1f))
        container.addView(controls)

        panel = container
        windowManager.addView(container, overlayParams(dp(300), WindowManager.LayoutParams.WRAP_CONTENT).apply {
            gravity = Gravity.TOP or Gravity.END
            x = dp(16)
            y = dp(140)
        })
    }

    private fun minimizePanel() {
        removeOverlay(panel)
        panel = null
        showBubble()
    }

    private fun overlayParams(width: Int, height: Int) = WindowManager.LayoutParams(
        width,
        height,
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            @Suppress("DEPRECATION")
            WindowManager.LayoutParams.TYPE_PHONE
        },
        WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
            WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
        PixelFormat.TRANSLUCENT
    )

    private fun removeOverlay(view: View?) {
        if (view != null) {
            windowManager.removeView(view)
        }
    }

    private fun text(value: String, size: Int, color: Int, bold: Boolean = false) =
        TextView(this).apply {
            text = value
            textSize = size.toFloat()
            setTextColor(color)
            if (bold) setTypeface(typeface, Typeface.BOLD)
            setLineSpacing(dp(2).toFloat(), 1f)
        }

    private fun button(value: String, primary: Boolean, onClick: (View) -> Unit) =
        Button(this).apply {
            text = value
            textSize = 13f
            isAllCaps = false
            setTypeface(typeface, Typeface.BOLD)
            setTextColor(if (primary) Color.rgb(19, 16, 29) else Color.WHITE)
            background = rounded(if (primary) LAVENDER else 0xFF30323D.toInt(), 12)
            minHeight = dp(46)
            setPadding(dp(8), 0, dp(8), 0)
            setOnClickListener { onClick(it) }
        }

    private fun bottomMargin(bottom: Int) =
        LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
            bottomMargin = dp(bottom)
        }

    private fun rounded(color: Int, radius: Int) = GradientDrawable().apply {
        setColor(color)
        cornerRadius = dp(radius).toFloat()
    }

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(CHANNEL_ID, "Painel flutuante", NotificationManager.IMPORTANCE_LOW)
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
    }

    private fun buildNotification(): Notification {
        val pendingIntentFlags = PendingIntent.FLAG_UPDATE_CURRENT or
            (if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) PendingIntent.FLAG_IMMUTABLE else 0)
        val openApp = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java),
            pendingIntentFlags
        )
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Notification.Builder(this, CHANNEL_ID)
        } else {
            @Suppress("DEPRECATION")
            Notification.Builder(this)
        }.setSmallIcon(android.R.drawable.ic_menu_view)
            .setContentTitle("Sensitivity Changer")
            .setContentText("Toque para abrir o aplicativo. Feche o painel pelo botão flutuante.")
            .setContentIntent(openApp)
            .setOngoing(true)
            .build()
    }

    companion object {
        const val PREFERENCES = "sensitivity_preferences"
        const val VALUE_KEY = "sensitivity_value"
        private const val ENABLED_KEY = "sensitivity_enabled"
        private const val CHANNEL_ID = "sensitivity_overlay"
        private const val NOTIFICATION_ID = 1001
        private const val MUTED = 0xFF9A9DAB.toInt()
        private const val SOFT_WHITE = 0xFFE3E5EC.toInt()
        private const val CARD = 0xFF171920.toInt()
        private const val LAVENDER = 0xFFB9A2FF.toInt()
        private const val GREEN = 0xFF62D6A4.toInt()
    }
}
