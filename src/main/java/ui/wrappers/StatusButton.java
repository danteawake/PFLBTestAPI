package ui.wrappers;

import com.codeborne.selenide.SelenideElement;
import lombok.extern.log4j.Log4j2;
import io.qameta.allure.Step;
import org.testng.Assert;

@Log4j2
public class StatusButton {

    private final SelenideElement button;
    private final String label;

    public StatusButton(SelenideElement button, String label) {
        this.button = button;
        this.label = label;
    }

    @Step("Кликаем по кнопке '{label}'")
    public void click() {
        log.info("Клик по кнопке '{}'", label);
        button.click();
    }

    @Step("Проверяем, что на кнопке '{label}' отображается текст '{expectedText}'")
    public void checkText(String expectedText) {
        log.info("Ожидаем и проверяем текст на кнопке '{}'. Ожидаемый: '{}'", label, expectedText);

        // Selenide сам будет ждать до 4 секунд, пока текст кнопки не станет равен expectedText
        button.shouldHave(com.codeborne.selenide.Condition.exactText(expectedText));
    }
}