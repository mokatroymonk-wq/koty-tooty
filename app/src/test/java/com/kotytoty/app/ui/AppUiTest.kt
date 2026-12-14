package com.kotytoty.app.ui

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.performTouchInput
import androidx.test.core.app.ApplicationProvider
import com.kotytoty.app.AppViewModel
import com.kotytoty.app.data.DhikrCategory
import com.kotytoty.app.data.DhikrRepository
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

    private fun openMorning() {
        composeRule.setContent { KotyTotyRoot(viewModel) }
        composeRule.onNodeWithText("أذكار الصباح").performClick()
        composeRule.waitForIdle()
    }

    /** ينزل بالليستة لحد ما النص يبان. */
    private fun scrollToSubstring(text: String) {
        composeRule.onNode(hasScrollAction())
            .performScrollToNode(hasText(text, substring = true))
        composeRule.waitForIdle()
    }

    @Test
    fun homeShowsTheSectionsGrid() {
        composeRule.setContent { KotyTotyRoot(viewModel) }

        composeRule.onNodeWithText("أذكار الصباح").assertIsDisplayed()
        composeRule.onNodeWithText("أذكار المساء").assertIsDisplayed()
        composeRule.onNodeWithText("اليوم ٠ من ${ArabicNumbers.of(DhikrRepository.totalTarget())}")
            .assertIsDisplayed()

        composeRule.onNode(hasScrollAction())
            .performScrollToNode(hasText("الأذكار اليومية"))
        composeRule.onNodeWithText("الأذكار اليومية").assertExists()
    }

    @Test
    fun sectionShowsOnlyItsOwnDhikrWithTheSource() {
        openMorning()

        scrollToSubstring("أصبحنا وأصبح الملك لله")
        composeRule.onNodeWithText("أصبحنا وأصبح الملك لله", substring = true).assertExists()
        composeRule.onNodeWithText("رواه مسلم", substring = true).assertExists()
        // ذكر من قسم تاني مش موجود هنا.
        assertEquals(
            0,
            composeRule.onAllNodesWithText("أمسينا وأمسى الملك لله", substring = true)
                .fetchSemanticsNodes().size
        )
    }

    @Test
    fun tapAddsOneInsideTheSectionAndLongPressRemovesOne() {
        openMorning()
        scrollToSubstring("أصبحنا وأصبح الملك لله")

        composeRule.onNodeWithText("أصبحنا وأصبح الملك لله", substring = true).performClick()
        composeRule.waitForIdle()
        assertEquals(1, viewModel.sectionToday(DhikrCategory.MORNING))
        assertTrue(viewModel.sectionLastRead(DhikrCategory.MORNING) > 0L)
        composeRule.onNodeWithText("١ / ١").assertExists()

        composeRule.onNodeWithText("أصبحنا وأصبح الملك لله", substring = true)
            .performTouchInput { longClick() }
        composeRule.waitForIdle()
        assertEquals(0, viewModel.sectionToday(DhikrCategory.MORNING))
    }

    @Test
    fun userCanChangeTheTargetFromTheCard() {
        openMorning()

        val first = DhikrRepository.byCategory(DhikrCategory.MORNING).first()
        composeRule.onAllNodesWithText("تعديل العدد")[0]
            .performScrollTo()
            .performClick()
        composeRule.waitForIdle()
        composeRule.onNode(hasSetTextAction()).performTextReplacement("33")
        composeRule.onNodeWithText("احفظ").performClick()
        composeRule.waitForIdle()

        assertEquals(33, viewModel.targetOf(first))
        composeRule.onNodeWithText("٠ / ٣٣").assertExists()
    }

    @Test
    fun backReturnsToTheSectionsGrid() {
        openMorning()

        composeRule.onNodeWithContentDescription("رجوع").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("أذكار المساء").assertIsDisplayed()
    }
}
