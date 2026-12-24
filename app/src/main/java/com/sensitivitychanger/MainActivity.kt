package com.sensitivitychanger

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.content.Context
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    private val preferences by lazy { getSharedPreferences(OverlayService.PREFERENCES, MODE_PRIVATE) }
    private lateinit var sensitivityInput: EditText
    private lateinit var permissionStatus: TextView
    private var waitingForOverlayPermission = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(12, 15, 22)
        window.navigationBarColor = Color.rgb(12, 15, 22)
        window.decorView.systemUiVisibility = 0
        setContentView(createScreen())
    }

    override fun onResume() {
        super.onResume()
        if (::permissionStatus.isInitialized) {
            updatePermissionStatus()
        }
        if (waitingForOverlayPermission && Settings.canDrawOverlays(this)) {
            waitingForOverlayPermission = false
            startOverlay()
        }
    }

    @Suppress("DEPRECATION")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == REQUEST_OVERLAY && waitingForOverlayPermission) {
            waitingForOverlayPermission = false
            if (Settings.canDrawOverlays(this)) {
                startOverlay()
            } else {
                Toast.makeText(this, "A permissão de sobreposição não foi concedida.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun createScreen(): View {
        val scroll = ScrollView(this).apply {
            setBackgroundColor(BACKGROUND)
            isFillViewport = true
        }
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(24), dp(28), dp(24), dp(32))
        }
        scroll.addView(content)

        content.addView(label("SENSITIVITY CHANGER", 12, MUTED, true))
        content.addView(label("Controle seu perfil", 28, TEXT, true).apply {
            setPadding(0, dp(8), 0, dp(6))
        })
        content.addView(label("Ajustes organizados em uma interface simples e flutuante.", 15, MUTED, false))

        val permissionCard = card()
        permissionCard.addView(label("Permissão de sobreposição", 18, TEXT, true))
        permissionStatus = label("", 14, MUTED, false).apply {
            setPadding(0, dp(8), 0, dp(16))
        }
        permissionCard.addView(permissionStatus)
        permissionCard.addView(actionButton("Conceder permissão") {
            if (Settings.canDrawOverlays(this)) {
                Toast.makeText(this, "A permissão já está ativa.", Toast.LENGTH_SHORT).show()
            } else {
                @Suppress("DEPRECATION")
                startActivityForResult(
                    Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")),
                    REQUEST_OVERLAY
                )
            }
        })
        content.addView(permissionCard, sectionParams())

        val profileCard = card()
        profileCard.addView(label("Perfil de sensibilidade", 18, TEXT, true))
        profileCard.addView(label("Informe um valor para manter no seu perfil local.", 14, MUTED, false).apply {
            setPadding(0, dp(6), 0, dp(14))
        })
        sensitivityInput = EditText(this).apply {
            setSingleLine(true)
            setTextColor(TEXT)
            setHintTextColor(MUTED)
            hint = "Ex.: 1.25"
            textSize = 16f
            inputType = android.text.InputType.TYPE_CLASS_NUMBER or
                android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL or
                android.text.InputType.TYPE_NUMBER_FLAG_SIGNED
            setPadding(dp(14), dp(12), dp(14), dp(12))
            background = roundedField()
            setText(preferences.getString(OverlayService.KEY_SENSITIVITY, "1.0"))
        }
        profileCard.addView(sensitivityInput, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, dp(52)
        ))
        profileCard.addView(actionButton("Salvar perfil") { saveProfile() }.apply {
            setPadding(0, dp(14), 0, 0)
        })
        content.addView(profileCard, sectionParams())

        val overlayCard = card()
        overlayCard.addView(label("Acesso rápido", 18, TEXT, true))
        overlayCard.addView(label(
            "Ative a interface flutuante para abrir o painel sobre outros apps.",
            14, MUTED, false
        ).apply { setPadding(0, dp(6), 0, dp(14)) })
        overlayCard.addView(actionButton("Ativar interface flutuante") {
            if (!saveProfile()) return@actionButton
            if (!Settings.canDrawOverlays(this)) {
                waitingForOverlayPermission = true
                @Suppress("DEPRECATION")
                startActivityForResult(
                    Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")),
                    REQUEST_OVERLAY
                )
            } else {
                startOverlay()
            }
        })
        content.addView(overlayCard, sectionParams())

        val note = card().apply { setBackgroundColor(SURFACE_ALT) }
        note.addView(label("Importante", 15, ACCENT, true))
        note.addView(label(
            "O Android não permite que um app comum altere a sensibilidade da câmera ou os controles de outros apps. Este aplicativo salva o valor como perfil local e oferece um painel flutuante; a aplicação do ajuste depende de suporte dentro do app que você usa.",
            13, MUTED, false
        ).apply { setPadding(0, dp(8), 0, 0) })
        content.addView(note)

        updatePermissionStatus()
        return scroll
    }

    private fun saveProfile(): Boolean {
        val value = sensitivityInput.text.toString().trim()
        val number = value.replace(',', '.').toBigDecimalOrNull()
        if (number == null || number.signum() <= 0) {
            sensitivityInput.error = "Informe um número maior que zero."
            return false
        }
        preferences.edit().putString(OverlayService.KEY_SENSITIVITY, value).apply()
        (getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager)
            .hideSoftInputFromWindow(sensitivityInput.windowToken, 0)
        Toast.makeText(this, "Perfil salvo.", Toast.LENGTH_SHORT).show()
        return true
    }

    private fun startOverlay() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(Intent(this, OverlayService::class.java))
        } else {
            startService(Intent(this, OverlayService::class.java))
        }
        Toast.makeText(this, "Botão flutuante ativado.", Toast.LENGTH_SHORT).show()
        moveTaskToBack(true)
    }

    private fun updatePermissionStatus() {
        permissionStatus.text = if (Settings.canDrawOverlays(this)) {
            "Concedida — a bolha flutuante pode ser exibida."
        } else {
            "Necessária para exibir o painel sobre outros apps."
        }
    }

    private fun card(): LinearLayout = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(18), dp(18), dp(18), dp(18))
        background = rounded(SURFACE, dp(18))
    }

    private fun label(text: String, size: Int, color: Int, bold: Boolean): TextView =
        TextView(this).apply {
            this.text = text
            textSize = size.toFloat()
            setTextColor(color)
            if (bold) setTypeface(typeface, Typeface.BOLD)
            gravity = Gravity.START
        }

    private fun actionButton(text: String, onClick: () -> Unit): Button =
        Button(this).apply {
            this.text = text
            isAllCaps = false
            textSize = 15f
            setTextColor(Color.WHITE)
            background = rounded(ACCENT, dp(12))
            minHeight = dp(50)
            setOnClickListener { onClick() }
        }

    private fun rounded(color: Int, radius: Int) = GradientDrawable().apply {
        setColor(color)
        cornerRadius = radius.toFloat()
    }

    private fun roundedField() = GradientDrawable().apply {
        setColor(SURFACE_ALT)
        cornerRadius = dp(12).toFloat()
        setStroke(dp(1), Color.rgb(54, 63, 78))
    }

    private fun sectionParams() = LinearLayout.LayoutParams(
        LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
    ).apply { topMargin = dp(20) }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    companion object {
        private const val REQUEST_OVERLAY = 410
        private const val BACKGROUND = 0xFF0C0F16.toInt()
        private const val SURFACE = 0xFF171C26.toInt()
        private const val SURFACE_ALT = 0xFF202735.toInt()
        private const val TEXT = 0xFFF4F6FA.toInt()
        private const val MUTED = 0xFFA8B1C2.toInt()
        private const val ACCENT = 0xFF526DFF.toInt()
    }
}
