package com.sensitivitychanger.app

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.text.Editable
import android.text.TextWatcher
import android.view.ViewGroup
import android.view.Gravity
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    private val preferences by lazy { getSharedPreferences(OverlayService.PREFERENCES, MODE_PRIVATE) }
    private lateinit var permissionStatus: TextView
    private lateinit var sensitivityInput: EditText
    private lateinit var preview: SensitivityPreviewView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(11, 12, 16)
        window.navigationBarColor = Color.rgb(11, 12, 16)
        render()
    }

    override fun onResume() {
        super.onResume()
        if (::permissionStatus.isInitialized) updatePermissionStatus()
    }

    private fun render() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(22), dp(24), dp(22), dp(28))
            setBackgroundColor(Color.rgb(11, 12, 16))
        }
        val scroll = ScrollView(this).apply {
            isFillViewport = true
            addView(root)
        }

        root.addView(label("SENSITIVITY CHANGER", 12, MUTED, true), margin(bottom = 12))
        root.addView(label("Seu ajuste.\nDo seu jeito.", 32, WHITE, true), margin(bottom = 10))
        root.addView(
            label("Configure um valor e acesse o painel flutuante enquanto usa outros apps.", 15, SOFT_WHITE),
            margin(bottom = 24)
        )

        val permissionCard = card()
        permissionCard.addView(label("Permissão de sobreposição", 17, WHITE, true), margin(bottom = 6))
        permissionStatus = label("", 13, MUTED)
        permissionCard.addView(permissionStatus, margin(bottom = 14))
        permissionCard.addView(actionButton("Conceder permissão", primary = false) {
            if (!Settings.canDrawOverlays(this)) {
                val intent = Intent(
                    Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:$packageName")
                )
                startActivity(intent)
            } else {
                Toast.makeText(this, "Permissão já concedida.", Toast.LENGTH_SHORT).show()
            }
        })
        root.addView(permissionCard, margin(bottom = 16))

        val sensitivityCard = card()
        sensitivityCard.addView(label("Sensibilidade", 17, WHITE, true), margin(bottom = 6))
        sensitivityCard.addView(
            label("Digite o valor desejado. O campo não possui limite configurado.", 13, MUTED),
            margin(bottom = 12)
        )
        sensitivityInput = EditText(this).apply {
            setSingleLine(true)
            hint = "Ex.: 120"
            setHintTextColor(MUTED)
            setTextColor(WHITE)
            textSize = 17f
            inputType = android.text.InputType.TYPE_CLASS_NUMBER or
                android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL or
                android.text.InputType.TYPE_NUMBER_FLAG_SIGNED
            setPadding(dp(14), dp(12), dp(14), dp(12))
            background = rounded(Color.rgb(25, 27, 35), dp(12))
            setText(preferences.getString(OverlayService.VALUE_KEY, "").orEmpty())
            addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                    preferences.edit().putString(OverlayService.VALUE_KEY, s?.toString().orEmpty()).apply()
                    if (::preview.isInitialized) preview.invalidate()
                }
                override fun afterTextChanged(s: Editable?) = Unit
            })
        }
        sensitivityCard.addView(sensitivityInput, margin(bottom = 14))
        sensitivityCard.addView(label("Prévia interativa", 15, WHITE, true), margin(bottom = 5))
        sensitivityCard.addView(
            label("Arraste para testar a resposta. 100 corresponde a 1× nesta prévia.", 13, MUTED),
            margin(bottom = 10)
        )
        preview = SensitivityPreviewView(this, ::previewScale).apply {
            contentDescription = "Área interativa para testar a resposta da sensibilidade"
        }
        sensitivityCard.addView(
            preview,
            LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(190)).apply {
                bottomMargin = dp(14)
            }
        )
        sensitivityCard.addView(actionButton("Ativar painel flutuante", primary = true, onClick = ::startOverlay))
        root.addView(sensitivityCard, margin(bottom = 16))

        val note = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(14), dp(16), dp(14))
            background = rounded(Color.rgb(30, 27, 44), dp(14))
        }
        note.addView(label("Importante", 14, LAVENDER, true), margin(bottom = 5))
        note.addView(
            label(
                "O Android não permite que um app altere a sensibilidade da câmera ou de jogos de terceiros. " +
                    "O valor controla a prévia interativa deste app; o painel flutuante não modifica outros apps.",
                13,
                SOFT_WHITE
            )
        )
        root.addView(note)

        setContentView(scroll)
        updatePermissionStatus()
    }

    private fun previewScale(): Float {
        val value = sensitivityInput.text.toString().toDoubleOrNull() ?: return 1f
        if (value.isNaN()) return 1f
        return (value / 100.0).coerceIn(0.05, 20.0).toFloat()
    }

    private fun startOverlay() {
        if (!Settings.canDrawOverlays(this)) {
            Toast.makeText(this, "Conceda a permissão de sobreposição primeiro.", Toast.LENGTH_LONG).show()
            return
        }
        val manager = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        manager.hideSoftInputFromWindow(sensitivityInput.windowToken, 0)
        val intent = Intent(this, OverlayService::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) startForegroundService(intent) else startService(intent)
        finish()
    }

    private fun updatePermissionStatus() {
        val granted = Settings.canDrawOverlays(this)
        permissionStatus.text = if (granted) "Concedida — o botão flutuante pode ser exibido." else
            "Necessária para mostrar o painel sobre outros apps."
        permissionStatus.setTextColor(if (granted) GREEN else MUTED)
    }

    private fun card() = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(17), dp(17), dp(17), dp(17))
        background = rounded(CARD, dp(16))
    }

    private fun label(text: String, size: Int, color: Int, bold: Boolean = false) =
        TextView(this).apply {
            this.text = text
            textSize = size.toFloat()
            setTextColor(color)
            if (bold) setTypeface(typeface, Typeface.BOLD)
            gravity = Gravity.START
            setLineSpacing(dp(3).toFloat(), 1f)
        }

    private fun actionButton(text: String, primary: Boolean, onClick: () -> Unit) =
        Button(this).apply {
            this.text = text
            isAllCaps = false
            textSize = 15f
            setTextColor(if (primary) Color.rgb(19, 16, 29) else WHITE)
            setTypeface(typeface, Typeface.BOLD)
            background = rounded(if (primary) LAVENDER else Color.rgb(46, 49, 61), dp(12))
            minHeight = dp(50)
            setPadding(dp(12), 0, dp(12), 0)
            setOnClickListener { onClick() }
        }

    private fun margin(bottom: Int = 0): LinearLayout.LayoutParams =
        LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
            bottomMargin = dp(bottom)
        }

    private fun rounded(color: Int, radius: Int) = GradientDrawable().apply {
        setColor(color)
        cornerRadius = radius.toFloat()
    }

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()

    companion object {
        private const val WHITE = Color.WHITE
        private const val SOFT_WHITE = 0xFFE3E5EC.toInt()
        private const val MUTED = 0xFF9A9DAB.toInt()
        private const val CARD = 0xFF171920.toInt()
        private const val LAVENDER = 0xFFB9A2FF.toInt()
        private const val GREEN = 0xFF62D6A4.toInt()
    }
}
