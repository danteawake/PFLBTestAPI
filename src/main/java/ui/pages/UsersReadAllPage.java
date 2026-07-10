package ui.pages;

import com.codeborne.selenide.Condition;
import com.codeborne.selenide.ElementsCollection;
import io.qameta.allure.Step;
import lombok.extern.log4j.Log4j2;
import org.testng.Assert;

import static com.codeborne.selenide.Selectors.byAttribute;
import static com.codeborne.selenide.Selenide.*;

@Log4j2
public class UsersReadAllPage extends BasePage {

    private final ElementsCollection sortFiltersButtons = $(byAttribute("aria-label", "sort"))
            .$$("button");
    private final ElementsCollection tableRows = $$("table.table tbody tr");
    private final ElementsCollection tableHeaders = $$("table.table thead th");

    @Step("Проверяем что значение в ячейке соответствует ожидаемому: колонка '{columnName}', строка №{rowNumber}")
    public UsersReadAllPage checkTableElementText(String columnName, int rowNumber, String expectedText) {
        return tableStep.checkTableElementText(this, tableHeaders, tableRows, columnName, rowNumber, expectedText);
    }

    @Step("Открытие страницы Users -> Read all")
    public UsersReadAllPage openPage() {
        log.info("Открытие страницы Users -> Read all");
        open("#/read/users");
        sleep(2000);
        return this;
    }

    @Step("Кликаем на кнопку сортировки {0}")
    public UsersReadAllPage sortFilterButtonClick(String buttonName) {
        log.info("Кликаем на кнопку сортировки {}", buttonName);
        sortFiltersButtons.findBy(Condition.text(buttonName)).click();
        sleep(2000);
        return this;
    }

    @Step("Проверяем, что количество строк с данными в таблице равно {expectedCount}")
    public UsersReadAllPage checkTableRowsCount(int expectedCount) {
        int rowsCount = tableRows.size();
        log.info("Количество найденных строк в таблице: {}. Ожидаемое: {}", rowsCount, expectedCount);
        Assert.assertEquals(rowsCount, expectedCount, "Количество строк в таблице не совпадает с ожидаемым!");
        return this;
    }

    @Step("Проверяем, что для кнопки '{buttonName}' отображается знак сортировки '{expectedSign}'")
    public UsersReadAllPage checkSortDirectionSign(String buttonName, String expectedSign) {
        String fullButtonText = sortFiltersButtons.findBy(Condition.text(buttonName)).getText();
        String actualSign = fullButtonText.replaceAll("[^↑↓]", "").trim();
        log.info("Для кнопки '{}' найден знак сортировки: '{}'. Ожидаемый: '{}'",
                buttonName, actualSign, expectedSign);
        Assert.assertEquals(actualSign, expectedSign, "Знак сортировки на кнопке не совпадает с ожидаемым!");
        return this;
    }

    @Step("Проверяем, что колонка '{columnName}' отсортирована по алфавиту на диапазоне строк с №{startRow} по №{endRow}. По возрастанию: {ascending}")
    public UsersReadAllPage checkColumnIsSortedAlphabetically(String columnName, int startRow, int endRow, boolean ascending) {
        int rowsCount = tableRows.size();

        if (rowsCount <= 1) {
            log.info("В таблице {} строк(и), проверка сортировки пропущена.", rowsCount);
            return this;
        }

        // Находим актуальное имя заголовка со стрелочкой
        String actualHeaderName = tableHeaders.asDynamicIterable().stream()
                .map(element -> element.getText().replace("\u00A0", " ").trim())
                .filter(text -> text.toLowerCase().contains(columnName.trim().toLowerCase()))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Колонка с базовым названием '" + columnName + "' не найдена на странице!"));

        // 1. Собираем значения из веб-таблицы в список ТОЛЬКО для указанного диапазона строк
        java.util.List<String> actualValues = new java.util.ArrayList<>();
        for (int i = startRow; i <= endRow; i++) {
            actualValues.add(tableStep.getTableElementValue(tableHeaders, tableRows, actualHeaderName, i));
        }

        // 2. Создаем копию списка, которую мы отсортируем средствами Java (это наш эталон)
        java.util.List<String> expectedValues = new java.util.ArrayList<>(actualValues);

        // Используем встроенный компаратор строк, который учитывает локаль
        java.text.Collator collator = java.text.Collator.getInstance(java.util.Locale.US);

        if (ascending) {
            expectedValues.sort(collator);
        } else {
            expectedValues.sort(collator.reversed());
        }

        // 3. Сравниваем два списка. Если они не равны, тест покажет точную разницу
        log.info("Фактический список: {}", actualValues);
        log.info("Ожидаемый (отсортированный Java): {}", expectedValues);

        Assert.assertEquals(actualValues, expectedValues,
                String.format("Сортировка в колонке '%s' (по возрастанию: %b) не совпадает с эталонной!", columnName, ascending));

        return this;
    }

    @Step("Проверяем, что числовая колонка '{columnName}' отсортирована на диапазоне строк с №{startRow} по №{endRow}. По возрастанию: {ascending}")
    public UsersReadAllPage checkNumericColumnIsSorted(String columnName, int startRow, int endRow, boolean ascending) {
        int rowsCount = tableRows.size();

        if (rowsCount <= 1) {
            log.info("В таблице {} строк(и), проверка сортировки пропущена.", rowsCount);
            return this;
        }

        // Находим актуальное имя заголовка со стрелочкой
        String actualHeaderName = tableHeaders.asDynamicIterable().stream()
                .map(element -> element.getText().replace("\u00A0", " ").trim())
                .filter(text -> text.toLowerCase().contains(columnName.trim().toLowerCase()))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Колонка с базовым названием '" + columnName + "' не найдена на странице!"));

        // 1. Собираем строковые значения и сразу переводим их в Double числа
        java.util.List<Double> actualValues = new java.util.ArrayList<>();
        for (int i = startRow; i <= endRow; i++) {
            String cellText = tableStep.getTableElementValue(tableHeaders, tableRows, actualHeaderName, i);

            // Очищаем строку от лишних символов (например, знаков валют в колонке Money), если они есть
            String cleanText = cellText.replaceAll("[^0-9.\\-]", "").trim();

            // Если ячейка пустая, временно считаем её за 0 (или настройте под ваш сайт)
            double numericValue = cleanText.isEmpty() ? 0.0 : Double.parseDouble(cleanText);
            actualValues.add(numericValue);
        }

        // 2. Создаем эталонный числовой список
        java.util.List<Double> expectedValues = new java.util.ArrayList<>(actualValues);

        // Сортируем как полноценные числа
        if (ascending) {
            java.util.Collections.sort(expectedValues);
        } else {
            expectedValues.sort(java.util.Collections.reverseOrder());
        }

        // 3. Сравниваем списки чисел
        log.info("Фактический числовой список: {}", actualValues);
        log.info("Ожидаемый (отсортированный Java): {}", expectedValues);

        Assert.assertEquals(actualValues, expectedValues,
                String.format("Числовая сортировка в колонке '%s' (по возрастанию: %b) не совпадает с эталонной!", columnName, ascending));

        return this;
    }

    @Step("Проверяем сортировку в колонке 'Sex' на диапазоне строк с №{startRow} по №{endRow}. По возрастанию (FEMALE первый): {ascending}")
    public UsersReadAllPage checkSexColumnIsSorted(int startRow, int endRow, boolean ascending) {
        int rowsCount = tableRows.size();

        if (rowsCount <= 1) {
            log.info("В таблице {} строк(и), проверка сортировки пропущена.", rowsCount);
            return this;
        }

        // Находим актуальное имя заголовка со стрелочкой (например, "Sex ↑")
        String actualHeaderName = tableHeaders.asDynamicIterable().stream()
                .map(element -> element.getText().replace("\u00A0", " ").trim())
                .filter(text -> text.toLowerCase().contains("sex"))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Колонка с базовым названием 'Sex' не найдена на странице!"));

        // 1. Собираем значения из веб-таблицы в список
        java.util.List<String> actualValues = new java.util.ArrayList<>();
        for (int i = startRow; i <= endRow; i++) {
            actualValues.add(tableStep.getTableElementValue(tableHeaders, tableRows, actualHeaderName, i).trim().toUpperCase());
        }

        // 2. Создаем копию списка для эталона
        java.util.List<String> expectedValues = new java.util.ArrayList<>(actualValues);

        // 3. Сортируем с кастомным правилом: FEMALE меньше, чем MALE
        java.util.Comparator<String> sexComparator = (s1, s2) -> {
            if (s1.equals(s2)) return 0;
            if (s1.equals("FEMALE")) return -1; // FEMALE всегда "меньше", то есть идет раньше
            if (s2.equals("FEMALE")) return 1;
            return s1.compareTo(s2); // Для остальных случаев (если будут пустые строки или другие значения)
        };

        if (ascending) {
            expectedValues.sort(sexComparator);
        } else {
            expectedValues.sort(sexComparator.reversed());
        }

        // 4. Сравниваем списки
        log.info("Фактический список Sex: {}", actualValues);
        log.info("Ожидаемый список Sex (FEMALE первый): {}", expectedValues);

        Assert.assertEquals(actualValues, expectedValues,
                String.format("Сортировка в колонке 'Sex' (по возрастанию: %b) не совпадает с ожидаемой!", ascending));

        return this;
    }
}
