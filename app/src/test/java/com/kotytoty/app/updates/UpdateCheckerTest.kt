package com.kotytoty.app.updates

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.concurrent.TimeUnit

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class UpdateCheckerTest {

    private val releaseJson = """
        {
          "tag_name": "v1.2",
          "html_url": "https://github.com/mokatroy/koty-tooty/releases/tag/v1.2",
          "body": "تحسينات صغيرة",
          "assets": [
            {
              "name": "koty-toty.apk",
              "browser_download_url": "https://example.com/koty-toty.apk"
            },
            {
              "name": "version.json",
              "browser_download_url": "https://example.com/version.json"
            }
          ]
        }
    """.trimIndent()

    @Test
    fun `release json gives the apk link and the version name`() {
        val info = UpdateChecker.parseReleaseJson(releaseJson)
        assertNotNull(info)
        assertEquals("https://example.com/koty-toty.apk", info!!.apkUrl)
        assertEquals("1.2", info.versionName)
        assertEquals("https://example.com/version.json", info.versionJsonUrl)
        assertNull(info.versionCode)
    }

    @Test
    fun `release without an apk asset is ignored`() {
        val json = """{"tag_name":"v1.2","assets":[{"name":"notes.txt","browser_download_url":"https://example.com/n.txt"}]}"""
        assertNull(UpdateChecker.parseReleaseJson(json))
    }

    @Test
    fun `version json provides the version code`() {
        val info = UpdateChecker.parseReleaseJson(releaseJson)!!
        val merged = UpdateChecker.parseVersionJson(info, """{"versionCode": 5, "versionName": "1.2"}""")
        assertNotNull(merged)
        assertEquals(5, merged!!.versionCode)
        assertEquals("1.2", merged.versionName)
    }

    @Test
    fun `version code comparison decides the update`() {
        assertTrue(UpdateChecker.isNewer(4, "1.2", currentCode = 2, currentName = "1.1"))
        assertFalse(UpdateChecker.isNewer(2, "1.1", currentCode = 2, currentName = "1.1"))
        assertFalse(UpdateChecker.isNewer(1, "1.0", currentCode = 2, currentName = "1.1"))
    }

    @Test
    fun `names are compared when there is no version code`() {
        assertTrue(UpdateChecker.isNewer(null, "1.2", currentCode = 2, currentName = "1.1"))
        assertTrue(UpdateChecker.isNewer(null, "1.10", currentCode = 2, currentName = "1.9"))
        assertFalse(UpdateChecker.isNewer(null, "1.1", currentCode = 2, currentName = "1.1"))
        assertFalse(UpdateChecker.isNewer(null, "1.0", currentCode = 2, currentName = "1.1"))
    }

    @Test
    fun `tag names are cleaned`() {
        assertEquals("1.1", UpdateChecker.versionNameFromTag("v1.1"))
        assertEquals("1.1", UpdateChecker.versionNameFromTag("release-1.1"))
        assertEquals("1.1", UpdateChecker.versionNameFromTag("1.1"))
    }

    @Test
    fun `automatic check runs once every 24 hours`() {
        val now = TimeUnit.DAYS.toMillis(100)
        assertTrue(UpdateChecker.shouldCheck(0L, now))
        assertFalse(UpdateChecker.shouldCheck(now - TimeUnit.HOURS.toMillis(23), now))
        assertTrue(UpdateChecker.shouldCheck(now - TimeUnit.HOURS.toMillis(24), now))
    }
}
