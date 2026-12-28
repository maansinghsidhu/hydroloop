package com.northfield.hydroloop

import android.app.Application
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import androidx.test.core.app.ApplicationProvider
import com.northfield.hydroloop.ui.HydroLoopDeckScreen
import com.northfield.hydroloop.ui.HydroLoopViewModel
import com.northfield.hydroloop.ui.theme.HydroLoopTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w412dp-h915dp-xxhdpi")
class HydroLoopUiTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `renders seeded canvas, toggles spacing and dials, adds zone, and toggles pro preview`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val viewModel = HydroLoopViewModel(app)

        composeRule.setContent {
            HydroLoopTheme {
                HydroLoopDeckScreen(
                    viewModel = viewModel,
                    onShareText = { _, _ -> },
                    onShareFile = { _, _, _ -> },
                )
            }
        }

        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("canvas_serpentine_pex").fetchSemanticsNodes().isNotEmpty()
        }

        composeRule.onNodeWithTag("canvas_serpentine_pex").assertIsDisplayed()
        composeRule.onNodeWithTag("btn_spacing_6").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("btn_mode_dials").performClick()
        composeRule.waitForIdle()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("canvas_manifold_dials").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("canvas_manifold_dials").assertIsDisplayed()
        composeRule.onNodeWithTag("btn_mode_grid").performClick()
        composeRule.waitForIdle()

        // Open Add Zone bottom sheet and save a new zone
        composeRule.onNodeWithTag("dock_add_zone").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("input_zone_name").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("input_zone_name").performTextReplacement("Garage Apron")
        composeRule.onNodeWithTag("btn_save_zone").performScrollTo().performClick()
        composeRule.waitForIdle()

        // Open Pro & Sync sheet and enable Pro Preview
        composeRule.onNodeWithTag("btn_open_settings").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("switch_pro_preview").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("switch_pro_preview").performScrollTo().performClick()
    }
}
