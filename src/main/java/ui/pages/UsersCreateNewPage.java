package ui.pages;

import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;
import lombok.extern.log4j.Log4j2;
import org.openqa.selenium.By;
import ui.dto.CreateUserDto;
import ui.wrappers.Input;
import ui.wrappers.RadioButton;
import ui.wrappers.StatusButton;

import static com.codeborne.selenide.Selectors.withText;
import static com.codeborne.selenide.Selenide.*;

@Log4j2
public class UsersCreateNewPage extends BasePage {

    private final Input firstNameInput = new Input($(By.id("first_name_send")), "firstName");
    private final Input lastNameInput = new Input($(By.id("last_name_send")), "lastName");
    private final Input ageInput = new Input($(By.id("age_send")), "age");
    private final RadioButton sexRadioButton =
            new RadioButton($$("input[name='sex_send']"), "Sex");
    private final Input moneyInput = new Input($(By.id("money_send")), "money");
    private final SelenideElement pushToApiButton = $(withText("PUSH"));
    private final StatusButton statusButton = new StatusButton($(".status.btn-secondary"), "Status");
    private final SelenideElement newUserIdButton = $(".newId.btn-secondary");


    @Step("Открытие страницы Users -> Create  new")
    public UsersCreateNewPage openPage() {
        log.info("Открытие страницы Users -> Create  new");
        open("#/create/user");
        sleep(2000);
        return this;
    }

    @Step("Заполняем форму создания пользователя персональными данными")
    public UsersCreateNewPage createUser(CreateUserDto userDto) {
        log.info("Заполнение формы создания пользователя: имя={}, фамилия={}",
                userDto.getFirstName(),
                userDto.getLastName());
        firstNameInput.setValue(userDto.getFirstName());
        lastNameInput.setValue(userDto.getLastName());
        ageInput.setValue(String.valueOf(userDto.getAge()));
        moneyInput.setValue(String.valueOf(userDto.getMoney()));
        sexRadioButton.select(userDto.getSex().toUpperCase());
        return this;
    }

    @Step("Кликаем по кнопке отправки пользователя в API")
    public UsersCreateNewPage clickPushToApiButton() {
        log.info("Клик по кнопке '-- PUSH TO API --'");
        pushToApiButton.click();
        return this;
    }

    @Step("Проверяем статус отправки пользователя")
    public UsersCreateNewPage checkStatusText(String expectedText) {
        statusButton.checkText(expectedText);
        return this;
    }

    @Step("Получаем сгенерированный ID нового пользователя из UI")
    public int getGeneratedUserId() {
        log.info("Ожидаем появление кнопки с новым ID пользователя...");

        // Умное ожидание: ждем до 4 секунд, пока кнопка станет видимой
        newUserIdButton.shouldBe(com.codeborne.selenide.Condition.visible);

        String buttonText = newUserIdButton.getText().trim(); // Например, "New user ID: 22444"
        log.info("Текст кнопки с ID: '{}'", buttonText);

        // Удаляем всё, кроме цифр, чтобы оставить только чистый ID
        String idText = buttonText.replaceAll("[^0-9]", "").trim();

        if (idText.isEmpty()) {
            throw new IllegalStateException("Не удалось распарсить ID пользователя из текста: " + buttonText);
        }

        int parsedId = Integer.parseInt(idText);
        log.info("Успешно получен ID нового пользователя: {}", parsedId);

        return parsedId; // Возвращаем число для использования в тестах или БД
    }
}
