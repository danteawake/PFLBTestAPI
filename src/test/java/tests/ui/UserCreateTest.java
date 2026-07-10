package tests.ui;

import io.qameta.allure.Description;
import io.qameta.allure.Feature;
import io.qameta.allure.Owner;
import io.qameta.allure.Story;
import org.testng.Assert;
import org.testng.annotations.Test;
import ui.dto.CreateUserDto;

public class UserCreateTest extends BaseTest {

    @Test(priority = 1, description = "Создание user")
    @Description("Создание user")
    @Feature("Users UI")
    @Story("Пользователи")
    @Owner("Егоров Олег")
    public void createUserDBTest() {
        loginPage.openPage().login(testUsername, testPassword);
        usersCreateNewPage.openPage()
                .createUser(CreateUserDto.createUserStandard())
                .clickPushToApiButton()
                .checkStatusText("Status: Successfully pushed, code: 201");
        int userId = usersCreateNewPage.getGeneratedUserId();
        userDBConnection.connect();
        try {
            int count = userDBConnection.selectCreatedUser(userId);
            Assert.assertEquals(count, 1, "Пользователь с ID " + userId + " не найден в базе данных!");
        } finally {
            userDBConnection.close();
        }
    }
}
