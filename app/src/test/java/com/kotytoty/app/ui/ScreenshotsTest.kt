package com.kotytoty.app.ui

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.kotytoty.app.AppViewModel
import org.junit.Before
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.io.FileOutputStream

/**
 * يرسم الشاشات بعرض ٣٦٠ بكسل ويحفظ صورًا لها في مجلد ui-check للتأكد من الشكل
 * (بديل عن الإيموليتور في بيئة البناء).
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33], qualifiers = "w360dp-h740dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class ScreenshotsTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    private lateinit var viewModel: AppViewModel

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        context.getSharedPreferences("kotytoty_prefs", Context.MODE_PRIVATE).edit().clear().commit()
        viewModel = AppViewModel(ApplicationProvider.getApplicationContext())
    }

    @Test
    fun captureScreens() {
        composeRule.runOnUiThread {
            composeRule.activity.setContent { KotyTotyRoot(viewModel) }
        }
        composeRule.waitForIdle()

        repeat(37) { viewModel.add(com.kotytoty.app.data.DhikrRepository.byId("salawat")!!, 1) }
        repeat(100) { viewModel.add(com.kotytoty.app.data.DhikrRepository.byId("subhanallah")!!, 1) }
        repeat(20) { viewModel.add(com.kotytoty.app.data.DhikrRepository.byId("m_asbahna")!!, 1) }
        composeRule.waitForIdle()
        save("home")

        composeRule.onNodeWithText("أذكار المساء").performClick()
        composeRule.waitForIdle()
        save("section_morning")

        composeRule.onNodeWithText("السلسلة").performClick()
        composeRule.waitForIdle()
        save("streak")

        composeRule.onNodeWithText("الإعدادات").performClick()
        composeRule.waitForIdle()
        save("settings")
    }

    @Test
    @Config(qualifiers = "w360dp-h740dp-night-xhdpi")
    fun captureDarkHome() {
        composeRule.runOnUiThread {
            composeRule.activity.setContent { KotyTotyRoot(viewModel) }
        }
        repeat(45) { viewModel.add(com.kotytoty.app.data.DhikrRepository.byId("salawat")!!, 1) }
        composeRule.waitForIdle()
        save("home_dark")
    }

    @Test
    fun printTodayDates() {
        println("HIJRI=" + Dates.hijri())
        println("GREGORIAN=" + Dates.gregorian())
        assertTrue(Dates.hijri().endsWith("هـ"))
    }

    private fun save(name: String) {
        composeRule.runOnUiThread {
            val view = composeRule.activity.window.decorView
            if (view.width == 0 || view.height == 0) {
                println("skip $name: view not laid out")
                return@runOnUiThread
            }
            val bitmap = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
            view.draw(Canvas(bitmap))
            val dir = File("ui-check").apply { mkdirs() }
            val file = File(dir, "$name.png")
            FileOutputStream(file).use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
            println("saved ${file.absolutePath} ${bitmap.width}x${bitmap.height}")
        }
    }
}
