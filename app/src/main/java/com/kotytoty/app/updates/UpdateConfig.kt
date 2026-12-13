package com.kotytoty.app.updates

/**
 * العنوان الوحيد لريبو التحديثات. لو الريبو اتغيّر، عدّل السطر ده بس.
 * GitHub Releases على الريبو ده هو مصدر النسخ الجديدة.
 */
object UpdateConfig {
    const val GITHUB_OWNER = "mokatroymonk-wq"
    const val GITHUB_REPO = "koty-tooty"

    val releasesUrl: String
        get() = "https://api.github.com/repos/$GITHUB_OWNER/$GITHUB_REPO/releases/latest"

    val releasesPageUrl: String
        get() = "https://github.com/$GITHUB_OWNER/$GITHUB_REPO/releases"

    /** المدة بين فحصين تلقائيين: ٢٤ ساعة. */
    const val CHECK_INTERVAL_MILLIS = 24L * 60L * 60L * 1000L
}
