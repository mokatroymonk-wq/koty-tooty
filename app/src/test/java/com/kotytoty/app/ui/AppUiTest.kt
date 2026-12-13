package com.kotytoty.app.ui

import android.content.Context
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.assertIsDisplayed
import androidx.test.core.app.ApplicationProvider
import com.kotytoty.app.AppViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class AppUiTest {

    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var viewModel: AppViewModel

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        context.getSharedPreferences("kotytoty_prefs", Context.MODE_PRIVATE).edit().clear().commit()
        viewModel = AppViewModel(ApplicationProvider.getApplicationContext())
    }

    @Test
    fun homeShowsTheFiveDhikrAndTheDailyTotal() {
        composeRule.setContent { KotyTotyRoot(viewModel) }

        composeRule.onNodeWithText("اللهم صلِّ على محمد ﷺ").assertIsDisplayed()
        composeRule.onNodeWithText("سبحان الله").assertIsDisplayed()
        composeRule.onNodeWithText("اليوم ٠ من ٥٠٠").assertIsDisplayed()

        // آخر كارت لازم يظهر لما ننزل بالليستة.
        composeRule.onNode(hasScrollAction()).performScrollToNode(hasText("أستغفر الله العظيم"))
        composeRule.onNodeWithText("أستغفر الله العظيم").assertIsDisplayed()
    }

    @Test
    fun userCanChangeTheTargetFromTheCard() {
        composeRule.setContent { KotyTotyRoot(viewModel) }

        composeRule.onAllNodesWithText("تعديل العدد")[0].performClick()
        composeRule.onNodeWithText("٣٣").performClick()
        composeRule.onNodeWithText("احفظ").performClick()
        composeRule.waitForIdle()

        assertEquals(33, viewModel.targetOf(com.kotytoty.app.data.DhikrRepository.all[0]))
        composeRule.onNodeWithText("٠ / ٣٣").assertIsDisplayed()
        composeRule.onNodeWithText("اليوم ٠ من ٤٣٣").assertIsDisplayed()
    }

    @Test
    fun tapAddsOneAndLongPressRemovesOne() {
        composeRule.setContent { KotyTotyRoot(viewModel) }

        composeRule.onNodeWithText("سبحان الله").performClick()
        composeRule.waitForIdle()
        assertTrue(viewModel.counts["subhanallah"] == 1)
        composeRule.onNodeWithText("١ / ١٠٠").assertIsDisplayed()
        composeRule.onNodeWithText("اليوم ١ من ٥٠٠").assertIsDisplayed()

        composeRule.onNodeWithText("سبحان الله").performTouchInput { longClick() }
        composeRule.waitForIdle()
        assertTrue(viewModel.counts["subhanallah"] == 0)
        composeRule.onNodeWithText("اليوم ٠ من ٥٠٠").assertIsDisplayed()
    }
}
