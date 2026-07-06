package tests.ui;

import io.qameta.allure.Description;
import io.qameta.allure.Owner;
import lombok.extern.slf4j.Slf4j;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import ui.dto.UserCreateData;

@Slf4j
public class AllPostNegativeTest extends BaseTest {

    private void login() {
        loginPage.openPage()
                .login(testUsername, testPassword);
    }

    private void openAllPost() {
        allPostPage.openPage()
                .checkPageOpened();
    }

    @DataProvider(name = "emptyRequiredFields")
    public Object[][] emptyRequiredFields() {
        return new Object[][]{
                // firstName, lastName, age
                {"", "Ivanov", 25},
                {"Alex", "", 25},
                {"Alex", "Ivanov", null}
        };
    }
    @Test(  description = "Негативный тест: проверка пустых обязательных полей на форме AllPost",
            testName = "Пустые firstName/lastName/age",
            dataProvider = "emptyRequiredFields")
    @Description("Проверка, что пользователь не создаётся при пустых обязательных полях на форме AllPost")
    @Owner("Шемякина Юлия")
    public void checkCreateUserWithEmptyRequiredFields(String firstName, String lastName, Integer age) {

        login();
        openAllPost();

        UserCreateData user = UserCreateData.builder()
                .firstName(firstName)
                .lastName(lastName)
                .age(age)
                .sex("MALE")
                .money(1000.0)
                .build();

        allPostPage.createUser(user);

        Assert.assertEquals(
                allPostPage.getErrorStatusMessage(),
                "Status: Invalid request data",
                "Ожидалась ошибка валидации"
        );
    }
    @Test(  description = "Негативный тест: не выбран пол на форме AllPost",
            testName = "Empty sex field")
    @Description("Проверка, что пользователь не создаётся без выбора пола на форме AllPost")
    @Owner("Шемякина Юлия")
    public void checkCreateUserWithoutSex() {

        login();
        openAllPost();

        UserCreateData user = UserCreateData.builder()
                .firstName("Alex")
                .lastName("Ivanov")
                .age(25)
                .sex(null)        // поле sex пустое
                .money(1000.0)
                .build();

        allPostPage.createUser(user);

        Assert.assertEquals(
                allPostPage.getErrorStatusMessage(),
                "Status: Invalid request data",
                "Ожидалась ошибка при пустом sex"
        );
    }

    @Test(  description = "Негативный тест: пользователь без значения money на форме AllPost",
            testName = "Empty money field")
    @Description("Проверка, что пользователь не создаётся при пустом поле money на форме AllPost")
    @Owner("Шемякина Юлия")
    public void checkCreateUserWithEmptyMoney() {

        login();
        openAllPost();

        UserCreateData user = UserCreateData.builder()
                .firstName("Alex")
                .lastName("Ivanov")
                .age(25)
                .sex("MALE")
                .money(null) // поле money пустое
                .build();

        allPostPage.createUser(user);

        Assert.assertEquals(
                allPostPage.getErrorStatusMessage(),
                "Status: Invalid request data",
                "Ожидалась ошибка при пустом money"
        );
    }
}
