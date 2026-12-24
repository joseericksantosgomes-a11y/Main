package com.sensitivitychanger

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.IBinder
import android.provider.Settings
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class OverlayService : Service() {
    private lateinit var windowManager: WindowManager
    private var bubble: TextView? = null
    private var panel: LinearLayout? = null
    private var isActive = false
    private val preferences by lazy { getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE) }

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        isActive = preferences.getBoolean(KEY_ACTIVE, false)
        createNotificationChannel()
        if (Build.VERSION.SDK_INT >= 34) {
            startForeground(
                NOTIFICATION_ID,
                buildNotification(),
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
            )
        } else {
            startForeground(NOTIFICATION_ID, buildNotification())
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (!Settings.canDrawOverlays(this)) {
            stopSelf()
            return START_NOT_STICKY
        }
        if (bubble == null) addBubble()
        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        removeView(panel)
        removeView(bubble)
        panel = null
        bubble = null
        preferences.edit().putBoolean(KEY_ACTIVE, false).apply()
        super.onDestroy()
    }

    private fun addBubble() {
        val button = TextView(this).apply {
            text = "S"
            textSize = 20f
            setTypeface(typeface, Typeface.BOLD)
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            background = rounded(ACCENT, dp(30))
            elevation = dp(8).toFloat()
        }
        val params = WindowManager.LayoutParams(
            dp(56), dp(56), overlayType(),
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = dp(18)
            y = dp(220)
        }

        var downX = 0f
        var downY = 0f
        var startX = 0
        var startY = 0
        var moved = false
        button.setOnTouchListener { view, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    downX = event.rawX
                    downY = event.rawY
                    startX = params.x
                    startY = params.y
                    moved = false
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    val dx = (event.rawX - downX).toInt()
                    val dy = (event.rawY - downY).toInt()
                    if (kotlin.math.abs(dx) + kotlin.math.abs(dy) > dp(6)) moved = true
                    params.x = startX + dx
                    params.y = startY + dy
                    windowManager.updateViewLayout(view, params)
                    true
                }
                MotionEvent.ACTION_UP -> {
                    if (!moved) togglePanel()
                    true
                }
                else -> false
            }
        }
        windowManager.addView(button, params)
        bubble = button
    }

    private fun togglePanel() {
        if (panel != null) {
            removeView(panel)
            panel = null
        } else {
            showPanel()
        }
    }

    private fun showPanel() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(14), dp(16), dp(14))
            background = rounded(SURFACE, dp(18)).apply {
                setStroke(dp(1), 0xFF343E50.toInt())
            }
            elevation = dp(10).toFloat()
        }
        root.addView(text("SENSITIVITY CHANGER", 12, ACCENT, true))
        root.addView(text(
            "Perfil salvo: ${preferences.getString(KEY_SENSITIVITY, "1.0")}",
            14, TEXT, false
        ).apply { setPadding(0, dp(8), 0, dp(10)) })
        root.addView(text(
            if (isActive) "Perfil local ativado" else "Perfil local pausado",
            13, MUTED, false
        ).apply { setPadding(0, 0, 0, dp(10)) })
        root.addView(button(if (isActive) "Desativar perfil local" else "Ativar perfil local") {
            isActive = !isActive
            preferences.edit().putBoolean(KEY_ACTIVE, isActive).apply()
            removeView(panel)
            panel = null
            showPanel()
        })
        root.addView(button("Minimizar") {
            removeView(panel)
            panel = null
        }.apply { setPadding(0, dp(8), 0, 0) })
        root.addView(button("Encerrar e remover bolha") {
            stopSelf()
        }.apply { setPadding(0, dp(8), 0, 0) })

        val params = WindowManager.LayoutParams(
            dp(272), WindowManager.LayoutParams.WRAP_CONTENT, overlayType(),
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = dp(18)
            y = dp(286)
        }
        windowManager.addView(root, params)
        panel = root
    }

    private fun button(title: String, onClick: () -> Unit): Button =
        Button(this).apply {
            text = title
            textSize = 13f
            isAllCaps = false
            setTextColor(Color.WHITE)
            background = rounded(BUTTON, dp(10))
            minHeight = dp(46)
            setOnClickListener { onClick() }
        }

    private fun text(value: String, size: Int, color: Int, bold: Boolean): TextView =
        TextView(this).apply {
            text = value
            textSize = size.toFloat()
            setTextColor(color)
            if (bold) setTypeface(typeface, Typeface.BOLD)
        }

    private fun rounded(color: Int, radius: Int) = GradientDrawable().apply {
        setColor(color)
        cornerRadius = radius.toFloat()
    }

    @Suppress("DEPRECATION")
    private fun overlayType() =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            WindowManager.LayoutParams.TYPE_PHONE
        }

    private fun removeView(view: View?) {
        if (view?.isAttachedToWindow == true) windowManager.removeView(view)
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(
                NotificationChannel(CHANNEL_ID, "Painel flutuante", NotificationManager.IMPORTANCE_LOW)
            )
        }
    }

    private fun buildNotification(): Notification {
        val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Notification.Builder(this, CHANNEL_ID)
        } else {
            @Suppress("DEPRECATION")
            Notification.Builder(this)
        }
        return builder
            .setContentTitle("Sensitivity Changer")
            .setContentText("Painel flutuante disponível; o perfil é local ao aplicativo.")
            .setSmallIcon(android.R.drawable.ic_menu_preferences)
            .setOngoing(true)
            .build()
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    companion object {
        const val PREFERENCES = "sensitivity_changer"
        const val KEY_SENSITIVITY = "sensitivity_value"
        const val KEY_ACTIVE = "profile_active"
        private const val CHANNEL_ID = "floating_profile"
        private const val NOTIFICATION_ID = 101
        private const val ACCENT = 0xFF526DFF.toInt()
        private const val SURFACE = 0xFF171C26.toInt()
        private const val BUTTON = 0xFF283247.toInt()
        private const val TEXT = 0xFFF4F6FA.toInt()
        private const val MUTED = 0xFFA8B1C2.toInt()
    }
}
