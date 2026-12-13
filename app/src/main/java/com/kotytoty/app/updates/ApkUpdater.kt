package com.kotytoty.app.updates

import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

/** ينزّل ملف الـAPK الجديد ويفتح مثبّت الحزمة. التثبيت نفسه بيتم بموافقة المستخدم. */
object ApkUpdater {

    fun download(context: Context, info: UpdateInfo, onProgress: (Int) -> Unit): File {
        val base = context.getExternalFilesDir(null) ?: context.filesDir
        val dir = File(base, "updates").apply { mkdirs() }
        dir.listFiles()?.forEach { if (it.name.endsWith(".apk")) it.delete() }

        val target = File(dir, "koty-toty-${info.versionName}.apk")
        val connection = URL(info.apkUrl).openConnection() as HttpURLConnection
        try {
            connection.connectTimeout = 15_000
            connection.readTimeout = 30_000
            connection.setRequestProperty("User-Agent", "KotyToty-Android")
            connection.instanceFollowRedirects = true
            if (connection.responseCode !in 200..299) error("HTTP ${connection.responseCode}")

            val total = connection.contentLengthLong
            var copied = 0L
            connection.inputStream.use { input ->
                target.outputStream().use { output ->
                    val buffer = ByteArray(64 * 1024)
                    while (true) {
                        val read = input.read(buffer)
                        if (read <= 0) break
                        output.write(buffer, 0, read)
                        copied += read
                        if (total > 0) {
                            onProgress(((copied * 100) / total).toInt().coerceIn(0, 100))
                        }
                    }
                }
            }
            if (target.length() == 0L) error("empty file")
            onProgress(100)
            return target
        } catch (error: Throwable) {
            target.delete()
            throw error
        } finally {
            connection.disconnect()
        }
    }

    /** يفتح مثبّت أندرويد على الملف. المستخدم بيدوس «تحديث» جواه. */
    fun install(context: Context, file: File) {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.updates", file)
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }

    /** أندرويد ٨ وأعلى: المستخدم لازم يسمح للتطبيق بتثبيت تطبيقات. */
    fun needsInstallPermission(context: Context): Boolean =
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
            !context.packageManager.canRequestPackageInstalls()

    fun openInstallPermissionSettings(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val intent = Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES).apply {
            data = android.net.Uri.parse("package:${context.packageName}")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }
}
