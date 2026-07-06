package tests.ui;

import io.qameta.allure.Description;
import io.qameta.allure.Owner;
import lombok.extern.slf4j.Slf4j;
import org.testng.Assert;
import org.testng.annotations.Test;
import ui.dto.*;

@Slf4j
public class AllPostTest extends BaseTest {
    private void login() {
        loginPage.openPage()
                .login(testUsername, testPassword);
    }
    private void openAllPost() {
        allPostPage.openPage()
                .checkPageOpened();
    }

    @Test(description = "Проверка открытия страницы All Post",
            testName = "Открытие страницы All Post")
    @Description("Проверка успешного открытия страницы All Post после авторизации")
    @Owner("Шемякина Юлия")
    public void checkOpenAllPostPage() {
        login();
        openAllPost();
    }

    @Test(description = "Проверка создания пользователя через All Post",
            testName = "Создание пользователя")
    @Description("Проверка успешного создания пользователя через форму All Post")
    @Owner("Шемякина Юлия")
    public void checkCreateUserWithFirstName() {
        UserCreateData userCreateData = UserCreateData.builder()
                .firstName("Alex")
                .lastName("Ivanov")
                .age(25)
                .sex("MALE")
                .money(1000.00)
                .build();

        login();
        openAllPost();
        allPostPage.createUser(userCreateData);

        Assert.assertEquals(allPostPage.getStatusMessage(),
                "Status: Successfully pushed, code: 201");
        Assert.assertTrue(allPostPage.getCreatedUserId() > 0,
                "ID пользователя не был сгенерирован");
    }

    @Test(description = "Проверка добавления денег пользователю",
            testName = "Добавление денег пользователю")
    @Description("Проверка успешного пополнения баланса пользователя")
    @Owner("Шемякина Юлия")
    public void checkAddMoneyToUser() {
        double initialMoney = 500;
        double addedMoney = 500;

        UserCreateData userCreateData = UserCreateData.builder()
                .firstName("Max")
                .lastName("Ivanov")
                .age(20)
                .sex("MALE")
                .money(initialMoney)
                .build();

        login();
        openAllPost();
        // Создаем пользователя
        allPostPage.createUser(userCreateData);

        int userId = allPostPage.getCreatedUserId();
        // Добавляем деньги
        AddMoneyData addMoneyData = AddMoneyData.builder()
                .userId(userId)
                .money(addedMoney)
                .build();
        allPostPage.addMoney(addMoneyData);

        Assert.assertEquals(
                allPostPage.getAddMoneyStatusMessage(),
                "Status: Successfully pushed, code: 200"
        );
        double expectedBalance = initialMoney + addedMoney;
        double actualBalance = allPostPage.getCurrentMoney();

        Assert.assertEquals(actualBalance,expectedBalance,
                "Баланс пользователя рассчитан неверно");
    }

    @Test(description = "Проверка создания дома",
            testName = "Создание дома")
    @Description("Проверка успешного создания дома через форму All Post")
    @Owner("Шемякина Юлия")
    public void checkCreateHouse() {
        HouseCreateData houseData = HouseCreateData.builder()
                .floors(2)
                .price(350000)
                .warmCoveredParking(5)
                .warmNotCoveredParking(3)
                .coldCoveredParking(2)
                .coldNotCoveredParking(1)
                .build();

        login();
        openAllPost();
        allPostPage.createHouse(houseData);

        Assert.assertEquals(
                allPostPage.getCreateHouseStatusMessage(),
                "Status: Successfully pushed, code: 201"
        );
        Assert.assertTrue(
                allPostPage.getCreatedHouseId() > 0,
                "ID дома не был сгенерирован"
        );
    }

    @Test(description = "Проверка заселения и выселения пользователя через All Post",
            testName = "Заселение и выселение пользователя из дома")
    @Description("Проверка успешного заселения и выселения пользователя из дома через форму All Post")
    @Owner("Шемякина Юлия")
    public void checkSettleAndEvictUser() {
        UserCreateData userCreateData = UserCreateData.builder()
                .firstName("Alex")
                .lastName("Ivanov")
                .age(25)
                .sex("MALE")
                .money(100000.00)
                .build();
        HouseCreateData houseCreateData = HouseCreateData.builder()
                .floors(5)
                .price(50000)
                .warmCoveredParking(2)
                .warmNotCoveredParking(5)
                .coldCoveredParking(3)
                .coldNotCoveredParking(2)
                .build();

        login();
        openAllPost();
        // Создаем пользователя
        allPostPage.createUser(userCreateData);

        int userId = allPostPage.getCreatedUserId();
        // Создаем дом
        allPostPage.createHouse(houseCreateData);

        int houseId = allPostPage.getCreatedHouseId();
        // Заселяем пользователя
        AddHouseData addHouseData = AddHouseData.builder()
                .userId(userId)
                .houseId(houseId)
                .action("settle")
                .build();
        allPostPage.addHouse(addHouseData);

        Assert.assertEquals(
                allPostPage.getAddHouseStatusMessage(),
                "Status: Successfully pushed, code: 200");
        // Выселяем пользователя
        AddHouseData evictData = AddHouseData.builder()
                .userId(userId)
                .houseId(houseId)
                .action("evict")
                .build();

        allPostPage.addHouse(evictData);

        Assert.assertEquals(
                allPostPage.getAddHouseStatusMessage(),
                "Status: Successfully pushed, code: 200");
    }

    @Test(description = "Проверка создания машины",
            testName = "Создание машины")
    @Description("Проверка успешного создания машины")
    @Owner("Шемякина Юлия")
    public void checkCreateCar() {
        CarCreateData carCreateData = CarCreateData.builder()
                .engineType("Gasoline")
                .model("BMW X5")
                .mark("BMW")
                .price(3500000.0)
                .build();

        login();
        openAllPost();

        allPostPage.createCar(carCreateData);

        Assert.assertEquals(
                allPostPage.getCreateCarStatusMessage(),
                "Status: Successfully pushed, code: 201"
        );
        Assert.assertTrue(
                allPostPage.getCreatedCarId() > 0,
                "ID машины не был сгенерирован"
        );
    }

    @Test(description = "Проверка покупки и продажи машины через All Post",
            testName = "Покупка и продажа машины")
    @Description("Проверка успешной покупки и продажи машины пользователем через форму All Post")
    @Owner("Шемякина Юлия")
    public void checkBuyAndSellCar() {
        UserCreateData userCreateData = UserCreateData.builder()
                .firstName("Alex")
                .lastName("Ivanov")
                .age(25)
                .sex("MALE")
                .money(600000.00)
                .build();
        CarCreateData carCreateData = CarCreateData.builder()
                .engineType("Gasoline")
                .model("BMW X5")
                .mark("BMW")
                .price(500000.00)
                .build();

        login();
        openAllPost();
        // Создаем пользователя
        allPostPage.createUser(userCreateData);

        int userId = allPostPage.getCreatedUserId();
        // Создаем машину
        allPostPage.createCar(carCreateData);

        int carId = allPostPage.getCreatedCarId();
        // Покупаем машину
        AddCarData addCarToUserData = AddCarData.builder()
                .userId(userId)
                .carId(carId)
                .action("buyCar")
                .build();

        allPostPage.addCarToUser(addCarToUserData);

        Assert.assertEquals(
                allPostPage.getAddCarStatusMessage(),
                "Status: Successfully pushed, code: 200"
        );
        // Продаем машину
        AddCarData sellCarData = AddCarData.builder()
                .userId(userId)
                .carId(carId)
                .action("sellCar")
                .build();

        allPostPage.addCarToUser(sellCarData);

        Assert.assertEquals(
                allPostPage.getAddCarStatusMessage(),
                "Status: Successfully pushed, code: 200"
        );
    }
}
