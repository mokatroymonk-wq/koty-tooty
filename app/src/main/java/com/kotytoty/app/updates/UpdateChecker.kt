package com.kotytoty.app.updates

import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/**
 * نسخة جديدة متاحة من GitHub Releases.
 * [versionCode] بيجي من ملف version.json لو موجود في الـRelease،
 * وإلا نعتمد على نمرة النسخة اللي في الـtag.
 */
data class UpdateInfo(
    val versionName: String,
    val versionCode: Int? = null,
    val apkUrl: String = "",
    val pageUrl: String? = null,
    val notes: String? = null,
    val versionJsonUrl: String? = null
)

object UpdateChecker {

    /** يقرأ آخر Release من GitHub. بيرجع null لو مفيش شبكة أو مفيش Release. */
    fun fetchLatest(): UpdateInfo? {
        val raw = runCatching { httpGet(UpdateConfig.releasesUrl) }.getOrNull() ?: return null
        val parsed = parseReleaseJson(raw) ?: return null
        val versionJsonUrl = parsed.versionJsonUrl ?: return parsed

        val versionJson = runCatching { httpGet(versionJsonUrl) }.getOrNull() ?: return parsed
        return parseVersionJson(parsed, versionJson) ?: parsed
    }

    /** يقرأ رد GitHub (JSON) ويطلع منه رابط الـAPK. */
    fun parseReleaseJson(json: String): UpdateInfo? {
        val root = runCatching { JSONObject(json) }.getOrNull() ?: return null
        val tag = root.optString("tag_name").trim()

        var apkUrl: String? = null
        var versionJsonUrl: String? = null
        val assets: JSONArray = root.optJSONArray("assets") ?: JSONArray()
        for (index in 0 until assets.length()) {
            val asset = assets.optJSONObject(index) ?: continue
            val name = asset.optString("name").lowercase()
            val url = asset.optString("browser_download_url").ifBlank {
                asset.optString("url")
            }
            if (url.isBlank()) continue
            when {
                name.endsWith(".apk") && apkUrl == null -> apkUrl = url
                name == "version.json" -> versionJsonUrl = url
            }
        }
        if (apkUrl == null) return null

        return UpdateInfo(
            versionName = versionNameFromTag(tag),
            versionCode = null,
            apkUrl = apkUrl,
            pageUrl = root.optString("html_url").ifBlank { null },
            notes = root.optString("body").ifBlank { null },
            versionJsonUrl = versionJsonUrl
        )
    }

    /** يقرأ version.json اللي جوه الـRelease: {"versionCode": 2, "versionName": "1.1"}. */
    fun parseVersionJson(info: UpdateInfo, json: String): UpdateInfo? {
        val root = runCatching { JSONObject(json) }.getOrNull() ?: return null
        val code = root.optInt("versionCode", 0).takeIf { it > 0 } ?: return null
        val name = root.optString("versionName").trim()
        return info.copy(
            versionCode = code,
            versionName = name.ifBlank { info.versionName }
        )
    }

    /** "v1.1" أو "1.1" أو "release-1.1" ← "1.1". */
    fun versionNameFromTag(tag: String): String {
        val cleaned = tag.trim().removePrefix("v").removePrefix("V")
        val match = Regex("""\d+(\.\d+)*""").find(cleaned)
        return match?.value ?: cleaned
    }

    /** هل النسخة اللي على GitHub أحدث من النسخة المسطّبة؟ */
    fun isNewer(
        remoteCode: Int?,
        remoteName: String,
        currentCode: Int,
        currentName: String
    ): Boolean {
        if (remoteCode != null) return remoteCode > currentCode
        return compareVersionNames(remoteName, currentName) > 0
    }

    /** مقارنة أرقام النسخ جزء جزء: "1.10" أحدث من "1.9". */
    fun compareVersionNames(a: String, b: String): Int {
        val left = versionParts(a)
        val right = versionParts(b)
        val size = maxOf(left.size, right.size)
        for (index in 0 until size) {
            val x = left.getOrElse(index) { 0 }
            val y = right.getOrElse(index) { 0 }
            if (x != y) return x.compareTo(y)
        }
        return 0
    }

    /** هل نفحص الآن؟ الفحص التلقائي مرة كل ٢٤ ساعة. */
    fun shouldCheck(lastCheckMillis: Long, nowMillis: Long): Boolean =
        lastCheckMillis <= 0L || nowMillis - lastCheckMillis >= UpdateConfig.CHECK_INTERVAL_MILLIS

    private fun versionParts(value: String): List<Int> =
        versionNameFromTag(value)
            .split('.', '-', '_')
            .map { it.filter(Char::isDigit).toIntOrNull() ?: 0 }

    private fun httpGet(url: String): String {
        val connection = URL(url).openConnection() as HttpURLConnection
        return try {
            connection.connectTimeout = 10_000
            connection.readTimeout = 15_000
            connection.requestMethod = "GET"
            connection.setRequestProperty("Accept", "application/vnd.github+json")
            connection.setRequestProperty("User-Agent", "KotyToty-Android")
            if (connection.responseCode !in 200..299) error("HTTP ${connection.responseCode}")
            connection.inputStream.bufferedReader().use { it.readText() }
        } finally {
            connection.disconnect()
        }
    }
}
