package tests.ui;

import io.qameta.allure.Description;
import io.qameta.allure.Feature;
import io.qameta.allure.Owner;
import org.testng.annotations.Test;

public class AuthorizationTest extends BaseTest {

    @Test(description = "Авторизация с валидными кредами (UI)")
    @Description("Проверка успешного входа в систему с валидными username/password")
    @Feature("Authorization")
    @Owner("Егоров Олег")
    public void checkAuthorizationWithValidCredentials() {
        loginPage.openPage()
                .login(testUsername, testPassword);
        createNewCarPage.openPage()
                .isPushToApiButtonAvailable();
    }
}
