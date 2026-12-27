package ru.aeroshield.app.eco

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class TabSmokeTest {
    @get:Rule val rule = createAndroidComposeRule<EcoActivity>()

    private fun tap(text: String) {
        rule.onNodeWithText(text).performScrollTo().performClick()
    }
    private fun tab(text: String) {
        rule.onNodeWithText(text).performClick()
    }
    @Test fun homeShowsDisconnectedReadingsAndBack() {
        rule.onNodeWithText("Воздух и дом").assertExists()
        rule.onNodeWithContentDescription("Фотография Шатурской ГРЭС, предоставленная автором проекта").assertExists()
        rule.onNodeWithText("Мониторинг качества воздуха").assertExists()
        rule.onNodeWithText("24 станции в каталоге · демоданные").assertExists()
        tap("Открыть реальные показания")
        rule.onNodeWithText("Мой прибор").assertExists()
        rule.onNodeWithText("Bluetooth не подключён").assertExists()
        rule.onNodeWithText("Перейти к подключению прибора").assertExists()
    }
    @Test fun advisorNextFactStaysInSync() {
        tab("Советник")
        tap("Подробнее о факте")
        rule.onNodeWithText("Что такое PM2.5?").assertExists()
        tap("Следующий факт")
        rule.onNodeWithText("Как подготовить крышки к сдаче").assertExists()
        tap("Назад")
        rule.onNodeWithText("Как подготовить крышки к сдаче").assertExists()
    }
    @Test fun waterCatalogReturnsToWaterAndParentMap() {
        tab("Погода")
        tap("Водоёмы")
        tap("Карта водоёмов")
        tap("Муромское")
        rule.onNodeWithText("Группа озёр: Шатурская").assertExists()
        tap("Назад")
        rule.onNodeWithText("Карта водоёмов").assertExists()
        tap("Назад")
        rule.onNodeWithText("Озеро Святое").assertExists()
    }
    @Test fun bottleCountsSaveAndRestore() {
        tab("Эковклад")
        tap("ПЭТ-бутылки")
        rule.onNodeWithTag("pet-count-0").performScrollTo().performTextReplacement("2")
        rule.onNodeWithTag("pet-plus-0").performClick()
        rule.onNodeWithTag("pet-count-0").assertTextContains("3")
        rule.onNodeWithTag("pet-minus-0").performClick()
        tap("Сохранить всю таблицу")
        rule.onNodeWithText("Количество сохранено").assertExists()
        tap("Назад")
        tap("ПЭТ-бутылки")
        rule.onNodeWithTag("pet-count-0").assertTextContains("2")
        rule.onNodeWithTag("pet-count-0").performScrollTo().performTextReplacement("0")
        tap("Сохранить всю таблицу")
    }
    @Test fun safetyOpensAnyDemoHouse() {
        tab("Защита")
        tap("Карта домов")
        rule.onNodeWithText("Дом 4").assertExists()
        rule.onNode(hasSetTextAction()).performScrollTo().performTextReplacement("42")
        tap("Открыть")
        rule.onNodeWithText("Дом 42 · 12 условных квартир").assertExists()
        tap("Кв. 7")
        rule.onNodeWithText("План квартиры 7").assertExists()
    }
}
