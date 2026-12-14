package com.thebranch.studio

import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.webkit.WebView
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.ComponentActivity
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.Executors
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

class MainActivity : ComponentActivity() {
    private val background = Color.rgb(11, 22, 18)
    private val panel = Color.rgb(20, 36, 29)
    private val accent = Color.rgb(164, 232, 133)
    private val foreground = Color.rgb(238, 245, 239)
    private val muted = Color.rgb(166, 184, 173)
    private val executor = Executors.newSingleThreadExecutor()

    private lateinit var projectName: EditText
    private lateinit var siteTitle: EditText
    private lateinit var siteDescription: EditText
    private lateinit var githubOwner: EditText
    private lateinit var githubRepo: EditText
    private lateinit var githubToken: EditText
    private lateinit var preview: WebView
    private lateinit var publishButton: Button
    private lateinit var status: TextView

    private var exportFiles: Map<String, String> = emptyMap()
    private val exportPicker = registerForActivityResult(
        ActivityResultContracts.CreateDocument("application/zip")
    ) { uri -> uri?.let(::writeExport) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = background
        window.navigationBarColor = background

        val content = column()
        content.setPadding(dp(20), dp(18), dp(20), dp(28))
        content.addView(label("THE BRANCH", accent, 12f, bold = true))
        content.addView(label("Web + app studio", foreground, 30f, bold = true).withTop(6))
        content.addView(
            label(
                "Design a small site, preview it, export source for Android Studio, or publish with GitHub Pages.",
                muted,
                15f
            ).withTop(8)
        )

        content.addView(sectionTitle("01  Your project"))
        projectName = input("Project name", "My Branch Project")
        siteTitle = input("Website title", "A place to grow")
        siteDescription = input("Website copy", "Share what you're building with the world.")
        siteDescription.minLines = 3
        siteDescription.gravity = Gravity.TOP
        content.addView(projectName)
        content.addView(siteTitle.withTop(10))
        content.addView(siteDescription.withTop(10))
        content.addView(actionButton("Preview website") { renderPreview() }.withTop(12))

        content.addView(sectionTitle("02  Live preview"))
        preview = WebView(this).apply {
            setBackgroundColor(Color.WHITE)
            settings.javaScriptEnabled = false
            settings.domStorageEnabled = false
        }
        content.addView(preview, LinearLayout.LayoutParams(-1, dp(290)).apply {
            topMargin = dp(12)
        })
        renderPreview()

        content.addView(sectionTitle("03  Export source"))
        content.addView(
            label(
                "Save a ZIP to your device. The website ZIP contains a ready-to-host index.html; the Android ZIP is a starter Gradle project you can open in Android Studio.",
                muted,
                14f
            ).withTop(8)
        )
        content.addView(actionButton("Export website ZIP") {
            prepareExport(websiteFiles())
            exportPicker.launch("${fileName(siteTitle.text.toString()).ifBlank { "branch-site" }}-website.zip")
        }.withTop(12))
        content.addView(actionButton("Export Android Studio project") {
            prepareExport(androidProjectFiles())
            exportPicker.launch("${fileName(projectName.text.toString()).ifBlank { "branch-app" }}-android.zip")
        }.withTop(10))

        content.addView(sectionTitle("04  Publish with GitHub Pages"))
        content.addView(
            label(
                "Use a public GitHub repository and a fine-grained token with Contents and Pages write access. The token stays in memory and is never saved.",
                muted,
                14f
            ).withTop(8)
        )
        githubOwner = input("GitHub account or organization", "")
        githubRepo = input("Existing repository name", "")
        githubToken = input("GitHub token", "", password = true)
        content.addView(githubOwner.withTop(12))
        content.addView(githubRepo.withTop(10))
        content.addView(githubToken.withTop(10))
        publishButton = actionButton("Publish website") { publishWebsite() }
        content.addView(publishButton.withTop(12))
        status = label("", muted, 13f).withTop(10)
        content.addView(status)

        val scroll = ScrollView(this).apply {
            setBackgroundColor(background)
            isFillViewport = true
            addView(content)
        }
        setContentView(scroll)
    }

    override fun onDestroy() {
        executor.shutdownNow()
        preview.destroy()
        super.onDestroy()
    }

    private fun renderPreview() {
        preview.loadDataWithBaseURL(
            null,
            websiteHtml(),
            "text/html",
            "UTF-8",
            null
        )
    }

    private fun websiteHtml(): String {
        val title = escapeHtml(siteTitle.text.toString().ifBlank { "A place to grow" })
        val plainDescription =
            siteDescription.text.toString().ifBlank { "Share what you're building with the world." }
        val description = escapeHtml(plainDescription).replace("\n", "<br>")
        val metaDescription = escapeHtml(plainDescription.replace("\n", " "))
        return """
            <!doctype html>
            <html lang="en">
            <head>
              <meta charset="utf-8">
              <meta name="viewport" content="width=device-width, initial-scale=1">
              <meta name="description" content="$metaDescription">
              <title>$title</title>
              <style>
                * { box-sizing: border-box; }
                body { margin: 0; min-height: 100vh; display: grid; place-items: center;
                  padding: 32px 20px; color: #17231c; background: #f3f6ef;
                  font: 16px/1.6 system-ui, sans-serif; }
                main { width: min(100%, 720px); padding: clamp(28px, 8vw, 72px);
                  border-radius: 24px; background: white; box-shadow: 0 18px 60px #10201518; }
                .mark { color: #367144; font-size: 13px; font-weight: 750;
                  letter-spacing: .14em; text-transform: uppercase; }
                h1 { margin: 22px 0 14px; font-size: clamp(36px, 8vw, 64px);
                  line-height: 1.06; letter-spacing: -.045em; }
                p { color: #536257; font-size: 18px; }
              </style>
            </head>
            <body><main><div class="mark">Made with The Branch</div><h1>$title</h1>
              <p>$description</p></main></body>
            </html>
        """.trimIndent()
    }

    private fun websiteFiles(): Map<String, String> = mapOf(
        "index.html" to websiteHtml(),
        "README.md" to """
            # ${siteTitle.text.toString().ifBlank { "My website" }}

            Static website generated with The Branch. Publish `index.html` using any static host,
            or use GitHub Pages from The Branch.
        """.trimIndent()
    )

    private fun androidProjectFiles(): Map<String, String> {
        val safeName = fileName(projectName.text.toString()).ifBlank { "branch-app" }
        val packageSuffix = safeName.replace('-', '_').let {
            if (it.first().isDigit()) "app_$it" else it
        }
        val packageName = "com.example.$packageSuffix"
        val appTitle = kotlinString(siteTitle.text.toString().ifBlank { "A place to grow" })
        val appCopy = kotlinString(
            siteDescription.text.toString().ifBlank { "Share what you're building with the world." }
        )
        val mainActivity = """
            package $packageName

            import android.app.Activity
            import android.graphics.Color
            import android.os.Bundle
            import android.view.Gravity
            import android.widget.LinearLayout
            import android.widget.TextView

            class MainActivity : Activity() {
                override fun onCreate(savedInstanceState: Bundle?) {
                    super.onCreate(savedInstanceState)
                    val root = LinearLayout(this).apply {
                        orientation = LinearLayout.VERTICAL
                        gravity = Gravity.CENTER
                        setPadding(32, 32, 32, 32)
                        setBackgroundColor(Color.rgb(243, 246, 239))
                    }
                    root.addView(TextView(this).apply {
                        text = "$appTitle"
                        textSize = 32f
                        setTextColor(Color.rgb(23, 35, 28))
                    })
                    root.addView(TextView(this).apply {
                        text = "$appCopy"
                        textSize = 18f
                        setTextColor(Color.rgb(83, 98, 87))
                        setPadding(0, 20, 0, 0)
                    })
                    setContentView(root)
                }
            }
        """.trimIndent()
        return mapOf(
            "settings.gradle.kts" to """
                pluginManagement {
                    repositories { google(); mavenCentral(); gradlePluginPortal() }
                }
                dependencyResolutionManagement {
                    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
                    repositories { google(); mavenCentral() }
                }
                rootProject.name = "${kotlinString(safeName)}"
                include(":app")
            """.trimIndent(),
            "build.gradle.kts" to """
                plugins {
                    id("com.android.application") version "8.6.1" apply false
                }
            """.trimIndent(),
            "gradle.properties" to "android.useAndroidX=true\norg.gradle.jvmargs=-Xmx2048m\n",
            "app/build.gradle.kts" to """
                plugins { id("com.android.application") }
                android {
                    namespace = "$packageName"
                    compileSdk = 35
                    defaultConfig {
                        applicationId = "$packageName"
                        minSdk = 23
                        targetSdk = 35
                        versionCode = 1
                        versionName = "1.0"
                    }
                }
            """.trimIndent(),
            "app/src/main/AndroidManifest.xml" to """
                <manifest xmlns:android="http://schemas.android.com/apk/res/android">
                    <application android:theme="@android:style/Theme.Material.Light.NoActionBar"
                        android:label="${escapeXml(siteTitle.text.toString().ifBlank { "A place to grow" })}">
                        <activity android:name=".MainActivity" android:exported="true">
                            <intent-filter>
                                <action android:name="android.intent.action.MAIN" />
                                <category android:name="android.intent.category.LAUNCHER" />
                            </intent-filter>
                        </activity>
                    </application>
                </manifest>
            """.trimIndent(),
            "app/src/main/java/${packageName.replace('.', '/')}/MainActivity.kt" to mainActivity,
            "README.md" to """
                # ${projectName.text.toString().ifBlank { "My Branch Project" }}

                Open this folder in Android Studio and sync the Gradle project to build the starter app.
                Update the generated `MainActivity.kt` to continue building.
            """.trimIndent()
        )
    }

    private fun publishWebsite() {
        val owner = githubOwner.text.toString().trim()
        val repo = githubRepo.text.toString().trim()
        val token = githubToken.text.toString().trim()
        if (owner.isBlank() || repo.isBlank() || token.isBlank()) {
            status.text = "Enter the repository owner, repository name, and token."
            return
        }
        if (!owner.matches(Regex("[A-Za-z0-9-]+")) ||
            !repo.matches(Regex("[A-Za-z0-9_.-]+"))
        ) {
            status.text = "Check the GitHub owner and repository name."
            return
        }
        publishButton.isEnabled = false
        status.text = "Publishing…"
        val html = websiteHtml()
        executor.execute {
            try {
                val url = publishToGitHubPages(owner, repo, token, html)
                runOnUiThread {
                    status.text = "Uploaded. GitHub Pages can take a few minutes to become available: $url"
                    publishButton.isEnabled = true
                }
            } catch (error: Exception) {
                runOnUiThread {
                    status.text = "Could not publish: ${error.message ?: "Unexpected error"}"
                    publishButton.isEnabled = true
                }
            }
        }
    }

    private fun publishToGitHubPages(owner: String, repo: String, token: String, html: String): String {
        val apiRoot = "https://api.github.com/repos/$owner/$repo"
        val repository = request("$apiRoot", token, "GET")
        val branch = JSONObject(repository).optString("default_branch")
        if (branch.isBlank()) error("The repository has no default branch. Initialize it on GitHub first.")

        val encodedOwner = Uri.encode(owner)
        val encodedRepo = Uri.encode(repo)
        val contentsUrl = "https://api.github.com/repos/$encodedOwner/$encodedRepo/contents/index.html"
        val existing = requestOrNull("$contentsUrl?ref=${Uri.encode(branch)}", token, "GET")
        val body = JSONObject()
            .put("message", "Publish website from The Branch")
            .put("content", android.util.Base64.encodeToString(html.toByteArray(Charsets.UTF_8), android.util.Base64.NO_WRAP))
            .put("branch", branch)
        existing?.let {
            val sha = JSONObject(it).optString("sha")
            if (sha.isNotBlank()) body.put("sha", sha)
        }
        request(contentsUrl, token, "PUT", body.toString())

        val pagesUrl = "$apiRoot/pages"
        val pagesBody = JSONObject().put(
            "source",
            JSONObject().put("branch", branch).put("path", "/")
        )
        val pagesResponse = requestOrNull(pagesUrl, token, "POST", pagesBody.toString())
        if (pagesResponse == null) {
            val currentPages = request(pagesUrl, token, "GET")
            val pageUrl = JSONObject(currentPages).optString("html_url")
            if (pageUrl.isBlank()) error("The website uploaded, but GitHub Pages could not be enabled.")
            return pageUrl
        }
        val pageUrl = JSONObject(pagesResponse).optString("html_url")
        return pageUrl.ifBlank {
            if (repo == "$owner.github.io") "https://$repo/" else "https://$owner.github.io/$repo/"
        }
    }

    private fun request(
        address: String,
        token: String,
        method: String,
        body: String? = null
    ): String = requestOrNull(address, token, method, body)
        ?: error("GitHub returned an empty response for $method.")

    private fun requestOrNull(
        address: String,
        token: String,
        method: String,
        body: String? = null
    ): String? {
        val connection = (URL(address).openConnection() as HttpURLConnection).apply {
            requestMethod = method
            connectTimeout = 15_000
            readTimeout = 30_000
            setRequestProperty("Accept", "application/vnd.github+json")
            setRequestProperty("Authorization", "Bearer $token")
            setRequestProperty("X-GitHub-Api-Version", "2022-11-28")
            setRequestProperty("User-Agent", "The-Branch-Android-App")
            if (body != null) {
                doOutput = true
                setRequestProperty("Content-Type", "application/json; charset=utf-8")
            }
        }
        try {
            if (body != null) {
                connection.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }
            }
            val code = connection.responseCode
            val stream = if (code in 200..299) connection.inputStream else connection.errorStream
            val response = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
            if (code in 200..299) return response
            if (method == "GET" && code == 404) return null
            if (method == "POST" && code == 409) return null
            val message = runCatching { JSONObject(response).optString("message") }
                .getOrNull()
                .orEmpty()
            error("GitHub API error $code${if (message.isBlank()) "" else ": $message"}")
        } finally {
            connection.disconnect()
        }
    }

    private fun prepareExport(files: Map<String, String>) {
        exportFiles = files
    }

    private fun writeExport(uri: Uri) {
        try {
            contentResolver.openOutputStream(uri)?.use { output ->
                ZipOutputStream(output).use { zip ->
                    exportFiles.forEach { (name, contents) ->
                        zip.putNextEntry(ZipEntry(name))
                        zip.write(contents.toByteArray(Charsets.UTF_8))
                        zip.closeEntry()
                    }
                }
            } ?: error("Could not open the selected destination.")
            Toast.makeText(this, "ZIP exported successfully.", Toast.LENGTH_LONG).show()
        } catch (error: Exception) {
            Toast.makeText(this, "Export failed: ${error.message}", Toast.LENGTH_LONG).show()
        }
    }

    private fun input(hintText: String, value: String, password: Boolean = false): EditText =
        EditText(this).apply {
            hint = hintText
            setText(value)
            setTextColor(foreground)
            setHintTextColor(muted)
            textSize = 15f
            setPadding(dp(14), dp(12), dp(14), dp(12))
            inputType = if (password) {
                InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
            } else {
                InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_MULTI_LINE
            }
            background = rounded(panel, 12, Color.rgb(48, 69, 57))
            layoutParams = LinearLayout.LayoutParams(-1, if (hintText == "Website copy") dp(100) else dp(52))
        }

    private fun column() = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setBackgroundColor(background)
    }

    private fun label(text: String, color: Int, size: Float, bold: Boolean = false) =
        TextView(this).apply {
            this.text = text
            setTextColor(color)
            textSize = size
            if (bold) setTypeface(typeface, Typeface.BOLD)
        }

    private fun sectionTitle(text: String): View =
        label(text, accent, 17f, bold = true).withTop(28)

    private fun actionButton(text: String, action: () -> Unit) =
        Button(this).apply {
            this.text = text
            setTextColor(Color.rgb(13, 27, 18))
            textSize = 15f
            isAllCaps = false
            setTypeface(typeface, Typeface.BOLD)
            background = rounded(accent, 14)
            setOnClickListener { action() }
            layoutParams = LinearLayout.LayoutParams(-1, dp(52))
        }

    private fun rounded(color: Int, radiusDp: Int, stroke: Int? = null) =
        GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(radiusDp).toFloat()
            stroke?.let { setStroke(dp(1), it) }
        }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    private fun fileName(value: String): String =
        value.lowercase().trim().replace(Regex("[^a-z0-9]+"), "-").trim('-')

    private fun escapeHtml(value: String): String = value
        .replace("&", "&amp;")
        .replace("<", "&lt;")
        .replace(">", "&gt;")
        .replace("\"", "&quot;")
        .replace("'", "&#39;")

    private fun escapeXml(value: String): String = escapeHtml(value)

    private fun kotlinString(value: String): String = value
        .replace("\\", "\\\\")
        .replace("\"", "\\\"")
        .replace("\$", "\\\$")
        .replace("\n", "\\n")
        .replace("\r", "")

    private fun View.withTop(margin: Int = 0): View {
        val params = (layoutParams as? LinearLayout.LayoutParams)
            ?: LinearLayout.LayoutParams(-1, -2)
        params.width = -1
        params.topMargin = dp(margin)
        layoutParams = params
        return this
    }
}
