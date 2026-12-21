package com.vela.janela

import android.app.Activity
import android.app.AlertDialog
import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ResolveInfo
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import java.util.Locale

private data class LaunchableApp(
    val packageName: String,
    val label: String,
    val icon: android.graphics.drawable.Drawable
)

class MainActivity : Activity() {
    private val logTag = "Vela"
    private val backgroundColor = Color.rgb(11, 16, 32)
    private val cardColor = Color.rgb(20, 28, 46)
    private val mutedColor = Color.rgb(158, 169, 190)
    private val accentColor = Color.rgb(167, 139, 250)
    private val apps = mutableListOf<LaunchableApp>()
    private lateinit var appsGrid: LinearLayout
    private lateinit var resultLabel: TextView
    private lateinit var searchField: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = backgroundColor
        window.navigationBarColor = backgroundColor
        loadApps()
        buildScreen()
    }

    private fun buildScreen() {
        val screen = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(backgroundColor)
        }

        val scrollView = ScrollView(this).apply {
            isFillViewport = true
            clipToPadding = false
            setPadding(0, 0, 0, dp(18))
        }
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(22), dp(18), dp(22), 0)
        }

        content.addView(buildHeader())
        content.addView(space(30))
        content.addView(label(getString(R.string.eyebrow), 11, accentColor, true))
        content.addView(space(10))
        content.addView(label(getString(R.string.headline), 34, Color.WHITE, true))
        content.addView(space(10))
        content.addView(
            label(
                getString(R.string.intro),
                15,
                mutedColor
            )
        )
        content.addView(space(24))
        content.addView(buildInfoCard())
        content.addView(space(28))
        content.addView(buildAppsHeading())
        content.addView(space(14))
        content.addView(buildSearchField())
        content.addView(space(16))
        content.addView(buildAppsGrid())

        scrollView.addView(content)
        screen.addView(
            scrollView,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        )
        screen.addView(buildBottomBar())
        setContentView(screen)
    }

    private fun buildHeader(): View {
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        val logo = TextView(this).apply {
            text = getString(R.string.brand_initial)
            textSize = 21f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            typeface = Typeface.DEFAULT_BOLD
            background = rounded(accentColor, 15)
        }
        header.addView(logo, LinearLayout.LayoutParams(dp(42), dp(42)))

        val brand = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(11), 0, 0, 0)
        }
        brand.addView(label(getString(R.string.app_name).lowercase(Locale.getDefault()), 20, Color.WHITE, true))
        brand.addView(label(getString(R.string.brand_tagline), 9, mutedColor, true))
        header.addView(brand, LinearLayout.LayoutParams(0, -2, 1f))

        val refresh = TextView(this).apply {
            text = "↻"
            textSize = 25f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            contentDescription = getString(R.string.refresh_apps)
            background = rounded(cardColor, 15)
            setOnClickListener {
                loadApps()
                renderApps(searchField.text.toString())
                Toast.makeText(this@MainActivity, R.string.list_updated, Toast.LENGTH_SHORT).show()
            }
        }
        header.addView(refresh, LinearLayout.LayoutParams(dp(44), dp(44)))
        return header
    }

    private fun buildInfoCard(): View {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(18), dp(18), dp(17))
            background = gradientCard()
        }

        val badge = TextView(this).apply {
            text = getString(R.string.windows_badge)
            textSize = 10f
            letterSpacing = 0.08f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.rgb(221, 210, 255))
            setPadding(dp(10), dp(6), dp(10), dp(6))
            background = rounded(Color.argb(35, 255, 255, 255), 20)
        }
        card.addView(badge, wrapContent())
        card.addView(space(14))
        card.addView(label(getString(R.string.info_title), 19, Color.WHITE, true))
        card.addView(space(6))
        card.addView(
            label(
                getString(R.string.info_description),
                13,
                Color.rgb(224, 222, 243)
            )
        )
        card.addView(space(14))
        val learnMore = TextView(this).apply {
            text = getString(R.string.how_it_works)
            textSize = 13f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
            setPadding(0, dp(4), 0, dp(4))
            setOnClickListener { showWindowSupportInfo() }
        }
        card.addView(learnMore, wrapContent())
        return card
    }

    private fun buildAppsHeading(): View {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val title = label(getString(R.string.apps_heading), 19, Color.WHITE, true)
        row.addView(title, LinearLayout.LayoutParams(0, -2, 1f))
        resultLabel = label("", 12, mutedColor)
        row.addView(resultLabel)
        return row
    }

    private fun buildSearchField(): View {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(14), 0, dp(14), 0)
            background = rounded(cardColor, 16)
        }
        row.addView(
            label("⌕", 24, mutedColor),
            LinearLayout.LayoutParams(dp(30), dp(48))
        )
        searchField = EditText(this).apply {
            hint = getString(R.string.search_apps)
            textSize = 14f
            setTextColor(Color.WHITE)
            setHintTextColor(mutedColor)
            setSingleLine(true)
            background = null
            importantForAutofill = View.IMPORTANT_FOR_AUTOFILL_NO
            addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                    renderApps(s?.toString().orEmpty())
                }
                override fun afterTextChanged(s: Editable?) = Unit
            })
        }
        row.addView(
            searchField,
            LinearLayout.LayoutParams(0, dp(50), 1f)
        )
        return row
    }

    private fun buildAppsGrid(): View {
        appsGrid = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        renderApps("")
        return appsGrid
    }

    private fun buildBottomBar(): View {
        val bar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(dp(12), dp(10), dp(12), dp(10))
            background = rounded(Color.rgb(16, 22, 38), 0)
        }
        val appsTab = bottomTab(getString(R.string.apps_icon), getString(R.string.apps_tab), true)
        bar.addView(appsTab, LinearLayout.LayoutParams(0, dp(54), 1f))
        val aboutTab = bottomTab(getString(R.string.about_icon), getString(R.string.about_tab), false).apply {
            setOnClickListener { showWindowSupportInfo() }
        }
        bar.addView(aboutTab, LinearLayout.LayoutParams(0, dp(54), 1f))
        return bar
    }

    private fun bottomTab(icon: String, title: String, selected: Boolean): View {
        val tab = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            isClickable = true
            isFocusable = true
        }
        tab.addView(label(icon, 19, if (selected) accentColor else mutedColor, true))
        tab.addView(space(2))
        tab.addView(label(title, 11, if (selected) Color.WHITE else mutedColor, selected))
        return tab
    }

    private fun renderApps(query: String) {
        if (!::appsGrid.isInitialized) return
        appsGrid.removeAllViews()
        val normalizedQuery = query.trim().lowercase(Locale.getDefault())
        val filteredApps = apps.filter {
            it.label.lowercase(Locale.getDefault()).contains(normalizedQuery)
        }
        resultLabel.text = resources.getQuantityString(
            R.plurals.app_count,
            filteredApps.size,
            filteredApps.size
        )

        if (filteredApps.isEmpty()) {
            val empty = TextView(this).apply {
                text = if (apps.isEmpty()) {
                    getString(R.string.no_apps_installed)
                } else {
                    getString(R.string.no_apps_match)
                }
                textSize = 14f
                setTextColor(mutedColor)
                gravity = Gravity.CENTER
                setPadding(dp(18), dp(28), dp(18), dp(28))
                background = rounded(cardColor, 18)
            }
            appsGrid.addView(empty)
            return
        }

        filteredApps.chunked(2).forEach { rowApps ->
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
            }
            rowApps.forEachIndexed { index, app ->
                val card = buildAppCard(app)
                val params = LinearLayout.LayoutParams(0, dp(112), 1f)
                if (index == 0) params.marginEnd = dp(10)
                row.addView(card, params)
            }
            if (rowApps.size == 1) {
                row.addView(View(this), LinearLayout.LayoutParams(0, dp(112), 1f))
            }
            appsGrid.addView(row)
            appsGrid.addView(space(10))
        }
    }

    private fun buildAppCard(app: LaunchableApp): View {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(10), dp(12), dp(10), dp(10))
            background = rounded(cardColor, 18)
            isClickable = true
            isFocusable = true
            contentDescription = getString(R.string.open_app_description, app.label)
            setOnClickListener { launchApp(app) }
        }
        val icon = ImageView(this).apply {
            setImageDrawable(app.icon)
            contentDescription = null
        }
        card.addView(icon, LinearLayout.LayoutParams(dp(42), dp(42)))
        card.addView(space(7))
        val appName = label(app.label, 12, Color.WHITE, true).apply {
            gravity = Gravity.CENTER
            maxLines = 1
            ellipsize = android.text.TextUtils.TruncateAt.END
        }
        card.addView(
            appName,
            LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, -2)
        )
        return card
    }

    private fun loadApps() {
        val launcherIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        apps.clear()
        packageManager.queryIntentActivities(launcherIntent, 0)
            .asSequence()
            .mapNotNull(::toLaunchableApp)
            .filter { it.packageName != packageName }
            .distinctBy { it.packageName }
            .sortedBy { it.label.lowercase(Locale.getDefault()) }
            .forEach { apps.add(it) }
    }

    private fun toLaunchableApp(resolveInfo: ResolveInfo): LaunchableApp? {
        val activityInfo = resolveInfo.activityInfo ?: return null
        val packageName = activityInfo.packageName ?: return null
        return try {
            LaunchableApp(
                packageName = packageName,
                label = resolveInfo.loadLabel(packageManager)?.toString() ?: packageName,
                icon = resolveInfo.loadIcon(packageManager)
            )
        } catch (_: PackageManager.NameNotFoundException) {
            Log.w(logTag, "An app disappeared while the launcher list was loading: $packageName")
            null
        }
    }

    private fun launchApp(app: LaunchableApp) {
        val launchIntent = packageManager.getLaunchIntentForPackage(app.packageName)
        if (launchIntent == null) {
            Toast.makeText(this, getString(R.string.cannot_open_app, app.label), Toast.LENGTH_SHORT).show()
            return
        }
        try {
            startActivity(launchIntent)
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(this, R.string.app_unavailable, Toast.LENGTH_SHORT).show()
        } catch (_: SecurityException) {
            Toast.makeText(this, R.string.android_blocked_app, Toast.LENGTH_SHORT).show()
        }
    }

    private fun showWindowSupportInfo() {
        AlertDialog.Builder(this)
            .setTitle(R.string.window_support_title)
            .setMessage(
                R.string.window_support_message
            )
            .setPositiveButton(R.string.got_it, null)
            .show()
    }

    private fun label(
        text: String,
        sizeSp: Int,
        color: Int,
        bold: Boolean = false
    ): TextView = TextView(this).apply {
        this.text = text
        textSize = sizeSp.toFloat()
        setTextColor(color)
        if (bold) typeface = Typeface.DEFAULT_BOLD
    }

    private fun space(heightDp: Int): View = View(this).apply {
        layoutParams = LinearLayout.LayoutParams(1, dp(heightDp))
    }

    private fun wrapContent() =
        LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT)

    private fun rounded(color: Int, radiusDp: Int): GradientDrawable =
        GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(radiusDp).toFloat()
        }

    private fun gradientCard(): GradientDrawable =
        GradientDrawable(
            GradientDrawable.Orientation.TL_BR,
            intArrayOf(Color.rgb(89, 62, 163), Color.rgb(47, 42, 100), Color.rgb(25, 38, 67))
        ).apply {
            cornerRadius = dp(22).toFloat()
        }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density + 0.5f).toInt()
}
