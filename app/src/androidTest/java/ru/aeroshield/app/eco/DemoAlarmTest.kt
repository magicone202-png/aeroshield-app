package ru.aeroshield.app.eco

import android.content.Intent
import androidx.compose.ui.test.*
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DemoAlarmTest {
    @get:Rule val rule = createEmptyComposeRule()

    @Test fun allThreeDemoTypesCanBeAcknowledgedAndCleared() {
        val intent=Intent(ApplicationProvider.getApplicationContext(),EcoActivity::class.java).putExtra("visualDemo",true)
        ActivityScenario.launch<EcoActivity>(intent).use {
            for (kind in listOf("Опасность БПЛА","Аварийный выброс","Учебная тревога")) {
                rule.onNode(hasText(kind) and SemanticsMatcher.expectValue(SemanticsProperties.Role,Role.RadioButton)).performScrollTo().performClick()
                rule.onNodeWithText("Тестовая тревога").performScrollTo().performClick()
                rule.onNodeWithText("УЧЕБНЫЙ СЦЕНАРИЙ · НЕ РЕАЛЬНАЯ ТРЕВОГА").assertExists()
                rule.onNodeWithText("Подтвердить получение").performScrollTo().performClick()
                rule.onNodeWithText("Получение подтверждено").assertExists()
                val dispatcher=rule.onAllNodesWithText("Диспетчер").fetchSemanticsNodes()
                if(dispatcher.isNotEmpty())rule.onNodeWithText("Диспетчер").performScrollTo().performClick()
                rule.onNodeWithText("Получено подтверждение одного жителя").assertExists()
                rule.onNodeWithText("Завершить тест").performScrollTo().performClick()
                rule.onNodeWithText("Тревог нет").assertExists()
            }
        }
    }
}
