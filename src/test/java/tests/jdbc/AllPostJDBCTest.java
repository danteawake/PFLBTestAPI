package tests.jdbc;

import api.adapters.CarAdapter;
import api.adapters.HouseAdapter;
import api.adapters.UserAdapter;
import api.adapters.LoginAdapter;
import api.models.car.CarRequest;
import api.models.car.CarResponse;
import db.CarDBConnection;
import db.UserDBConnection;
import ui.dto.AddCarData;
import ui.dto.AddHouseData;
import ui.dto.AddMoneyData;
import ui.dto.UserCreateData;
import io.qameta.allure.Owner;
import jdk.jfr.Description;
import api.models.house.HouseRequest;
import api.models.house.HouseResponse;
import api.models.user.UserRequest;
import api.models.user.UserResponse;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import tests.ui.BaseTest;
import java.util.Collections;

public class AllPostJDBCTest extends BaseTest {

    private String apiToken;

    @BeforeMethod(description = "Получение токена перед тестом через API логин")
    public void setUpToken() {
        apiToken = LoginAdapter.loginApi().getAccessToken();
    }

    @Test(description = "Проверка, что пользователь, созданный через All Post, сохраняется в БД",
            testName = "Проверка в БД созданого через AllPost пользователя")
    @Description("Пользователь создаётся через форму All Post, после чего проверяется его наличие в базе данных")
    @Owner("Шемякина Юлия")
    public void checkCreateUserFromAllPostInDB() {
        loginPage.openPage()
                .login(testUsername, testPassword);
        UserCreateData user = UserCreateData.builder()
                .firstName("Alex")
                .lastName("Ivanov")
                .age(25)
                .sex("MALE")
                .money(1000.00)
                .build();
        // Создаем user через UI (AllPost)
        allPostPage.openPage()
                .checkPageOpened()
                .createUser(user);

        String status = allPostPage.getStatusMessage();
        Assert.assertEquals(status, "Status: Successfully pushed, code: 201",
                "Неверный статус создания пользователя");

        int userId = allPostPage.getCreatedUserId();
        // Проверяем в БД
        UserDBConnection db = new UserDBConnection();
        db.connect();

        int count = db.selectCreatedUser(userId);

        Assert.assertEquals(count, 1,
                "Пользователь не найден в БД после создания через AllPost");
        // удаляем через API
        UserAdapter.deleteUser(userId);
        // Проверяем что удален в бд
        Assert.assertEquals(db.deleted(userId), 0, "Пользователь не удалился из БД");
        db.close();
    }

    @Test(description = "Проверка в БД добавления денег через AllPost UI",
            testName = "Проверка в БД добавления денег через AllPost")
    @Description("Пользователю сзданному через API добавляются деньги через форму All Post " +
            "и баланс сверяется с базой данных")
    @Owner("Шемякина Юлия")
    public void checkAddMoneyFromAllPostInDB() {
        loginPage.openPage()
                .login(testUsername, testPassword);
        // Создаем пользоателя через API
        double initialMoney = 1000;
        UserRequest userRequest = UserRequest.builder()
                .firstName("Alex")
                .secondName("Ivanov")
                .age(25)
                .sex("MALE")
                .money(initialMoney)
                .build();
        UserResponse createdUser = UserAdapter.createUser(userRequest);
        int userId = createdUser.id;
        // Добавляем деньги через UI (AllPost)
        double addedMoney = 500;
        AddMoneyData addMoney = AddMoneyData.builder()
                .userId(userId)
                .money(addedMoney)
                .build();
        allPostPage.openPage()
                .checkPageOpened()
                .addMoney(addMoney);
        allPostPage.getAddMoneyStatusMessage();
        // Проверяем баланс в БД
        UserDBConnection db = new UserDBConnection();
        db.connect();

        double expectedBalance = initialMoney + addedMoney;
        double actualBalance = db.getUserBalanceFromDB(userId);

        Assert.assertEquals(actualBalance, expectedBalance,
                "Баланс в БД не совпадает с ожидаемым");
        // Удаляем пользователя через API
        UserAdapter.deleteUser(userId);
        // Проверяем что удален в бд
        Assert.assertEquals(db.deleted(userId), 0,
                "Пользователь не удалён из БД");
        db.close();
    }

    @Test(  description = "Проверка заселения пользователя в дом через AllPost UI с проверкой БД",
            testName = "Проверка в БД добавления дома AllPost"    )
    @Description("Создание пользователя через API, добавление дома через AllPost UI и проверка данных в базе данных")
    @Owner("Шемякина Юлия")
    public void checkAddHouseFromAllPostInDB() {
        // Создаём пользователя через API
        UserRequest userRequest = UserRequest.builder()
                .firstName("Alex")
                .secondName("Ivanov")
                .age(30)
                .sex("MALE")
                .money(100000.00)
                .build();
        UserResponse user = UserAdapter.createUser(userRequest);
        int userId = user.id;
        // Создаём дом через API
        HouseRequest houseRequest = HouseRequest.builder()
                .floorCount(2)
                .price(50000.00)
                .parkingPlaces(Collections.emptyList())
                .lodgers(Collections.emptyList())
                .build();
        HouseResponse house = HouseAdapter.createHouse(houseRequest);
        int houseId = house.id;
        // Заселяем пользователя через UI (AllPost)
        loginPage.openPage()
                .login(testUsername, testPassword);
        AddHouseData addHouse = AddHouseData.builder()
                .userId(userId)
                .houseId(houseId)
                .action("settle")
                .build();
        allPostPage.openPage()
                .checkPageOpened()
                .addHouse(addHouse);
        allPostPage.getAddHouseStatusMessage();
        // Проверяем в БД
        UserDBConnection db = new UserDBConnection();
        db.connect();

        int actualHouseId = db.getHouseIdByUserId(userId);

        Assert.assertEquals(actualHouseId, houseId,
                "Дом не привязался к пользователю в БД");
        db.close();
    }

    @Test(  description = "Проверка покупки машины пользователем через AllPost UI с проверкой БД",
            testName = "Проверка в БД добавления машины AllPost")
    @Description("Создание пользователя и машины через API, добавление машины через AllPost UI и проверка данных в базе данных")
    @Owner("Шемякина Юлия")
    public void checkAddCarFromAllPostInDB() {
        // Создаём пользователя через API
        UserRequest userRequest = UserRequest.builder()
                .firstName("Alex")
                .secondName("Ivanov")
                .age(30)
                .sex("MALE")
                .money(100000.00)
                .build();
        UserResponse user = UserAdapter.createUser(userRequest);
        int userId = user.id;
        // Создаём машину через API
        CarRequest carRequest = CarRequest.builder()
                .engineType("Gasoline")
                .mark("BMW")
                .model("X5")
                .price(35000)
                .build();
        CarResponse car = CarAdapter.createCar(carRequest);
        int carId = car.id;
        // Покупаем машину через UI (AllPost)
        AddCarData addCarToUserData = AddCarData.builder()
                .userId(userId)
                .carId(carId)
                .action("buyCar")
                .build();
        loginPage.openPage()
                .login(testUsername, testPassword);
        allPostPage.openPage()
                .addCarToUser(addCarToUserData);

        Assert.assertEquals(
                allPostPage.getAddCarStatusMessage(),
                "Status: Successfully pushed, code: 200",
                "Неверный статус добавления машины через AllPost UI");
        // Проверяем в БД
        CarDBConnection db = new CarDBConnection();
        db.connect();

        int actualCarId = db.getCarIdByUserId(userId);

        Assert.assertEquals(actualCarId, carId,
                "Машина не привязалась к пользователю в БД");
        db.close();
        }
}
