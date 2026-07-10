package ui.pages;

import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;
import lombok.extern.log4j.Log4j2;

import java.time.Duration;
import java.util.List;
import java.util.stream.Collectors;

import static com.codeborne.selenide.CollectionCondition.sizeGreaterThan;
import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.$$x;
import static com.codeborne.selenide.Selenide.$x;

@Log4j2
public class ReadHousePage extends BasePage {

    private final SelenideElement
            pageHouse = $x("//a[text()='Houses']"),
            pageReadAll = $x("//a[@href='#/read/houses']"),
            pageReadOneId = $x("//a[@href='#/read/house']"),
            buttonReload = $x("//button[text()='Reload']"),
            sendId = $x("//input[@type ='number']"),
            buttonRead = $x("//button[@class='tableButton btn btn-primary']");
    private static final String
            lodgersIdRealAll = "//*[@id='root']/div/section/div/table/tbody/tr[%s]/td[5]/table/tbody/tr/td",
            lodgersOneId = "//*[@id='root']/div/section/div/table[2]/tbody/tr/td",
            lodgersName = "//*[@id='root']/div/section/div/table[2]/tbody/tr/td[2]";

    @Step("Получение информации по жильцам на странице {pageName}")
    private List<String> getLodgersList(String xpath, String pageName) {
        log.info("Сбор информации по жильцам на странице {}", pageName);
        List<String> lodgersList = $$x(xpath)
                .shouldHave(sizeGreaterThan(0)) //ждем появления элемента в коллекции
                .texts()
                .stream()
                .sorted()
                .collect(Collectors.toList());
        log.info("Найдено всего {} элементов о жильцах", lodgersList.size());
        return lodgersList;
    }

    @Step("Получение информации по жильцам на странице ReadAllHousesPage")
    public List<String> lodgersReadAllHousePage(Integer id) {
        String xpath = String.format(lodgersIdRealAll, id);
        return getLodgersList(xpath, "ReadAllHousesPage");
    }

    @Step("Получение имен жильцов на странице ReadOneByIDPage")
    public List<String> lodgersNameOneByIDPage() {
        return getLodgersList(lodgersName, "ReadOneByIDPage");
    }

    @Step("Получение информации по жильцам на странице ReadOneByIDPage")
    public List<String> lodgersReadOneByIDPage() {
        return getLodgersList(lodgersOneId, "ReadOneByIDPage");
    }

    @Step("Открытие страницы Read All House")
    public void openPageAll() {
        log.info("Открытие страницы Read All House");
        pageHouse.shouldBe(visible).click();
        pageReadAll.shouldBe(visible).click();
        buttonReload.shouldBe(visible);
    }

    @Step("Открытие страницы Read One By Id House")
    public ReadHousePage openPageOneById() {
        log.info("Открытие страницы Read One By Id House");
        pageHouse.shouldBe(visible).click();
        pageReadOneId.shouldBe(visible).click();
        buttonRead.shouldBe(visible);
        return this;
    }

    @Step("Проверка наличия пустых полей на странице дома")
    public boolean hasEmptyFields() {
        log.info("Поиск пустых полей на странице дома");
        ElementsCollection cells = $$x("//td")
                .shouldHave(sizeGreaterThan(0), Duration.ofSeconds(10));
        List<String> texts = cells.shouldHave(sizeGreaterThan(0)).texts();
        log.info("Найдено ячеек: {}", texts.size());
        boolean hasEmpty = texts.stream()
                .anyMatch(text -> text == null || text.trim().isEmpty());
        if (hasEmpty) {
            log.info("Обнаружены пустые поля");
            return true;
        }
        log.info("Пустые поля не обнаружены");
        return false;
    }

    @Step("Проверка кнопки Reload на странице ReadAllHousesPage")
    public Boolean buttonIsWorked() {
        log.info("Ожидаем загрузку таблицы перед первым сбором данных");
        $$x("//td").shouldHave(sizeGreaterThan(0));
        log.info("Собираем данные до обновления");
        List<String> dataBefore = $$x("//td").texts();
        log.info("Нажимаем на УЭ RELOAD");
        buttonReload.shouldBe(visible).click();
        log.info("Ожидаем обновление таблицы");
        $$x("//td").shouldHave(sizeGreaterThan(0));
        log.info("Собираем данные после обновления");
        List<String> dataAfter = $$x("//td").texts();
        boolean isChanged = !dataBefore.equals(dataAfter);
        log.info("Данные изменились: {}", isChanged);
        return isChanged;
    }

    @Step("Поиск дома по ID: {id} и нажатие кнопки Read")
    public void clickRead(Integer id) {
        log.info("Поиск дома по ID: {}", id);
        sendId.setValue(String.valueOf(id));
        log.info("Клик на УЭ Read");
        buttonRead.click();
        log.info("Ожидаем загрузку таблицы");
        $$x("//td").shouldHave(sizeGreaterThan(0));
    }
}
