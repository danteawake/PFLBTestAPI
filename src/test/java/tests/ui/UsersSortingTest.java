package tests.ui;

import io.qameta.allure.Description;
import io.qameta.allure.Feature;
import io.qameta.allure.Owner;
import io.qameta.allure.Story;
import org.testng.annotations.Test;

public class UsersSortingTest extends BaseTest {

    @Test(priority = 3, description = "Проверка отображения значка направления сортировки ↑↓")
    @Description("Проверка отображения значка направления сортировки")
    @Feature("Users UI")
    @Story("Пользователи")
    @Owner("Егоров Олег")
    public void directionSignTest() {
        loginPage.openPage().login(testUsername, testPassword);
        usersReadAllPage.openPage()
                .sortFilterButtonClick("ID")
                .checkSortDirectionSign("ID", "↑")
                .sortFilterButtonClick("ID")
                .checkSortDirectionSign("ID", "↓")
                .sortFilterButtonClick("First Name")
                .checkSortDirectionSign("First Name", "↑")
                .sortFilterButtonClick("First Name")
                .checkSortDirectionSign("First Name", "↓")
                .sortFilterButtonClick("Last Name")
                .checkSortDirectionSign("Last Name", "↑")
                .sortFilterButtonClick("Last Name")
                .checkSortDirectionSign("Last Name", "↓")
                .sortFilterButtonClick("Age")
                .checkSortDirectionSign("Age", "↑")
                .sortFilterButtonClick("Age")
                .checkSortDirectionSign("Age", "↓")
                .sortFilterButtonClick("Sex")
                .checkSortDirectionSign("Sex", "↑")
                .sortFilterButtonClick("Sex")
                .checkSortDirectionSign("Sex", "↓")
                .sortFilterButtonClick("Money")
                .checkSortDirectionSign("Money", "↑")
                .sortFilterButtonClick("Money")
                .checkSortDirectionSign("Money", "↓");
    }

    //Так как у нас большая таблица, сделал методы на проверку сортировки указанного диапазона, а не всех строк
    @Test(priority = 4, description = "Проверка сортировки по алфавиту на выбранном диапазоне строк")
    @Description("Проверяем корректность сортировки строк по возрастанию и убыванию на определенном срезе данных")
    @Feature("Users UI")
    @Story("Пользователи")
    @Owner("Егоров Олег")
    public void testUsersSorting() {
        loginPage.openPage().login(testUsername, testPassword);
        usersReadAllPage.openPage()
                .sortFilterButtonClick("ID")
                .checkNumericColumnIsSorted("ID", 5, 10, true)
                .sortFilterButtonClick("First Name")
                .checkColumnIsSortedAlphabetically("First Name", 5, 10, true)
                .sortFilterButtonClick("Last Name")
                .checkColumnIsSortedAlphabetically("Last Name", 5, 10, true)
                .sortFilterButtonClick("Age")
                .checkNumericColumnIsSorted("Age", 5, 10, true)
                .sortFilterButtonClick("Sex")
                .checkSexColumnIsSorted(5, 10, true)
                .sortFilterButtonClick("Money")
                .checkNumericColumnIsSorted("Money", 5, 10, true);
    }
}
